package parking;

import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * ParkingHistory maintains a complete log of all parking events.
 * Stores entry/exit records for reporting and search.
 */
public class ParkingHistory {

    private static final DateTimeFormatter FORMATTER =
            DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss");

    // Inner class to store each history record
    public static class HistoryRecord {
        String plateNumber;
        String ownerName;
        String vehicleType;
        int    slotId;
        String entryTime;
        String exitTime;
        double amountPaid;
        long   durationMinutes;

        public HistoryRecord(Vehicle v, double fee) {
            this.plateNumber     = v.getPlateNumber();
            this.ownerName       = v.getOwnerName();
            this.vehicleType     = v.getVehicleType();
            this.slotId          = v.getAssignedSlotId();
            this.entryTime       = v.getEntryTime() != null
                    ? v.getEntryTime().format(FORMATTER) : "N/A";
            this.exitTime        = v.getExitTime() != null
                    ? v.getExitTime().format(FORMATTER) : "N/A";
            this.amountPaid      = fee;
            this.durationMinutes = v.getParkingDurationMinutes();
        }
    }

    private List<HistoryRecord> records;
    private double totalRevenue;

    public ParkingHistory() {
        this.records      = new ArrayList<>();
        this.totalRevenue = 0;
    }

    public void addRecord(Vehicle vehicle, double fee) {
        records.add(new HistoryRecord(vehicle, fee));
        totalRevenue += fee;
    }

    // Search history by plate number
    public void searchByPlate(String plate) {
        System.out.println("\n🔍 Search Results for: " + plate);
        System.out.println("─".repeat(60));
        boolean found = false;
        for (HistoryRecord r : records) {
            if (r.plateNumber.equalsIgnoreCase(plate)) {
                printRecord(r);
                found = true;
            }
        }
        if (!found) System.out.println("  No records found for: " + plate);
    }

    // Print all history
    public void printAllHistory() {
        if (records.isEmpty()) {
            System.out.println("📋 No parking history yet.");
            return;
        }
        System.out.println("\n📋 Complete Parking History (" + records.size() + " records):");
        System.out.println("─".repeat(60));
        int i = 1;
        for (HistoryRecord r : records) {
            System.out.printf("  #%d ", i++);
            printRecord(r);
        }
        System.out.printf("%n  💰 Total Revenue Collected: ₹ %.2f%n", totalRevenue);
    }

    private void printRecord(HistoryRecord r) {
        long hrs  = r.durationMinutes / 60;
        long mins = r.durationMinutes % 60;
        System.out.printf("  🚗 %s | %s | Slot: %d | %s → %s | %dh %dm | ₹%.2f%n",
                r.plateNumber, r.vehicleType, r.slotId,
                r.entryTime, r.exitTime, hrs, mins, r.amountPaid);
    }

    public int getTotalVehiclesServed() { return records.size(); }
    public double getTotalRevenue()     { return totalRevenue; }
    public List<HistoryRecord> getRecords() { return records; }
}
