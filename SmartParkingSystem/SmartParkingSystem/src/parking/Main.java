package parking;

import java.util.Scanner;

/**
 * Main entry point — Console Menu for Smart Parking System
 */
public class Main {

    private static ParkingLot parkingLot;
    private static Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {
        System.out.println("╔══════════════════════════════════════════╗");
        System.out.println("║     🚗 SMART PARKING SYSTEM v1.0 🚗      ║");
        System.out.println("║       Powered by Heap + Graph DSA        ║");
        System.out.println("╚══════════════════════════════════════════╝");

        System.out.print("\nEnter parking lot name (or press Enter for 'CityPark'): ");
        String name = scanner.nextLine().trim();
        if (name.isEmpty()) name = "CityPark";

        System.out.print("Enter total number of slots (or press Enter for 12): ");
        String slotInput = scanner.nextLine().trim();
        int totalSlots = slotInput.isEmpty() ? 12 : Integer.parseInt(slotInput);

        parkingLot = new ParkingLot(name, totalSlots);

        // Option to open GUI
        System.out.print("\nOpen Visual GUI? (y/n): ");
        String guiChoice = scanner.nextLine().trim();
        if (guiChoice.equalsIgnoreCase("y")) {
            javax.swing.SwingUtilities.invokeLater(() -> new ParkingGUI(parkingLot));
        }

        showMenu();
    }

    private static void showMenu() {
        while (true) {
            System.out.println("\n" + "─".repeat(45));
            System.out.println("           📋 MAIN MENU");
            System.out.println("─".repeat(45));
            System.out.println("  1. 🚗 Park a Vehicle");
            System.out.println("  2. 🚪 Remove a Vehicle (Exit)");
            System.out.println("  3. 🅿️  View All Slots");
            System.out.println("  4. 🔍 Search Vehicle");
            System.out.println("  5. ⏳ View Waiting Queue");
            System.out.println("  6. 📋 View Parking History");
            System.out.println("  7. 📊 View Statistics");
            System.out.println("  8. 🗺️  View Graph Layout");
            System.out.println("  9. 🖥️  Open GUI");
            System.out.println("  0. ❌ Exit");
            System.out.println("─".repeat(45));
            System.out.print("  Enter choice: ");

            String choice = scanner.nextLine().trim();

            switch (choice) {
                case "1": parkVehicleMenu();   break;
                case "2": removeVehicleMenu(); break;
                case "3": parkingLot.displayAllSlots(); break;
                case "4": searchVehicleMenu(); break;
                case "5": parkingLot.getWaitingQueue().printQueue(); break;
                case "6": parkingLot.getHistory().printAllHistory(); break;
                case "7": parkingLot.printStats(); break;
                case "8": break; // graph print handled in ParkingLot
                case "9":
                    javax.swing.SwingUtilities.invokeLater(() -> new ParkingGUI(parkingLot));
                    break;
                case "0":
                    System.out.println("\n👋 Thank you for using SmartPark! Goodbye!");
                    System.exit(0);
                default:
                    System.out.println("⚠️  Invalid choice. Try again.");
            }
        }
    }

    private static void parkVehicleMenu() {
        System.out.println("\n🚗 PARK A VEHICLE");
        System.out.println("─".repeat(30));

        System.out.print("  Plate Number : ");
        String plate = scanner.nextLine().trim().toUpperCase();

        System.out.print("  Owner Name   : ");
        String owner = scanner.nextLine().trim();

        System.out.println("  Vehicle Type : 1. CAR  2. BIKE  3. EV");
        System.out.print("  Choose (1/2/3): ");
        String typeChoice = scanner.nextLine().trim();
        String type;
        switch (typeChoice) {
            case "2": type = "BIKE"; break;
            case "3": type = "EV";   break;
            default:  type = "CAR";  break;
        }

        Vehicle vehicle = new Vehicle(plate, owner, type);
        parkingLot.parkVehicle(vehicle);
    }

    private static void removeVehicleMenu() {
        System.out.println("\n🚪 REMOVE A VEHICLE");
        System.out.println("─".repeat(30));
        System.out.print("  Enter Plate Number: ");
        String plate = scanner.nextLine().trim().toUpperCase();
        parkingLot.removeVehicle(plate);
    }

    private static void searchVehicleMenu() {
        System.out.println("\n🔍 SEARCH VEHICLE");
        System.out.println("─".repeat(30));
        System.out.print("  Enter Plate Number: ");
        String plate = scanner.nextLine().trim().toUpperCase();
        parkingLot.searchVehicle(plate);
    }
}
