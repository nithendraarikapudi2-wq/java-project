import java.util.*;          // Collections
import java.io.*;            // File I/O

class Item {                 // OOP
    String name;
    int size;

    Item(String name, int size) {
        this.name = name;
        this.size = size;
    }

    public String toString() {
        return name + "(" + size + ")";
    }
}

class Bin {                  // OOP
    int capacity = 100;
    int used = 0;
    List<Item> items = new ArrayList<>();   // Collections

    boolean canFit(Item item) {
        return used + item.size <= capacity;
    }

    void addItem(Item item) {
        items.add(item);
        used += item.size;
    }

    double utilization() {
        return (double) used / capacity;
    }
}

interface PackingStrategy {   // Strategy Pattern
    void pack(List<Item> items, List<Bin> bins);
}

class FirstFitStrategy implements PackingStrategy {   // Strategy Pattern
    public void pack(List<Item> items, List<Bin> bins) {

        items.sort((a, b) -> b.size - a.size);   // Collections sorting (optimization)

        for (Item item : items) {
            boolean placed = false;
            for (Bin bin : bins) {
                if (bin.canFit(item)) {
                    bin.addItem(item);
                    placed = true;
                    break;
                }
            }
            if (!placed) {
                Bin newBin = new Bin();
                newBin.addItem(item);
                bins.add(newBin);               // Collections
            }
        }
    }
}

class BestFitStrategy implements PackingStrategy {    // Strategy Pattern
    public void pack(List<Item> items, List<Bin> bins) {

        items.sort((a, b) -> b.size - a.size);   // Collections sorting (optimization)

        for (Item item : items) {
            Bin bestBin = null;
            int minSpace = Integer.MAX_VALUE;

            for (Bin bin : bins) {
                if (bin.canFit(item)) {
                    int space = bin.capacity - (bin.used + item.size);
                    if (space < minSpace) {
                        minSpace = space;
                        bestBin = bin;
                    }
                }
            }

            if (bestBin != null) {
                bestBin.addItem(item);
            } else {
                Bin newBin = new Bin();
                newBin.addItem(item);
                bins.add(newBin);               // Collections
            }
        }
    }
}

public class Warehouse {    // OOP

    static List<Item> items = new ArrayList<>();   // Collections
    static List<Bin> bins = new ArrayList<>();     // Collections

    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);       // Input

        while (true) {

            System.out.println("\n===== Warehouse Bin Packing =====");
            System.out.println("1. Add Items");
            System.out.println("2. Show Item List");
            System.out.println("3. Pack Items");
            System.out.println("4. Export Packing Plan");
            System.out.println("5. Exit");
            System.out.print("Enter choice: ");

            int choice = sc.nextInt();
            sc.nextLine();

            if (choice == 1) {
                addItems(sc);
                System.out.println("Items added successfully.");
            }

            else if (choice == 2) {
                showItems();
            }

            else if (choice == 3) {
                packMenu(sc);
            }

            else if (choice == 4) {
                exportPlan();
                System.out.println("Export completed successfully.");
            }

            else if (choice == 5) {
                System.out.println("Exiting program.");
                break;
            }

            else {
                System.out.println("Invalid choice.");
            }
        }
    }

    static void addItems(Scanner sc) {   // Input
        while (true) {
            System.out.print("Enter item name: ");
            String name = sc.nextLine();

            System.out.print("Enter item size: ");
            int size = sc.nextInt();
            sc.nextLine();

            items.add(new Item(name, size));   // OOP + Collections

            System.out.print("Add another item? (y/n): ");
            if (sc.nextLine().equalsIgnoreCase("n")) {
                break;
            }
        }
    }

    static void showItems() {   // Collections
        if (items.isEmpty()) {
            System.out.println("No items added yet.");
            return;
        }
        System.out.println("Items List:");
        for (Item item : items) {
            System.out.println(item);
        }
    }

    static void packMenu(Scanner sc) {

        if (items.isEmpty()) {
            System.out.println("No items to pack.");
            return;
        }

        System.out.println("\nSelect Packing Strategy:");
        System.out.println("1. First-Fit");
        System.out.println("2. Best-Fit");
        System.out.print("Enter option: ");

        int option = sc.nextInt();
        sc.nextLine();

        PackingStrategy strategy;

        if (option == 1) {
            strategy = new FirstFitStrategy();
        } else {
            strategy = new BestFitStrategy();
        }

        bins.clear();
        strategy.pack(new ArrayList<>(items), bins);  // Collections

        System.out.println("Packing completed successfully.");
        System.out.println("Total bins used: " + bins.size());
    }

static void exportPlan() {   
    try {
        BufferedWriter plan = new BufferedWriter(new FileWriter("packing_plan.txt"));
        BufferedWriter util = new BufferedWriter(new FileWriter("utilization.csv"));

        util.write("Bin,Utilization (%)\n");  

        int binNo = 1;
        for (Bin bin : bins) {
            
            plan.write("Bin " + binNo + ": ");
            for (Item item : bin.items) {
                plan.write(item + " ");
            }
            plan.newLine();

        
            double percent = bin.utilization() * 100;
            util.write(binNo + "," + String.format("%.2f%%", percent)); // 2 decimal points + % symbol
            util.newLine();

            binNo++;
        }

        plan.close();
        util.close();

    } catch (IOException e) {
        System.out.println("File error occurred.");
    }
}
}