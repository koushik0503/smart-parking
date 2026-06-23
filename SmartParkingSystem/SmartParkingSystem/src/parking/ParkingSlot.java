package parking;

public class ParkingSlot implements Comparable<ParkingSlot> {
    private int slotId;
    private boolean isOccupied;
    private int distanceFromEntry; // in meters
    private String slotType;       // REGULAR, HANDICAPPED, EV
    private String vehiclePlate;   // null if empty

    public ParkingSlot(int slotId, int distanceFromEntry, String slotType) {
        this.slotId = slotId;
        this.distanceFromEntry = distanceFromEntry;
        this.slotType = slotType;
        this.isOccupied = false;
        this.vehiclePlate = null;
    }

    // Comparable for MinHeap — nearest slot has priority
    @Override
    public int compareTo(ParkingSlot other) {
        return Integer.compare(this.distanceFromEntry, other.distanceFromEntry);
    }

    public void occupy(String vehiclePlate) {
        this.isOccupied = true;
        this.vehiclePlate = vehiclePlate;
    }

    public void vacate() {
        this.isOccupied = false;
        this.vehiclePlate = null;
    }

    // Getters
    public int getSlotId()              { return slotId; }
    public boolean isOccupied()         { return isOccupied; }
    public int getDistanceFromEntry()   { return distanceFromEntry; }
    public String getSlotType()         { return slotType; }
    public String getVehiclePlate()     { return vehiclePlate; }

    @Override
    public String toString() {
        return String.format("Slot[%02d] | %s | %s | Distance: %dm",
                slotId,
                slotType,
                isOccupied ? "OCCUPIED (" + vehiclePlate + ")" : "FREE",
                distanceFromEntry);
    }
}
