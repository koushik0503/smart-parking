package parking;

import java.util.HashMap;
import java.util.Map;

/**
 * ParkingLot is the MAIN CONTROLLER.
 * Ties together: MinHeap + Graph + WaitingQueue + BillingSystem + ParkingHistory
 */
public class ParkingLot {

    private String lotName;
    private int totalSlots;
    private ParkingSlot[] slots;          // All slots array
    private MinHeap availableSlots;       // Free slots (nearest first)
    private Graph graph;                  // Parking lot graph
    private Map<String, Vehicle> parkedVehicles; // plate → Vehicle
    private WaitingQueue waitingQueue;
    private BillingSystem billing;
    private ParkingHistory history;

    public ParkingLot(String lotName, int totalSlots) {
        this.lotName         = lotName;
        this.totalSlots      = totalSlots;
        this.slots           = new ParkingSlot[totalSlots + 1];
        this.availableSlots  = new MinHeap();
        this.graph           = new Graph(totalSlots);
        this.parkedVehicles  = new HashMap<>();
        this.waitingQueue    = new WaitingQueue(10);
        this.billing         = new BillingSystem();
        this.history         = new ParkingHistory();

        initializeParkingLot();
    }

    // ── Setup slots and graph ────────────────────────────────────────────
    private void initializeParkingLot() {
        // Create slots: alternating REGULAR, HANDICAPPED, EV
        // Distance increases as slot number increases (rows in parking lot)
        String[] types = {"REGULAR", "HANDICAPPED", "EV"};
        for (int i = 1; i <= totalSlots; i++) {
            int distance   = (i - 1) * 10 + 5; // 5m, 15m, 25m ...
            String type    = types[(i - 1) % 3];
            slots[i]       = new ParkingSlot(i, distance, type);
            availableSlots.insert(slots[i]);
        }

        // Build graph: entry(0) → slot 1 → slot 2 → ... → slot N
        // Also add cross-connections (like a real parking lot grid)
        graph.addEdge(0, 1, 5);
        for (int i = 1; i < totalSlots; i++) {
            graph.addEdge(i, i + 1, 10); // lane connections
        }
        // Cross-aisle connections every 3 slots
        for (int i = 1; i + 3 <= totalSlots; i += 3) {
            graph.addEdge(i, i + 3, 8);
        }

        System.out.println("✅ " + lotName + " initialized with " + totalSlots + " slots.");
    }

    // ── PARK a vehicle ──────────────────────────────────────────────────
    public boolean parkVehicle(Vehicle vehicle) {
        if (availableSlots.isEmpty()) {
            System.out.println("🔴 Parking lot is FULL!");
            return waitingQueue.addToQueue(vehicle);
        }

        if (parkedVehicles.containsKey(vehicle.getPlateNumber())) {
            System.out.println("⚠️  Vehicle " + vehicle.getPlateNumber() + " is already parked!");
            return false;
        }

        // Get nearest available slot via MinHeap
        ParkingSlot nearest = availableSlots.extractMin();
        nearest.occupy(vehicle.getPlateNumber());
        vehicle.setAssignedSlotId(nearest.getSlotId());
        parkedVehicles.put(vehicle.getPlateNumber(), vehicle);

        // Get actual shortest path distance via Dijkstra
        int pathDist = graph.getShortestDistance(nearest.getSlotId());

        System.out.println("\n✅ Vehicle Parked Successfully!");
        System.out.println("   Plate    : " + vehicle.getPlateNumber());
        System.out.println("   Slot     : " + nearest.getSlotId()
                + " (" + nearest.getSlotType() + ")");
        System.out.println("   Distance : " + nearest.getDistanceFromEntry() + "m from entry");
        System.out.println("   Path     : " + pathDist + "m (shortest route via graph)");
        return true;
    }

    // ── REMOVE a vehicle ────────────────────────────────────────────────
    public void removeVehicle(String plateNumber) {
        Vehicle vehicle = parkedVehicles.get(plateNumber);
        if (vehicle == null) {
            System.out.println("❌ Vehicle " + plateNumber + " not found in parking lot.");
            return;
        }

        vehicle.setExitTime();
        int slotId        = vehicle.getAssignedSlotId();
        ParkingSlot slot  = slots[slotId];
        slot.vacate();
        availableSlots.addFreeSlot(slot);
        parkedVehicles.remove(plateNumber);

        double fee = billing.calculateFee(vehicle);
        history.addRecord(vehicle, fee);
        billing.printReceipt(vehicle);

        // Check if someone is waiting
        if (!waitingQueue.isEmpty()) {
            System.out.println("🔔 A slot is free! Assigning to next waiting vehicle...");
            Vehicle nextVehicle = waitingQueue.getNextVehicle();
            parkVehicle(nextVehicle);
        }
    }

    // ── DISPLAY all slot status ─────────────────────────────────────────
    public void displayAllSlots() {
        System.out.println("\n🅿️  " + lotName + " — Slot Status");
        System.out.println("═".repeat(60));

        int free = 0, occupied = 0;
        for (int i = 1; i <= totalSlots; i++) {
            System.out.println("  " + slots[i]);
            if (slots[i].isOccupied()) occupied++;
            else free++;
        }

        System.out.println("─".repeat(60));
        System.out.printf("  Total: %d | 🟢 Free: %d | 🔴 Occupied: %d%n",
                totalSlots, free, occupied);
        System.out.println("═".repeat(60));
    }

    // ── SEARCH a parked vehicle ─────────────────────────────────────────
    public void searchVehicle(String plateNumber) {
        Vehicle v = parkedVehicles.get(plateNumber);
        if (v != null) {
            System.out.println("\n🔍 Vehicle Found:");
            System.out.println("  " + v);
            System.out.println("  Parked for: " + v.getParkingDurationMinutes() + " minutes");
            System.out.printf("  Estimated fee so far: ₹ %.2f%n", billing.calculateFee(v));
        } else {
            System.out.println("❌ Vehicle " + plateNumber + " not found in current parking.");
            history.searchByPlate(plateNumber); // search history too
        }
    }

    // ── STATS ────────────────────────────────────────────────────────────
    public void printStats() {
        System.out.println("\n📊 Parking Lot Statistics:");
        System.out.println("─".repeat(40));
        System.out.println("  Lot Name       : " + lotName);
        System.out.println("  Total Slots    : " + totalSlots);
        System.out.println("  Currently Free : " + availableSlots.size());
        System.out.println("  Occupied       : " + parkedVehicles.size());
        System.out.println("  Waiting        : " + waitingQueue.size());
        System.out.println("  Total Served   : " + history.getTotalVehiclesServed());
        System.out.printf( "  Total Revenue  : ₹ %.2f%n", history.getTotalRevenue());
    }

    // ── Getters for GUI ──────────────────────────────────────────────────
    public ParkingSlot[] getSlots()                     { return slots; }
    public int getTotalSlots()                          { return totalSlots; }
    public MinHeap getAvailableSlots()                  { return availableSlots; }
    public Map<String, Vehicle> getParkedVehicles()     { return parkedVehicles; }
    public WaitingQueue getWaitingQueue()               { return waitingQueue; }
    public ParkingHistory getHistory()                  { return history; }
    public String getLotName()                          { return lotName; }
}
