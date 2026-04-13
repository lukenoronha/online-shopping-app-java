import java.util.*;

public class OnlineShoppingApp {
    static class Product {
        int id;
        String name;
        int price;
        int weight; // in kg

        Product(int id, String name, int price, int weight) {
            this.id = id;
            this.name = name;
            this.price = price;
            this.weight = weight;
        }
    }

    static class Customer {
        String name;
        String email;
        String city;

        Customer(String name, String email, String city) {
            this.name = name;
            this.email = email;
            this.city = city;
        }
    }

    static final List<Product> products = Arrays.asList(
            new Product(1, "Headphones", 2000, 1),
            new Product(2, "Smartwatch", 5000, 1),
            new Product(3, "Mobile", 15000, 2),
            new Product(4, "Camera", 25000, 3),
            new Product(5, "Laptop", 40000, 5)
    );

    static List<Product> cart = new ArrayList<>();

    static final String[] cities = {"Mumbai", "Delhi", "Bengaluru", "Chennai", "Hyderabad"};
    static final int[][] deliveryGraph = {
            {0, 1400, 980, 1330, 710},     // Mumbai
            {1400, 0, 2150, 2200, 1550},   // Delhi
            {980, 2150, 0, 350, 570},      // Bengaluru
            {1330, 2200, 350, 0, 630},     // Chennai
            {710, 1550, 570, 630, 0}       // Hyderabad
    };

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        System.out.println("========== WELCOME TO ONLINE SHOPPING ==========");

        System.out.print("Enter your name: ");
        String name = sc.nextLine();
        System.out.print("Enter your email: ");
        String email = sc.nextLine();

        System.out.println("Select your city:");
        for (int i = 0; i < cities.length; i++) {
            System.out.println((i + 1) + ". " + cities[i]);
        }
        System.out.print("Enter city number: ");
        int cityIndex = sc.nextInt() - 1;
        sc.nextLine(); // consume newline

        if (cityIndex < 0 || cityIndex >= cities.length) {
            System.out.println("Invalid city. Exiting.");
            return;
        }

        Customer customer = new Customer(name, email, cities[cityIndex]);

        boolean running = true;
        while (running) {
            System.out.println("\n========== MENU ==========");
            System.out.println("1. View Products");
            System.out.println("2. Add Product to Cart");
            System.out.println("3. View Cart");
            System.out.println("4. Optimize Cart (Knapsack)");
            System.out.println("5. Estimate Delivery Time (Dijkstra)");
            System.out.println("6. Place Order");
            System.out.println("7. Exit");
            System.out.print("Choose an option: ");
            int choice = sc.nextInt();

            switch (choice) {
                case 1 -> showProducts();
                case 2 -> addProductToCart(sc);
                case 3 -> showCart();
                case 4 -> optimizeCart(sc);
                case 5 -> estimateDelivery(cityIndex);
                case 6 -> {
                    placeOrder(customer);
                    running = false;
                }
                case 7 -> {
                    System.out.println("Thank you for shopping with us!");
                    running = false;
                }
                default -> System.out.println("Invalid option. Try again.");
            }
        }
        sc.close();
    }

    static void showProducts() {
        System.out.println("\nAvailable Products:");
        System.out.println("---------------------------------------------");
        System.out.printf("%-5s %-15s %-10s %-10s%n", "ID", "Product", "Price", "Weight");
        for (Product p : products) {
            System.out.printf("%-5d %-15s Rs.%-9d %dkg%n", p.id, p.name, p.price, p.weight);
        }
        System.out.println("---------------------------------------------");
    }

    static void addProductToCart(Scanner sc) {
        showProducts();
        System.out.print("Enter product ID to add to cart: ");
        int id = sc.nextInt();

        for (Product p : products) {
            if (p.id == id) {
                cart.add(p);
                System.out.println(p.name + " added to your cart.");
                return;
            }
        }
        System.out.println("Product not found.");
    }

    static void showCart() {
        if (cart.isEmpty()) {
            System.out.println("Your cart is empty.");
            return;
        }

        System.out.println("\nYour Cart:");
        int total = 0, totalWeight = 0;
        System.out.println("---------------------------------------------");
        for (Product p : cart) {
            System.out.printf("%-15s Rs.%-9d %dkg%n", p.name, p.price, p.weight);
            total += p.price;
            totalWeight += p.weight;
        }
        System.out.println("---------------------------------------------");
        System.out.println("Total Items: " + cart.size());
        System.out.println("Total Price: Rs." + total);
        System.out.println("Total Weight: " + totalWeight + "kg");
    }

    static void optimizeCart(Scanner sc) {
        if (cart.isEmpty()) {
            System.out.println("Cart is empty. Add products first.");
            return;
        }

        System.out.print("Enter weight limit (in kg): ");
        int W = sc.nextInt();

        int n = cart.size();
        int[][] dp = new int[n + 1][W + 1];

        for (int i = 1; i <= n; i++) {
            Product p = cart.get(i - 1);
            for (int w = 1; w <= W; w++) {
                if (p.weight <= w) {
                    dp[i][w] = Math.max(p.price + dp[i - 1][w - p.weight], dp[i - 1][w]);
                } else {
                    dp[i][w] = dp[i - 1][w];
                }
            }
        }

        System.out.println("Best cart value within " + W + "kg: Rs." + dp[n][W]);
    }

    static void estimateDelivery(int destIndex) {
        int[] dist = new int[cities.length];
        boolean[] visited = new boolean[cities.length];
        Arrays.fill(dist, Integer.MAX_VALUE);
        dist[0] = 0; // From Mumbai warehouse (index 0)

        for (int i = 0; i < cities.length - 1; i++) {
            int u = getMinDistance(dist, visited);
            visited[u] = true;

            for (int v = 0; v < cities.length; v++) {
                if (!visited[v] && deliveryGraph[u][v] != 0 &&
                        dist[u] + deliveryGraph[u][v] < dist[v]) {
                    dist[v] = dist[u] + deliveryGraph[u][v];
                }
            }
        }

        int kms = dist[destIndex];
        int estimatedHours = kms / 60 + ((kms % 60 != 0) ? 1 : 0); // assuming avg 60km/hr

        System.out.println("Estimated delivery to " + cities[destIndex] + ":");
        System.out.println("Distance        : " + kms + " km");
        System.out.println("Estimated Time  : " + estimatedHours + " hours (by road)");
        System.out.println("Delivery within : 2 days max");
    }

    static int getMinDistance(int[] dist, boolean[] visited) {
        int min = Integer.MAX_VALUE, minIndex = -1;
        for (int i = 0; i < dist.length; i++) {
            if (!visited[i] && dist[i] < min) {
                min = dist[i];
                minIndex = i;
            }
        }
        return minIndex;
    }

    static void placeOrder(Customer customer) {
        if (cart.isEmpty()) {
            System.out.println("Cart is empty. Cannot place order.");
            return;
        }

        System.out.println("\n========== ORDER SUMMARY ==========");
        System.out.println("Customer Name : " + customer.name);
        System.out.println("Email         : " + customer.email);
        System.out.println("City          : " + customer.city);
        showCart();
        System.out.println("Order Status  : Confirmed");
        System.out.println("Thank you for shopping!");
    }
}
