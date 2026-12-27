<div align="center">

# 🚆 IRCTC – Train Ticket Booking System

### Low-Level Design (LLD) using Java

![Java](https://img.shields.io/badge/Language-Java-orange?style=for-the-badge&logo=java)
![LLD](https://img.shields.io/badge/Design-Low%20Level%20Design-blue?style=for-the-badge)
![DSA](https://img.shields.io/badge/DSA-BitSet-green?style=for-the-badge)
![Storage](https://img.shields.io/badge/Storage-In%20Memory-purple?style=for-the-badge)
![Patterns](https://img.shields.io/badge/Design%20Patterns-Strategy%20%7C%20Builder%20%7C%20Singleton-red?style=for-the-badge)

**An in-memory railway reservation system inspired by IRCTC, built to demonstrate object-oriented programming, design patterns, segment-based seat allocation and concurrency handling.**

</div>

---

## 📌 Table of Contents

- [Problem Statement](#-problem-statement)
- [Requirements](#-requirements)
- [System Architecture](#-system-architecture)
- [Project Structure](#-project-structure)
- [Core Entities](#-core-entities)
- [Enums](#-enums)
- [Design Patterns](#-design-patterns)
- [BitSet-Based Seat Allocation](#-bitset-based-seat-allocation)
- [Booking Workflow](#-booking-workflow)
- [Ticket Status](#-ticket-status)
- [Cancellation and Promotion](#-cancellation-and-promotion)
- [Concurrency Handling](#-concurrency-handling)
- [Fare Calculation](#-fare-calculation)
- [Available Methods](#-available-methods)
- [Test Scenarios](#-test-scenarios)
- [Getting Started](#-getting-started)
- [Future Enhancements](#-future-enhancements)
- [Author](#-author)

---

## 📋 Problem Statement

Design and implement a train ticket booking system similar to IRCTC.

The system should allow users to search for trains, check seat availability, book tickets for multiple passengers, cancel reservations and check PNR status.

The entire system must be implemented in Java without a database or graphical user interface.

## 📋 Problem Statement

<p align="center">
  <img src="./Screenshot%202026-12-27%20222742.png" width="100%" alt="IRCTC LLD Problem Statement">
</p>

## 🎯 Design Decisions and Test Scenarios

<p align="center">
  <img src="./Screenshot%202026-12-27%20223038.png" width="100%" alt="Design Decisions, Test Scenarios and BitSet">
</p>

---

## 🎯 Requirements

### Must Have

- [x] Ordered train routes.
- [x] Search trains between source and destination.
- [x] Class-based seat availability.
- [x] Date-based seat inventory.
- [x] Segment-based seat occupancy.
- [x] Book 1–6 passengers in a single booking.
- [x] Generate a unique PNR.
- [x] Confirmed (CNF) status.
- [x] Reservation Against Cancellation (RAC) status.
- [x] Waiting List (WL) status.
- [x] Ticket cancellation.
- [x] Automatic RAC/WL promotion.
- [x] PNR status enquiry.
- [x] Prevent double booking.
- [x] Thread-safe seat allocation.
- [x] Distance-based fare calculation.
- [x] Input validation.
- [x] Custom exception handling.

### Future Requirements

- [ ] Dedicated Station entity.
- [ ] Coach-level seat management.
- [ ] Berth preferences.
- [ ] Tatkal quota.
- [ ] Ladies quota.
- [ ] Senior citizen quota.
- [ ] Dynamic pricing.
- [ ] Refund calculation.
- [ ] Payment integration.
- [ ] Email and SMS notifications.
- [ ] Database integration.
- [ ] REST APIs using Spring Boot.

---

## 🏗️ System Architecture

The application follows a layered architecture with clear separation of responsibilities.

```mermaid
flowchart TD
    A[Main / Client] --> B[BookingService]
    B --> C[TrainRepository]
    B --> D[SeatStrategy]
    D --> E[FirstFitStrategy]
    B --> F[Inventory]
    B --> G[Ticket Storage]
    F --> H[Seats]
    F --> I[Waiting Queue]
    G --> J[Ticket]
    J --> K[Passengers]
```

### Architecture Layers

| Layer | Responsibility |
|---|---|
| Client | Demonstrates booking and cancellation flows |
| Service | Handles business logic |
| Repository | Stores and retrieves train information |
| Model | Represents domain entities |
| Strategy | Implements seat allocation algorithms |
| Exception | Handles invalid requests and booking failures |

---

## 📂 Project Structure

```text
lld-irctc/
│
├── assets/
│   ├── problem-statement.webp
│   └── design-decisions.webp
│
├── src/
│   └── com/
│       └── interview/
│           └── railwaybooking/
│               │
│               ├── Main.java
│               │
│               ├── model/
│               │   ├── Train.java
│               │   ├── Seat.java
│               │   ├── SeatClass.java
│               │   ├── Passenger.java
│               │   ├── Ticket.java
│               │   ├── Status.java
│               │   └── Inventory.java
│               │
│               ├── repository/
│               │   └── TrainRepository.java
│               │
│               ├── service/
│               │   └── BookingService.java
│               │
│               ├── strategy/
│               │   ├── SeatStrategy.java
│               │   └── FirstFitStrategy.java
│               │
│               └── exception/
│                   ├── BookingException.java
│                   ├── AlreadyCancelledException.java
│                   ├── InvalidRequestException.java
│                   ├── NotFoundException.java
│                   └── NotSeatsException.java
│
└── README.md
```

---

## 🧩 Core Entities

### 1. Train

Represents a train with its ordered stations, cumulative distances and class-wise seat capacity.

```java
public record Train(
    String number,
    List<String> stops,
    List<Integer> km,
    Map<SeatClass, Integer> seats
) {
}
```

Example route:

```text
Station A -----440 km----- Station B
                              |
                            200 km
                              |
                          Station C
                              |
                            360 km
                              |
                          Station D
```

| Station | Distance from start |
|---|---:|
| A | 0 km |
| B | 440 km |
| C | 640 km |
| D | 1000 km |

### 2. Seat

Represents an individual seat with segment-level occupancy using Java's `BitSet`.

```java
public class Seat {

    public final int number;
    private final BitSet occupied = new BitSet();

    public Seat(int number) {
        this.number = number;
    }

    public boolean isFree(int from, int to) {
        return occupied.get(from, to).isEmpty();
    }

    public void occupy(int from, int to) {
        occupied.set(from, to);
    }

    public void release(int from, int to) {
        occupied.clear(from, to);
    }
}
```

### 3. Passenger

Stores passenger information and allocation status.

```java
public class Passenger {

    public final String name;
    public Status status;
    public Seat seat;

    public Passenger(String name) {
        this.name = name;
    }
}
```

### 4. Ticket

Represents a booking containing one or more passengers under a single PNR.

| Attribute | Type |
|---|---|
| pnr | String |
| key | String |
| from | int |
| to | int |
| fare | double |
| passengers | List\<Passenger\> |
| cancelled | boolean |

### 5. Inventory

Maintains seats and the waiting queue for a particular train, date and class.

```java
public class Inventory {

    public record Waiting(
        Ticket ticket,
        Passenger passenger
    ) {}

    public final List<Seat> seats;
    public final List<Waiting> queue = new ArrayList<>();
}
```

### 6. TrainRepository

Responsible for:

- Maintaining available trains.
- Searching trains by source and destination.
- Retrieving trains by train number.
- Validating unknown train numbers.

### 7. BookingService

The primary business logic component.

Responsibilities:

- Book tickets.
- Validate booking requests.
- Generate PNR numbers.
- Calculate fares.
- Allocate seats.
- Manage RAC and WL.
- Cancel tickets.
- Promote waiting passengers.
- Retrieve PNR status.
- Prevent concurrent double booking.

---

## 📊 Class Diagram

```mermaid
classDiagram

    class Train {
        +String number
        +List~String~ stops
        +List~Integer~ km
        +Map~SeatClass,Integer~ seats
    }

    class Seat {
        +int number
        -BitSet occupied
        +isFree(from, to) boolean
        +occupy(from, to) void
        +release(from, to) void
    }

    class Passenger {
        +String name
        +Status status
        +Seat seat
    }

    class Ticket {
        +String pnr
        +String key
        +int from
        +int to
        +double fare
        +List~Passenger~ passengers
        +boolean cancelled
    }

    class Inventory {
        +List~Seat~ seats
        +List~Waiting~ queue
    }

    class BookingService {
        +book()
        +cancel()
        +status()
        +availableSeats()
    }

    class SeatStrategy {
        <<interface>>
        +findSeat()
    }

    class FirstFitStrategy {
        +findSeat()
    }

    class TrainRepository {
        +getInstance()
        +get()
        +search()
    }

    BookingService --> TrainRepository
    BookingService --> SeatStrategy
    BookingService --> Inventory
    BookingService --> Ticket
    FirstFitStrategy ..|> SeatStrategy
    Inventory *-- Seat
    Ticket *-- Passenger
    Passenger --> Seat
    TrainRepository --> Train
```

---

## 🔢 Enums

### SeatClass

Currently implemented classes:

```java
public enum SeatClass {

    SL(0.5),
    THREE_AC(1.5);

    public final double ratePerKm;

    SeatClass(double ratePerKm) {
        this.ratePerKm = ratePerKm;
    }
}
```

### Supported and Proposed Railway Classes

| Enum | Class | Current Status |
|---|---|---|
| SL | Sleeper | Implemented |
| THREE_AC | AC 3 Tier | Implemented |
| TWO_AC | AC 2 Tier | Planned |
| FIRST_AC | AC First Class | Planned |
| CC | AC Chair Car | Planned |
| EC | Executive Chair Car | Planned |
| GENERAL | General Class | Planned |
| SECOND_SITTING | Second Sitting | Planned |
| THREE_E | AC 3 Economy | Planned |

### Status

```java
public enum Status {
    CNF,
    RAC,
    WL,
    CANCELLED
}
```

| Status | Description |
|---|---|
| CNF | Confirmed seat |
| RAC | Reservation Against Cancellation |
| WL | Waiting list |
| CANCELLED | Booking cancelled |

### Additional Enums for Future Extension

```java
public enum BerthType {
    LOWER,
    MIDDLE,
    UPPER,
    SIDE_LOWER,
    SIDE_UPPER
}
```

```java
public enum Gender {
    MALE,
    FEMALE,
    OTHER
}
```

```java
public enum Quota {
    GENERAL,
    TATKAL,
    PREMIUM_TATKAL,
    LADIES,
    SENIOR_CITIZEN,
    DIVYANGJAN
}
```

---

## 🎨 Design Patterns

### 1. Strategy Pattern

Used for interchangeable seat allocation algorithms.

```mermaid
classDiagram
    class SeatStrategy {
        <<interface>>
        +findSeat(seats, from, to) Optional
    }

    class FirstFitStrategy {
        +findSeat(seats, from, to) Optional
    }

    class BookingService {
        -SeatStrategy strategy
        +book()
    }

    FirstFitStrategy ..|> SeatStrategy
    BookingService --> SeatStrategy
```

**Interface:**

```java
public interface SeatStrategy {

    Optional<Seat> findSeat(
        List<Seat> seats,
        int from,
        int to
    );
}
```

**Implementation:**

```java
public class FirstFitStrategy implements SeatStrategy {

    @Override
    public Optional<Seat> findSeat(
            List<Seat> seats, int from, int to) {

        return seats.stream()
                .filter(s -> s.isFree(from, to))
                .findFirst();
    }
}
```

**Future strategies:**

- FirstFitStrategy
- LowerBerthStrategy
- RandomSeatStrategy
- BerthPreferenceStrategy
- GroupSeatStrategy

### 2. Builder Pattern

Used to construct `Ticket` objects with multiple attributes.

```java
Ticket ticket = new Ticket.Builder()
        .pnr("PNR1001")
        .key("12309|2026-12-28|SL")
        .segment(0, 3)
        .fare(500.0)
        .passengers(passengers)
        .build();
```

**Advantages:**

- Readable object creation.
- Avoids long constructors.
- Supports future extensions.
- Separates object construction from business logic.

### 3. Singleton Pattern

Used in `TrainRepository` to maintain a single repository instance.

```java
private static final TrainRepository INSTANCE =
        new TrainRepository();

private TrainRepository() {
}

public static TrainRepository getInstance() {
    return INSTANCE;
}
```

**Advantages:**

- Single shared train repository.
- Centralized train management.
- Avoids unnecessary repository objects.

---

## 🧠 BitSet-Based Seat Allocation

One of the most important concepts in this project is **segment-based seat occupancy**.

A seat should not be considered occupied for the entire train journey when a passenger books only a portion of the route.

### Example Route

```text
A -------- B -------- C -------- D
     0           1          2
```

There are four stations but only three journey segments.

| Bit Index | Segment |
|---|---|
| 0 | A → B |
| 1 | B → C |
| 2 | C → D |

### Initial Seat State

```text
Segment     A-B     B-C     C-D
Bit          0       0       0
```

`0 = Free`

`1 = Occupied`

### Passenger 1 books A → C

```text
Segment     A-B     B-C     C-D
Bit          1       1       0
```

### Passenger 2 books C → D

The same seat can be allocated because the journey segments do not overlap.

```text
Segment     A-B     B-C     C-D
Bit          1       1       1
```

### Overlapping Booking

If another passenger requests B → D, the seat is unavailable.

```text
A -------- B -------- C -------- D
     1          1          1

           |---- Requested ----|
```

### BitSet Operations

```java
BitSet occupied = new BitSet();

// Occupy A to C
occupied.set(0, 2);

// Check availability of C to D
boolean free = occupied.get(2, 3).isEmpty();

// Occupy C to D
occupied.set(2, 3);

// Release A to C
occupied.clear(0, 2);
```

Java's BitSet uses an inclusive starting index and exclusive ending index.

```text
[from, to)
```

### Why BitSet?

- Memory efficient.
- Compact representation of occupancy.
- Supports segment-level allocation.
- Allows seat reuse on non-overlapping journeys.
- Simple occupancy and release operations.
- Prevents overlapping reservations when combined with synchronization.

---

## 🗄️ Inventory Management

Inventory is maintained independently for every combination of:

```text
Train Number + Journey Date + Seat Class
```

### Inventory Key

```java
String key = trainNo + "|" + date + "|" + seatClass;
```

Example:

```text
12309|2026-12-28|SL
12309|2026-12-28|THREE_AC
12309|2026-12-29|SL
```

```mermaid
flowchart TD
    A[Inventory Manager] --> B[Train 12309]
    B --> C[Date 28 Dec]
    B --> D[Date 29 Dec]
    C --> E[Sleeper Inventory]
    C --> F[AC 3 Tier Inventory]
    D --> G[Sleeper Inventory]
    E --> H[Seats and Waiting Queue]
```

### Lazy Initialization

Inventory is created only when required.

```java
inventories.computeIfAbsent(
    key,
    k -> new Inventory(count)
);
```

This avoids creating inventory for every train and every possible date in advance.

---

## 🔄 Booking Workflow

```mermaid
flowchart TD
    A[Booking Request] --> B[Validate Request]
    B --> C[Get Train]
    C --> D[Validate Route and Date]
    D --> E[Get Inventory]
    E --> F[Lock Inventory]
    F --> G[Find Available Seat]
    G --> H{Seat Available?}
    H -->|Yes| I[Allocate CNF]
    H -->|No| J{RAC Available?}
    J -->|Yes| K[Assign RAC]
    J -->|No| L{WL Available?}
    L -->|Yes| M[Assign WL]
    L -->|No| N[Reject Booking]
    I --> O[Save Ticket]
    K --> O
    M --> O
    O --> P[Return PNR]
```

### Booking Steps

1. Validate passenger count.
2. Validate passenger names.
3. Retrieve train information.
4. Find source and destination indices.
5. Validate journey direction.
6. Validate journey date.
7. Retrieve class-wise inventory.
8. Calculate total fare.
9. Generate PNR.
10. Allocate seats using the strategy pattern.
11. Assign CNF, RAC or WL.
12. Store the ticket.
13. Return booking details.

---

## 🎫 Ticket Status

### CNF – Confirmed

The passenger receives an available seat.

### RAC – Reservation Against Cancellation

The passenger is placed in the RAC queue when confirmed seats are unavailable.

### WL – Waiting List

The passenger is placed in the waiting list after RAC capacity is exhausted.

### Current Simulation Limits

```java
private static final int RAC_LIMIT = 1;
private static final int WL_LIMIT = 1;
```

The limits are intentionally small to make testing easier.

| Confirmed Seats | RAC | WL | Result |
|---|---|---|---|
| Available | — | — | CNF |
| Full | Available | — | RAC |
| Full | Full | Available | WL |
| Full | Full | Full | Rejected |

**Note:** RAC is simulated as a waiting status in this implementation. Actual shared-berth allocation is a future enhancement.

---

## ❌ Cancellation and Promotion

When a confirmed ticket is cancelled, its occupied segments are released.

Waiting passengers are then considered for promotion.

```mermaid
flowchart TD
    A[Cancel PNR] --> B[Find Ticket]
    B --> C{Already Cancelled?}
    C -->|Yes| D[Throw Exception]
    C -->|No| E[Release Occupied Segments]
    E --> F[Mark Passengers Cancelled]
    F --> G[Remove Cancelled Queue Entries]
    G --> H[Check Waiting Queue]
    H --> I[Promote Eligible Passengers]
    I --> J[Relabel RAC and WL]
```

### Example

Before cancellation:

```text
Passenger A → CNF (Seat 1)
Passenger B → CNF (Seat 2)
Passenger C → RAC
Passenger D → WL
```

After Passenger A cancels:

```text
Passenger A → CANCELLED
Passenger B → CNF (Seat 2)
Passenger C → CNF (Seat 1)
Passenger D → RAC
```

Promotion depends on seat availability for the passenger's requested journey segments.

---

## 🔐 Concurrency Handling

Multiple users may attempt to book the same seat simultaneously.

Without synchronization, two users could receive the same seat for overlapping segments.

### Solution

Synchronize operations on the corresponding inventory object.

```java
synchronized (inventory) {

    // Check seat availability

    // Allocate seat

    // Update passenger status

    // Save booking
}
```

### Thread-Safe Data Structures

```java
private final Map<String, Inventory> inventories =
        new ConcurrentHashMap<>();

private final Map<String, Ticket> tickets =
        new ConcurrentHashMap<>();

private final AtomicInteger pnrCounter =
        new AtomicInteger(1000);
```

### Concurrency Flow

```mermaid
sequenceDiagram
    participant A as User A
    participant B as User B
    participant S as BookingService
    participant I as Inventory

    A->>S: Book last seat
    B->>S: Book last seat
    S->>I: Acquire lock for A
    I-->>S: Seat available
    S->>I: Occupy seat
    S-->>A: CNF
    S->>I: Release lock
    S->>I: Acquire lock for B
    I-->>S: Seat unavailable
    S-->>B: RAC or WL
```

### Benefits

- Prevents double booking.
- Protects inventory modifications.
- Supports concurrent requests.
- Uses atomic PNR generation.
- Allows independent inventories to be processed concurrently.

---

## 💰 Fare Calculation

Fare is calculated based on:

- Journey distance.
- Seat class.
- Number of passengers.

### Formula

```text
Distance = Destination KM - Source KM

Fare = Distance × Rate Per KM × Passenger Count
```

### Example

```text
Train: 12309

Source: A
Destination: D

Distance: 1000 km
Class: SL
Rate: ₹0.50/km
Passengers: 2

Total Fare = 1000 × 0.50 × 2

Total Fare = ₹1000
```

### Current Fare Rates

| Class | Rate per KM |
|---|---:|
| SL | ₹0.50 |
| THREE_AC | ₹1.50 |

These are illustrative rates for the LLD simulation, not actual IRCTC fares.

---

## ⚙️ Available Methods

### BookingService

| Method | Description |
|---|---|
| `book()` | Books tickets for 1–6 passengers |
| `cancel()` | Cancels an existing PNR |
| `status()` | Retrieves ticket status |
| `availableSeats()` | Counts available seats for a journey |
| `confirm()` | Allocates an available seat |
| `release()` | Releases occupied seats |
| `label()` | Assigns RAC/WL statuses |
| `stopIndex()` | Finds station position |
| `inventory()` | Retrieves or creates inventory |
| `key()` | Generates inventory key |
| `find()` | Retrieves a ticket by PNR |

### TrainRepository

| Method | Description |
|---|---|
| `getInstance()` | Returns singleton instance |
| `get()` | Retrieves train by number |
| `search()` | Searches trains by source and destination |

### SeatStrategy

| Method | Description |
|---|---|
| `findSeat()` | Finds a suitable available seat |

### Seat

| Method | Description |
|---|---|
| `isFree()` | Checks segment availability |
| `occupy()` | Occupies journey segments |
| `release()` | Releases journey segments |

---

## 💻 Usage Examples

### Search Trains

```java
List<Train> trains = TrainRepository
        .getInstance()
        .search("A", "D");
```

### Create Booking Service

```java
BookingService service =
        new BookingService(new FirstFitStrategy());
```

### Book Tickets

```java
Ticket ticket = service.book(
        "12309",
        LocalDate.now().plusDays(1),
        SeatClass.SL,
        "A",
        "D",
        List.of("Rahul", "Ravi")
);
```

### Check Seat Availability

```java
long available = service.availableSeats(
        "12309",
        LocalDate.now().plusDays(1),
        SeatClass.SL,
        "A",
        "D"
);

System.out.println("Available seats: " + available);
```

### Check PNR Status

```java
System.out.println(service.status(ticket.pnr));
```

### Cancel Ticket

```java
service.cancel(ticket.pnr);
```

### Sample Booking Output

```text
PNR1001 Rs.1000.0
[Rahul:CNF(seat1), Ravi:CNF(seat2)]
```

---

## 🧪 Test Scenarios

The `Main.java` class demonstrates booking, cancellation, validation and concurrency scenarios.

### Happy Path

- [x] Search trains between valid stations.
- [x] Book a confirmed ticket.
- [x] Reuse a seat on non-overlapping segments.
- [x] Retrieve PNR details.

### Full Train

- [x] Fill all confirmed seats.
- [x] Assign RAC.
- [x] Assign WL.
- [x] Reject booking when all limits are exhausted.

### Cancellation

- [x] Cancel a confirmed ticket.
- [x] Promote waiting passengers.
- [x] Reject repeated cancellation.
- [x] Reject unknown PNR.

### Validation

- [x] Reject reverse journey.
- [x] Reject more than six passengers.
- [x] Reject missing station.
- [x] Reject invalid passenger names.
- [x] Reject past journey dates.

### Concurrency

- [x] Two users competing for the last seat.
- [x] Two users cancelling the same PNR.
- [x] Prevent overlapping double booking.

### Expected Test Output

```text
PASS  Search train
PASS  Same seat reused
PASS  Full train gives RAC then WL
PASS  Reject after WL is full
PASS  Cancel promotes RAC and WL
PASS  Cancel twice fails
PASS  Unknown PNR fails
PASS  Wrong direction fails
PASS  7 passengers fail
PASS  Missing station fails
PASS  Two users, last seat: one gets it
PASS  Two users cancel same PNR: one succeeds
```

---

## ⚠️ Exception Handling

Custom exceptions provide meaningful error messages.

| Exception | Purpose |
|---|---|
| BookingException | Base booking exception |
| InvalidRequestException | Invalid booking parameters |
| NotFoundException | Unknown train or PNR |
| NotSeatsException | No CNF, RAC or WL capacity |
| AlreadyCancelledException | Repeated cancellation |

### Example

```java
try {

    service.cancel("PNR1001");

} catch (AlreadyCancelledException e) {

    System.out.println(e.getMessage());

} catch (NotFoundException e) {

    System.out.println(e.getMessage());
}
```

---

## ⏱️ Complexity Analysis

Let:

- `T` = Number of trains.
- `S` = Number of seats.
- `N` = Number of stations.
- `P` = Number of passengers.
- `Q` = Waiting queue size.
- `W` = Number of machine words covering the requested BitSet range.

| Operation | Time Complexity |
|---|---|
| Search train | O(T × N) |
| Find station index | O(N) |
| Retrieve inventory | O(1) average |
| Retrieve PNR | O(1) average |
| Find available seat | O(S × W) |
| Check availability | O(S × W) |
| Allocate group booking | O(P × S × W) |
| Promote waiting queue | O(Q × S × W) |

These complexities describe the main lookup and allocation operations; cancellation also includes queue removal and status updates.

---

## 🚀 Getting Started

### Prerequisites

- Java 17 or above.
- Git.
- IntelliJ IDEA or any Java IDE.

### Clone Repository

```bash
git clone https://github.com/ethyne2666/lld-irctc.git
```

### Open Project

```bash
cd lld-irctc
```

### Compile

```bash
javac -d out src/com/interview/railwaybooking/model/*.java src/com/interview/railwaybooking/exception/*.java src/com/interview/railwaybooking/repository/*.java src/com/interview/railwaybooking/service/*.java src/com/interview/railwaybooking/strategy/*.java src/com/interview/railwaybooking/Main.java
```

### Run

```bash
java -cp out com.interview.railwaybooking.Main
```

### Run Using IntelliJ IDEA

1. Open IntelliJ IDEA.
2. Clone or open the repository.
3. Configure JDK 17 or above.
4. Mark `src` as Sources Root.
5. Open `Main.java`.
6. Click Run.

---

## 🔮 Future Enhancements

### Domain Model

- [ ] Station entity.
- [ ] Route and RouteStop entities.
- [ ] Coach entity.
- [ ] Berth type.
- [ ] User entity.
- [ ] Passenger age and gender.
- [ ] Complete train schedules.

### Booking Features

- [ ] Date-based train search.
- [ ] Berth preference allocation.
- [ ] Group seat allocation.
- [ ] Tatkal booking.
- [ ] Ladies quota.
- [ ] Senior citizen quota.
- [ ] Partial passenger cancellation.
- [ ] Refund policies.
- [ ] Dynamic fare strategies.

### Backend Development

- [ ] Spring Boot REST APIs.
- [ ] MySQL/PostgreSQL.
- [ ] Redis caching.
- [ ] Payment gateway integration.
- [ ] Distributed concurrency control.
- [ ] Kafka notifications.
- [ ] JWT authentication.
- [ ] Docker deployment.
- [ ] JUnit and Mockito tests.

---

## 🛠️ Technology Stack

| Technology | Purpose |
|---|---|
| Java | Core implementation |
| OOP | Object-oriented architecture |
| Strategy Pattern | Seat allocation |
| Builder Pattern | Ticket construction |
| Singleton Pattern | Train repository |
| BitSet | Segment occupancy |
| ConcurrentHashMap | Concurrent storage |
| AtomicInteger | PNR generation |
| LocalDate | Journey dates |
| Java Collections | In-memory data management |
| Synchronization | Thread safety |

---

## 🎓 Learning Outcomes

- Low-Level System Design.
- Object-Oriented Programming.
- SOLID principles.
- Design patterns.
- Segment-based resource allocation.
- Java BitSet.
- Java Records.
- Java Streams.
- Java Collections Framework.
- Thread synchronization.
- ConcurrentHashMap.
- Atomic operations.
- Custom exception handling.
- In-memory inventory management.
- Booking and cancellation workflows.

---

## 👨‍💻 Author

**Charan Kumar**

Undergraduate | Software Development | System Design | Java

- GitHub: [ethyne2666](https://github.com/ethyne2666)
- Portfolio: [charankumar.com](https://charankumar.com)
- LinkedIn: [Charan Kumar](https://www.linkedin.com/in/charan-kumar-ab5568311/)

---

<div align="center">

### ⭐ If you found this project useful, consider giving it a star!

**Built with Java and designed for learning Low-Level System Design.**

</div>
