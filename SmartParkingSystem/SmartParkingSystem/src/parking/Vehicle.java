package parking;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class Vehicle {
    private String plateNumber;
    private String ownerName;
    private String vehicleType;    // CAR, BIKE, EV
    private LocalDateTime entryTime;
    private LocalDateTime exitTime;
    private int assignedSlotId;

    private static final DateTimeFormatter FORMATTER =
            DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss");

    public Vehicle(String plateNumber, String ownerName, String vehicleType) {
        this.plateNumber   = plateNumber;
        this.ownerName     = ownerName;
        this.vehicleType   = vehicleType;
        this.entryTime     = LocalDateTime.now();
        this.assignedSlotId = -1;
    }

    public void setExitTime() {
        this.exitTime = LocalDateTime.now();
    }

    public long getParkingDurationMinutes() {
        if (exitTime == null) {
            return java.time.Duration.between(entryTime, LocalDateTime.now()).toMinutes();
        }
        return java.time.Duration.between(entryTime, exitTime).toMinutes();
    }

    // Getters & Setters
    public String getPlateNumber()          { return plateNumber; }
    public String getOwnerName()            { return ownerName; }
    public String getVehicleType()          { return vehicleType; }
    public LocalDateTime getEntryTime()     { return entryTime; }
    public LocalDateTime getExitTime()      { return exitTime; }
    public int getAssignedSlotId()          { return assignedSlotId; }
    public void setAssignedSlotId(int id)   { this.assignedSlotId = id; }

    @Override
    public String toString() {
        return String.format("Vehicle[%s] | Owner: %s | Type: %s | Entry: %s | Slot: %d",
                plateNumber, ownerName, vehicleType,
                entryTime.format(FORMATTER), assignedSlotId);
    }
}
