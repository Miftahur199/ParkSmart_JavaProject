# ParkSmart

**A simple, modern desktop parking management system built with Java Swing and object-oriented programming.**

ParkSmart is an academic Java OOP project for managing a small parking facility. It provides two integrated screens for monitoring parking availability, registering and managing vehicles, calculating parking fees and issuing checkout receipts. Local file storage preserves active vehicles and collected revenue between application runs.

## Application preview

### Parking overview

![ParkSmart dashboard](docs/images/dashboard.png)

### Vehicle management

![ParkSmart vehicle management](docs/images/vehicle-management.png)

*Screenshots from the final macOS application. Owner names and vehicle numbers have been masked for privacy.*

## Features

- A dashboard with parked vehicle count, free slots, capacity, occupancy and total collected revenue.
- A visual grid of 20 parking spaces, with available and occupied states.
- Register cars and motorcycles; automatically allocate the first available slot.
- Search active vehicles by owner name or vehicle number.
- Update owner and registration number, with case-insensitive duplicate-number prevention.
- Check out vehicles, calculate parking charges, release their slots and display a receipt.
- Delete incorrect records without collecting a parking fee.
- Save active vehicle records, original entry times and cumulative revenue to a local file.
- Automatically restore saved data on startup.

## Parking rules

| Vehicle type | Hourly fee |
| --- | ---: |
| Car | BDT 30 |
| Motorcycle | BDT 10 |

- Capacity: 20 shared slots.
- Minimum billing: one hour. Partial hours are rounded up.
- Fee = billable hours multiplied by the hourly rate for the selected vehicle type.
- Revenue increases at checkout, not at registration. Deletion does not collect a fee.
- Vehicle type cannot be changed after registration.

These rates and capacity are demonstration settings, not commercial parking tariffs.

## Technology stack

| Technology | Purpose |
| --- | --- |
| Java 21 | Programming language and runtime |
| Java Swing / AWT | Desktop GUI and event handling |
| ArrayList | In-memory vehicle collection |
| Java Properties / NIO | Local file storage |
| LocalDateTime / Duration | Parking entry times and billing duration |
| Apache NetBeans / Ant | Project development and build |

No external libraries or database are required.

## Getting started

**Requirements:** JDK 21 and Apache NetBeans with Java/Ant support (developed using NetBeans IDE 32 on macOS).

1. Clone this repository using its GitHub **Code** menu, or download and extract the source archive.
2. Open NetBeans and choose **File > Open Project**. Select the `ParkSmart` folder containing `build.xml` and `nbproject/`.
3. Set the Java platform to JDK 21 if necessary.
4. Right-click the project and choose **Clean and Build**.
5. Run the project. The main class is `parksmart.Main`.

The Java source can also be compiled without an IDE from the project root:

```bash
mkdir -p out
javac -d out src/parksmart/*.java
java -cp out parksmart.Main
```

## How to use

1. Open **Manage Vehicles**, enter the owner name and vehicle number, and choose a vehicle type.
2. Click **Register vehicle**. The application assigns a free parking slot.
3. Use **Dashboard** to view current parking availability and revenue.
4. To edit a record, select its table row, change the owner or number and click **Update**.
5. To check out, select the vehicle, click **Checkout vehicle**, and confirm. The receipt shows the billable duration and fee.
6. Close and reopen ParkSmart to restore previously saved data.

## Object-oriented design

| OOP principle | Implementation |
| --- | --- |
| Encapsulation | Private vehicle attributes exposed through getters and selected setters. |
| Inheritance | `Car` and `Motorcycle` extend the common `Vehicle` class. |
| Abstraction | The abstract `Vehicle` class defines `getVehicleType()` and `calculateFee(int hours)`. |
| Polymorphism | Both child classes override the abstract methods. The manager stores them as `Vehicle` references and invokes their respective fee calculation at runtime. |

## UML class diagram

![ParkSmart UML class diagram](docs/images/class-diagram.png)

The diagram shows all eight application classes and their main relationships. Styling helpers and some routine members are omitted for readability. The application classes also extend standard Swing classes where appropriate.

## Project structure

```text
ParkSmart/
├── src/
│   └── parksmart/
│       ├── Main.java
│       ├── MainFrame.java
│       ├── DashboardPanel.java
│       ├── VehiclePanel.java
│       ├── ParkingManager.java
│       ├── Vehicle.java
│       ├── Car.java
│       └── Motorcycle.java
├── nbproject/
├── build.xml
├── docs/
│   ├── class-diagram.mmd
│   └── images/
│       ├── dashboard.png
│       ├── vehicle-management.png
│       └── class-diagram.png
├── .gitignore
└── README.md
```

## Local data storage

ParkSmart automatically saves data to:

```text
~/ParkSmart-data/parking-data.properties
```

The file is created after the first successful data-changing operation. It stores active vehicles and cumulative revenue, including the original entry time for each vehicle. Saves use a temporary file before replacing the main data file to reduce the risk of incomplete writes. This local file is not part of the source repository and should not be published.

## Verification and limitations

Manual testing on the development Mac confirmed vehicle registration, slot allocation, dashboard synchronization, car and motorcycle billing, checkout receipts and restoring a vehicle and revenue after restarting. The project does not claim automated test coverage.

ParkSmart is a single-user educational application. It does not provide concurrent multi-user access, authentication, payment processing, encrypted storage or a historical receipt ledger. Run only one instance at a time. The receipt is a display of a calculated fee, not proof of a separately verified payment. Keep local data backed up if needed.

---

Built as an academic Java OOP project to demonstrate practical desktop software development, GUI design and object-oriented principles.
