import java.util.*;

// ================= STRATEGY PATTERN =================

interface DeliveryFeeStrategy {
    double calculateFee(double distance);
}

class NormalDelivery implements DeliveryFeeStrategy {
    public double calculateFee(double distance) {
        return distance * 5;
    }
}

class FastDelivery implements DeliveryFeeStrategy {
    public double calculateFee(double distance) {
        return distance * 10;
    }
}

// ================= FACTORY PATTERN =================

interface Payment {
    void pay(double amount);
}

class UPI implements Payment {
    public void pay(double amount) {
        System.out.println("Paid Rs." + amount + " using UPI");
    }
}

class Card implements Payment {
    public void pay(double amount) {
        System.out.println("Paid Rs." + amount + " using Card");
    }
}

class Cash implements Payment {
    public void pay(double amount) {
        System.out.println("Cash on Delivery Selected");
        System.out.println("Amount to be paid on delivery: Rs." + amount);
    }
}

class PaymentFactory {

    public static Payment getPayment(String type) {

        if(type.equalsIgnoreCase("UPI"))
            return new UPI();

        else if(type.equalsIgnoreCase("Card"))
            return new Card();

        else if(type.equalsIgnoreCase("Cash"))
            return new Cash();

        return null;
    }
}

// ================= OBSERVER PATTERN =================

interface Observer {
    void update(String status);
}

class Customer implements Observer {

    String name;

    Customer(String name) {
        this.name = name;
    }

    public void update(String status) {
        System.out.println(
                name +
                " Notification: Order Status -> " +
                status);
    }
}

interface Subject {
    void addObserver(Observer o);
    void notifyObservers(String status);
}

class Order implements Subject {

    int orderId;
    List<Observer> observers = new ArrayList<>();

    Order(int orderId) {
        this.orderId = orderId;
    }

    public void addObserver(Observer o) {
        observers.add(o);
    }

    public void notifyObservers(String status) {

        for(Observer o : observers) {
            o.update(status);
        }
    }
}

// ================= MENU ITEM =================

class MenuItem {

    int id;
    String name;
    double price;

    MenuItem(int id, String name, double price) {
        this.id = id;
        this.name = name;
        this.price = price;
    }
}

// ================= RESTAURANT =================

class Restaurant {

    String name;
    List<MenuItem> menu = new ArrayList<>();

    Restaurant(String name) {
        this.name = name;
    }

    void addMenuItem(MenuItem item) {
        menu.add(item);
    }

    void displayMenu() {

        System.out.println("\nMenu of " + name);

        for(MenuItem m : menu) {
            System.out.println(
                    m.id + " " +
                    m.name + " Rs." +
                    m.price);
        }
    }
}

// ================= CART =================

class Cart {

    List<MenuItem> items = new ArrayList<>();

    void addItem(MenuItem item) {
        items.add(item);
    }

    double getTotal() {

        double total = 0;

        for(MenuItem m : items)
            total += m.price;

        return total;
    }

    void displayCart() {

        System.out.println("\nCart Items");

        for(MenuItem m : items) {
            System.out.println(
                    m.name +
                    " Rs." +
                    m.price);
        }
    }
}

// ================= DELIVERY AGENT =================

class DeliveryAgent {

    String name;

    DeliveryAgent(String name) {
        this.name = name;
    }
}

// ================= SINGLETON PATTERN =================

class OrderManager {

    private static OrderManager instance;

    private boolean assigned = false;
    private String assignedAgent = "";

    private OrderManager() {}

    public static synchronized OrderManager getInstance() {

        if(instance == null)
            instance = new OrderManager();

        return instance;
    }

    public synchronized void assignOrder(
            DeliveryAgent agent,
            int orderId) {

        if(!assigned) {

            assigned = true;
            assignedAgent = agent.name;

            System.out.println(
                    "\n" +
                    agent.name +
                    " accepted Order " +
                    orderId);
        }
    }

    public String getAssignedAgent() {
        return assignedAgent;
    }
}

// ================= THREAD =================

class DeliveryThread extends Thread {

    DeliveryAgent agent;
    int orderId;

    DeliveryThread(
            DeliveryAgent agent,
            int orderId) {

        this.agent = agent;
        this.orderId = orderId;
    }

    public void run() {

        OrderManager manager =
                OrderManager.getInstance();

        manager.assignOrder(agent, orderId);
    }
}

// ================= MAIN CLASS =================

public class Main {

    public static void main(String[] args)
            throws Exception {

        Scanner sc = new Scanner(System.in);

        // Restaurant Setup

        Restaurant restaurant =
                new Restaurant("Food Palace");

        restaurant.addMenuItem(
                new MenuItem(1, "Burger", 120));

        restaurant.addMenuItem(
                new MenuItem(2, "Pizza", 250));

        restaurant.addMenuItem(
                new MenuItem(3, "Juice", 80));

        // Customer

        System.out.print(
                "Enter Customer Name: ");

        String customerName =
                sc.nextLine();

        Customer customer =
                new Customer(customerName);

        // Display Menu

        restaurant.displayMenu();

        Cart cart = new Cart();

        char choice;

        do {

            System.out.print(
                    "\nEnter Item ID: ");

            int itemId =
                    sc.nextInt();

            for(MenuItem m : restaurant.menu) {

                if(m.id == itemId) {
                    cart.addItem(m);
                }
            }

            System.out.print(
                    "Add More Items? (y/n): ");

            choice =
                    sc.next().charAt(0);

        } while(choice == 'y' ||
                choice == 'Y');

        cart.displayCart();

        // Delivery Type

        System.out.println("\nDelivery Types");
        System.out.println("1. Normal Delivery");
        System.out.println("2. Fast Delivery");

        System.out.print(
                "Choose Delivery Type: ");

        int deliveryChoice =
                sc.nextInt();

        DeliveryFeeStrategy strategy;

        if(deliveryChoice == 1) {
            strategy =
                    new NormalDelivery();
        }
        else {
            strategy =
                    new FastDelivery();
        }

        double deliveryFee =
                strategy.calculateFee(5);

        double total =
                cart.getTotal();

        double finalAmount =
                total + deliveryFee;

        System.out.println(
                "\nDelivery Fee = Rs." +
                deliveryFee);

        System.out.println(
                "Total Amount = Rs." +
                finalAmount);

        // Payment

        System.out.print(
                "\nPayment Method (UPI/Card/Cash): ");

        String paymentType =
                sc.next();

        Payment payment =
                PaymentFactory.getPayment(
                        paymentType);

        if(payment != null) {
            payment.pay(finalAmount);
        }
        else {
            System.out.println(
                    "Invalid Payment Method");
            return;
        }

        // Order Creation

        Order order =
                new Order(101);

        order.addObserver(customer);

        order.notifyObservers(
                "Order Placed");

        Thread.sleep(1000);

        order.notifyObservers(
                "Preparing Food");

        Thread.sleep(2000);

        // Delivery Agent Assignment

        DeliveryAgent a1 =
                new DeliveryAgent("Agent A");

        DeliveryAgent a2 =
                new DeliveryAgent("Agent B");

        DeliveryThread t1 =
                new DeliveryThread(a1, 101);

        DeliveryThread t2 =
                new DeliveryThread(a2, 101);

        t1.start();
        t2.start();

        t1.join();
        t2.join();

        String agent =
                OrderManager
                .getInstance()
                .getAssignedAgent();

        order.notifyObservers(
                "Delivery Agent Assigned : "
                        + agent);

        Thread.sleep(1000);

        order.notifyObservers(
                "Out For Delivery");

        Thread.sleep(1000);

        order.notifyObservers(
                "Delivered");

        // Rating

        System.out.print(
                "\nGive Rating (1-5): ");

        int rating =
                sc.nextInt();

        System.out.println(
                "Rating Received: " +
                rating + "/5");

        sc.close();
    }
}