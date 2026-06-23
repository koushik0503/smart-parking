package parking;

import java.time.format.DateTimeFormatter;

/**
 * BillingSystem calculates parking fees based on:
 * - Vehicle type (Car/Bike/EV)
 * - Duration parked (in minutes)
 * - First hour flat rate + per-hour rate after
 */
public class BillingSystem {

    // Rates per hour (in ₹)
    private static final double CAR_FIRST_HOUR  = 50.0;
    private static final double CAR_PER_HOUR    = 30.0;
    private static final double BIKE_FIRST_HOUR = 20.0;
    private static final double BIKE_PER_HOUR   = 10.0;
    private static final double EV_FIRST_HOUR   = 40.0;
    private static final double EV_PER_HOUR     = 20.0;
    private static final double EV_CHARGING_FEE = 15.0; // extra per hour for EVs

    private static final DateTimeFormatter FORMATTER =
            DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss");

    public double calculateFee(Vehicle vehicle) {
        long minutes = vehicle.getParkingDurationMinutes();
        if (minutes <= 0) minutes = 1; // minimum 1 minute

        double hours       = minutes / 60.0;
        String type        = vehicle.getVehicleType().toUpperCase();
        double fee         = 0;

        switch (type) {
            case "CAR":
                fee = calculateTieredFee(hours, CAR_FIRST_HOUR, CAR_PER_HOUR);
                break;
            case "BIKE":
                fee = calculateTieredFee(hours, BIKE_FIRST_HOUR, BIKE_PER_HOUR);
                break;
            case "EV":
                fee = calculateTieredFee(hours, EV_FIRST_HOUR, EV_PER_HOUR);
                fee += hours * EV_CHARGING_FEE; // charging fee on top
                break;
            default:
                fee = calculateTieredFee(hours, CAR_FIRST_HOUR, CAR_PER_HOUR);
        }

        return Math.round(fee * 100.0) / 100.0;
    }

    private double calculateTieredFee(double hours, double firstHourRate, double perHourRate) {
        if (hours <= 1.0) {
            return firstHourRate;
        }
        return firstHourRate + (hours - 1.0) * perHourRate;
    }

    public void printReceipt(Vehicle vehicle) {
        double fee     = calculateFee(vehicle);
        long minutes   = vehicle.getParkingDurationMinutes();
        long hrs       = minutes / 60;
        long mins      = minutes % 60;

        System.out.println("\n" + "═".repeat(45));
        System.out.println("         🅿️  SMART PARKING RECEIPT");
        System.out.println("═".repeat(45));
        System.out.printf("  Vehicle Plate  : %s%n",   vehicle.getPlateNumber());
        System.out.printf("  Owner          : %s%n",   vehicle.getOwnerName());
        System.out.printf("  Vehicle Type   : %s%n",   vehicle.getVehicleType());
        System.out.printf("  Slot Number    : %d%n",   vehicle.getAssignedSlotId());
        System.out.printf("  Entry Time     : %s%n",
                vehicle.getEntryTime() != null ? vehicle.getEntryTime().format(FORMATTER) : "N/A");
        System.out.printf("  Exit Time      : %s%n",
                vehicle.getExitTime()  != null ? vehicle.getExitTime().format(FORMATTER)  : "N/A");
        System.out.printf("  Duration       : %dh %dm%n", hrs, mins);
        System.out.println("─".repeat(45));
        System.out.printf("  TOTAL AMOUNT   : ₹ %.2f%n", fee);
        System.out.println("═".repeat(45));
        System.out.println("       Thank you for using SmartPark! 🚗");
        System.out.println("═".repeat(45) + "\n");
    }
}
