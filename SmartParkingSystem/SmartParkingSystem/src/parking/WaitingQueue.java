package parking;

import java.util.LinkedList;
import java.util.Queue;

/**
 * WaitingQueue manages vehicles when the parking lot is full.
 * Uses FIFO Queue — first vehicle to arrive gets slot first.
 */
public class WaitingQueue {
    private Queue<Vehicle> queue;
    private int maxWaitCapacity;

    public WaitingQueue(int maxWaitCapacity) {
        this.queue            = new LinkedList<>();
        this.maxWaitCapacity  = maxWaitCapacity;
    }

    // Add vehicle to waiting list
    public boolean addToQueue(Vehicle vehicle) {
        if (queue.size() >= maxWaitCapacity) {
            System.out.println("❌ Waiting queue is also full! Cannot accommodate: "
                    + vehicle.getPlateNumber());
            return false;
        }
        queue.offer(vehicle);
        System.out.println("⏳ Vehicle " + vehicle.getPlateNumber()
                + " added to waiting queue. Position: " + queue.size());
        return true;
    }

    // Get next vehicle when a slot opens up
    public Vehicle getNextVehicle() {
        return queue.poll();
    }

    // Peek at front without removing
    public Vehicle peekNext() {
        return queue.peek();
    }

    public boolean isEmpty()    { return queue.isEmpty(); }
    public int size()           { return queue.size(); }
    public int getMaxCapacity() { return maxWaitCapacity; }

    public void printQueue() {
        if (queue.isEmpty()) {
            System.out.println("✅ No vehicles waiting.");
            return;
        }
        System.out.println("\n⏳ Waiting Queue (" + queue.size() + " vehicles):");
        System.out.println("─".repeat(40));
        int pos = 1;
        for (Vehicle v : queue) {
            System.out.printf("  %d. %s | Owner: %s | Type: %s%n",
                    pos++, v.getPlateNumber(), v.getOwnerName(), v.getVehicleType());
        }
    }
}
