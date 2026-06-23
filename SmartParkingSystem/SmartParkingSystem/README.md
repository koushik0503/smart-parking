# 🚗 Smart Parking System with Slot Optimization

## How to Run in IntelliJ IDEA

### Step 1 — Import Project
1. Open IntelliJ IDEA
2. File → Open → Select the `SmartParkingSystem` folder
3. Click OK

### Step 2 — Set Source Root
1. Right-click on `src` folder
2. Mark Directory As → Sources Root

### Step 3 — Run
1. Open `Main.java`
2. Click the green ▶️ Run button (top right)
3. Or right-click Main.java → Run 'Main.main()'

---

## 🗂️ Project Structure
```
SmartParkingSystem/
└── src/
    └── parking/
        ├── ParkingSlot.java      → Slot data model
        ├── Vehicle.java          → Vehicle data model
        ├── MinHeap.java          → Nearest slot finder (O log n)
        ├── Graph.java            → Parking map + Dijkstra's algorithm
        ├── WaitingQueue.java     → Queue for full lot
        ├── BillingSystem.java    → Fee calculator with receipt
        ├── ParkingHistory.java   → Complete activity log
        ├── ParkingLot.java       → Main logic controller
        ├── ParkingGUI.java       → Visual Swing UI
        └── Main.java             → Entry point + console menu
```

## 🧠 Data Structures Used
| DS/Algo | Where | Why |
|---|---|---|
| Min-Heap | MinHeap.java | Find nearest free slot in O(log n) |
| Graph (Adj List) | Graph.java | Model parking lot layout |
| Dijkstra's Algorithm | Graph.java | Shortest path from entry to slot |
| HashMap | ParkingLot.java | O(1) vehicle lookup by plate |
| Queue (LinkedList) | WaitingQueue.java | FIFO waiting list |
| ArrayList | ParkingHistory.java | Activity log |

## ✨ Features
- Find & assign nearest available parking slot automatically
- Visual GUI with color-coded slot grid (green/red/blue/purple)
- Entry/exit simulation with time tracking
- Automatic fee calculation with printed receipt
- Waiting queue when lot is full
- Search vehicle by plate number
- Complete parking history log
- Statistics dashboard
- Auto-refresh GUI every 5 seconds
