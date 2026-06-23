package parking;

import java.util.ArrayList;
import java.util.List;

/**
 * Custom Min-Heap for ParkingSlot.
 * Root always holds the slot NEAREST to entry (smallest distance).
 * Insert: O(log n) | Extract-Min: O(log n) | Peek: O(1)
 */
public class MinHeap {
    private List<ParkingSlot> heap;

    public MinHeap() {
        this.heap = new ArrayList<>();
    }

    // ── Helper: index math ──────────────────────────────
    private int parent(int i)    { return (i - 1) / 2; }
    private int leftChild(int i) { return 2 * i + 1; }
    private int rightChild(int i){ return 2 * i + 2; }

    private void swap(int i, int j) {
        ParkingSlot tmp = heap.get(i);
        heap.set(i, heap.get(j));
        heap.set(j, tmp);
    }

    // ── Insert a slot into the heap ──────────────────────
    public void insert(ParkingSlot slot) {
        heap.add(slot);
        heapifyUp(heap.size() - 1);
    }

    private void heapifyUp(int i) {
        while (i > 0 && heap.get(i).compareTo(heap.get(parent(i))) < 0) {
            swap(i, parent(i));
            i = parent(i);
        }
    }

    // ── Extract nearest (minimum distance) slot ──────────
    public ParkingSlot extractMin() {
        if (heap.isEmpty()) return null;
        ParkingSlot min = heap.get(0);
        ParkingSlot last = heap.remove(heap.size() - 1);
        if (!heap.isEmpty()) {
            heap.set(0, last);
            heapifyDown(0);
        }
        return min;
    }

    private void heapifyDown(int i) {
        int smallest = i;
        int left  = leftChild(i);
        int right = rightChild(i);
        int size  = heap.size();

        if (left < size && heap.get(left).compareTo(heap.get(smallest)) < 0)
            smallest = left;
        if (right < size && heap.get(right).compareTo(heap.get(smallest)) < 0)
            smallest = right;

        if (smallest != i) {
            swap(i, smallest);
            heapifyDown(smallest);
        }
    }

    // ── Peek nearest without removing ────────────────────
    public ParkingSlot peekMin() {
        return heap.isEmpty() ? null : heap.get(0);
    }

    public boolean isEmpty()  { return heap.isEmpty(); }
    public int size()         { return heap.size(); }

    // Re-insert a slot (used after freeing) ──────────────
    public void addFreeSlot(ParkingSlot slot) {
        // Only add if not already present
        for (ParkingSlot s : heap) {
            if (s.getSlotId() == slot.getSlotId()) return;
        }
        insert(slot);
    }

    // Remove a specific slot (when it gets occupied) ─────
    public void removeSlot(int slotId) {
        int idx = -1;
        for (int i = 0; i < heap.size(); i++) {
            if (heap.get(i).getSlotId() == slotId) { idx = i; break; }
        }
        if (idx == -1) return;
        heap.remove(idx);
        // Rebuild heap
        for (int i = heap.size() / 2 - 1; i >= 0; i--) heapifyDown(i);
    }

    public List<ParkingSlot> getAllSlots() { return heap; }
}
