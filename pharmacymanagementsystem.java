import java.util.*;
import java.io.*;
import java.time.*;
import java.time.format.DateTimeFormatter;

class Medicine {
    int id;
    String name;
    double price;
    int quantity;
    String expiry;

    Medicine(int id, String name, double price, int quantity, String expiry) {
        this.id = id;
        this.name = name;
        this.price = price;
        this.quantity = quantity;
        this.expiry = expiry;
    }

    @Override
    public String toString() {
        return id + "," + name + "," + price + "," + quantity + "," + expiry;
    }
}

class Sale {
    String medicineName;
    int quantitySold;
    double totalAmount;

    Sale(String medicineName, int quantitySold, double totalAmount) {
        this.medicineName = medicineName;
        this.quantitySold = quantitySold;
        this.totalAmount = totalAmount;
    }

    @Override
    public String toString() {
        return medicineName + "," + quantitySold + "," + totalAmount;
    }
}

public class pharmacymanagementsystem {
    static Scanner sc = new Scanner(System.in);
    static ArrayList<Medicine> inventory = new ArrayList<>();
    static ArrayList<Sale> salesReport = new ArrayList<>();

    static DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    // ---------- FILE HANDLING ----------
    static File inventoryFile = new File("inventory.txt");
    static File salesFile = new File("sales.txt");

    static void saveDataToFile() {
        try (PrintWriter pw = new PrintWriter(new FileWriter(inventoryFile))) {
            for (Medicine m : inventory) pw.println(m);
        } catch (IOException e) {
            System.out.println("Error saving inventory: " + e.getMessage());
        }

        try (PrintWriter pw = new PrintWriter(new FileWriter(salesFile))) {
            for (Sale s : salesReport) pw.println(s);
        } catch (IOException e) {
            System.out.println("Error saving sales: " + e.getMessage());
        }
    }

    static void loadDataFromFile() {
        inventory.clear();
        salesReport.clear();
        try (Scanner fileScanner = new Scanner(inventoryFile)) {
            while (fileScanner.hasNextLine()) {
                String[] data = fileScanner.nextLine().split(",");
                inventory.add(new Medicine(
                        Integer.parseInt(data[0]),
                        data[1],
                        Double.parseDouble(data[2]),
                        Integer.parseInt(data[3]),
                        data[4]
                ));
            }
        } catch (Exception ignored) {}

        try (Scanner fileScanner = new Scanner(salesFile)) {
            while (fileScanner.hasNextLine()) {
                String[] data = fileScanner.nextLine().split(",");
                salesReport.add(new Sale(data[0],
                        Integer.parseInt(data[1]),
                        Double.parseDouble(data[2])));
            }
        } catch (Exception ignored) {}
    }

    // ---------- FEATURES ----------
    static void addMedicine() {
        System.out.print("Enter Medicine ID: ");
        int id = sc.nextInt();
        sc.nextLine();
        System.out.print("Enter Medicine Name: ");
        String name = sc.nextLine();
        System.out.print("Enter Price: ");
        double price = sc.nextDouble();
        System.out.print("Enter Quantity: ");
        int quantity = sc.nextInt();
        sc.nextLine();
        System.out.print("Enter Expiry Date (DD/MM/YYYY): ");
        String expiry = sc.nextLine();

        inventory.add(new Medicine(id, name, price, quantity, expiry));
        saveDataToFile();
        System.out.println(" Medicine added successfully!\n");
    }

    static void displayMedicines() {
        System.out.println("\n--- Medicine Inventory ---");
        if (inventory.isEmpty()) {
            System.out.println("No medicines found!");
            return;
        }
        for (Medicine m : inventory) {
            System.out.println("ID: " + m.id + " | Name: " + m.name + " | Price: " + m.price +
                    " | Quantity: " + m.quantity + " | Expiry: " + m.expiry);
        }
        System.out.println();
    }

    static void generateBill() {
        sc.nextLine();
        System.out.print("Enter medicine name for billing: ");
        String name = sc.nextLine();
        System.out.print("Enter quantity: ");
        int qty = sc.nextInt();

        for (Medicine m : inventory) {
            if (m.name.equalsIgnoreCase(name)) {
                if (m.quantity >= qty) {
                    double total = qty * m.price;
                    m.quantity -= qty;
                    System.out.println("Bill generated: " + total);
                    salesReport.add(new Sale(m.name, qty, total));
                    saveDataToFile();
                    return;
                } else {
                    System.out.println("Not enough stock!");
                    return;
                }
            }
        }
        System.out.println(" Medicine not found!");
    }

    static void checkExpiryAlerts() {
        System.out.println("\n--- Expiry Alerts ---");
        LocalDate today = LocalDate.now();
        for (Medicine m : inventory) {
            try {
                LocalDate expiryDate = LocalDate.parse(m.expiry, formatter);
                if (expiryDate.isBefore(today)) {
                    System.out.println(" EXPIRED!!!: " + m.name + " (Expired on " + m.expiry + ")");
                } else if (expiryDate.isBefore(today.plusMonths(1))) {
                    System.out.println("Expiring soon: " + m.name + " (Expires on " + m.expiry + ")");
                }
            } catch (Exception e) {
                System.out.println("Invalid expiry format for " + m.name);
            }
        }
    }

    static void viewSalesReport() {
        System.out.println("\n--- Sales Report ---");
        if (salesReport.isEmpty()) {
            System.out.println("No sales recorded yet!");
            return;
        }

        double totalSales = 0;
        for (Sale s : salesReport) {
            System.out.println("Medicine: " + s.medicineName + " | Quantity Sold: " + s.quantitySold + " | Amount: ₹" + s.totalAmount);
            totalSales += s.totalAmount;
        }
        System.out.println("--------------------------------");
        System.out.println(" Total Sales: ₹" + totalSales + "\n");
    }

    public static void main(String[] args) {
        loadDataFromFile();
        int choice;
        do {
            System.out.println("\n===  Pharmacy Management System ===");
            System.out.println("1. Add Medicine");
            System.out.println("2. Display Medicines");
            System.out.println("3. Generate Bill");
            System.out.println("4. Check Expiry Alerts");
            System.out.println("5. View Sales Report");
            System.out.println("6. Exit");
            System.out.print("Enter your choice: ");
            choice = sc.nextInt();

            switch (choice) {
                case 1 -> addMedicine();
                case 2 -> displayMedicines();
                case 3 -> generateBill();
                case 4 -> checkExpiryAlerts();
                case 5 -> viewSalesReport();
                case 6 -> {
                    saveDataToFile();
                    System.out.println(" Exiting... Data saved in files.");
                }
                default -> System.out.println("Invalid choice!");
            }
        } while (choice != 6);
    }
}
