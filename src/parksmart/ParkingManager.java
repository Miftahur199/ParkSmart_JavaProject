package parksmart;

import java.util.ArrayList;
import java.util.Properties;
import java.time.LocalDateTime;
import java.time.Duration;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.*;

public class ParkingManager {

    private ArrayList<Vehicle> vehicles = new ArrayList<>();

    private int capacity = 20;
    private int totalRevenue = 0;

    // Data file location
    private final Path dataFile = Paths.get(
            System.getProperty("user.home"),
            "ParkSmart-data",
            "parking-data.properties");

    // Constructor
    public ParkingManager() {
        loadData();
    }

    // Register vehicle
    public Vehicle addVehicle(String ownerName,
                              String vehicleNumber,
                              String type) {

        if (ownerName.trim().isEmpty()
                || vehicleNumber.trim().isEmpty()) {

            throw new IllegalArgumentException(
                    "Please fill all fields.");
        }

        if (findVehicle(vehicleNumber) != null) {

            throw new IllegalArgumentException(
                    "Vehicle already exists.");
        }

        int slot = findAvailableSlot();

        if (slot == -1) {

            throw new IllegalArgumentException(
                    "Parking is full.");
        }

        Vehicle vehicle = createVehicle(
                ownerName.trim(),
                vehicleNumber.trim(),
                type,
                slot);

        ArrayList<Vehicle> updated =
                new ArrayList<>(vehicles);

        updated.add(vehicle);

        saveData(updated, totalRevenue);

        vehicles = updated;

        return vehicle;
    }

    // Create car or motorcycle
    private Vehicle createVehicle(String ownerName,
                                  String vehicleNumber,
                                  String type,
                                  int slot) {

        if (type.equals("Car")) {

            return new Car(
                    ownerName, vehicleNumber, slot);

        } else if (type.equals("Motorcycle")) {

            return new Motorcycle(
                    ownerName, vehicleNumber, slot);

        } else {

            throw new IllegalArgumentException(
                    "Invalid vehicle type.");
        }
    }

    // Search vehicle
    public Vehicle findVehicle(String vehicleNumber) {

        for (Vehicle vehicle : vehicles) {

            if (vehicle.getVehicleNumber()
                    .equalsIgnoreCase(vehicleNumber.trim())) {

                return vehicle;
            }
        }

        return null;
    }

    // Update vehicle information
    public void updateVehicle(String oldNumber,
                              String ownerName,
                              String newNumber) {

        Vehicle vehicle = findVehicle(oldNumber);

        if (vehicle == null) {

            throw new IllegalArgumentException(
                    "Vehicle not found.");
        }

        if (ownerName.trim().isEmpty()
                || newNumber.trim().isEmpty()) {

            throw new IllegalArgumentException(
                    "Please fill all fields.");
        }

        Vehicle existing = findVehicle(newNumber);

        if (existing != null && existing != vehicle) {

            throw new IllegalArgumentException(
                    "Vehicle already exists.");
        }

        String previousOwner = vehicle.getOwnerName();
        String previousNumber = vehicle.getVehicleNumber();

        vehicle.setOwnerName(ownerName.trim());
        vehicle.setVehicleNumber(newNumber.trim());

        try {

            saveData(vehicles, totalRevenue);

        } catch (IllegalArgumentException e) {

            vehicle.setOwnerName(previousOwner);
            vehicle.setVehicleNumber(previousNumber);

            throw e;
        }
    }

    // Check parking slot
    public boolean isSlotOccupied(int slot) {

        for (Vehicle vehicle : vehicles) {

            if (vehicle.getParkingSlot() == slot) {

                return true;
            }
        }

        return false;
    }

    // Find available parking slot
    public int findAvailableSlot() {

        for (int i = 1; i <= capacity; i++) {

            if (!isSlotOccupied(i)) {

                return i;
            }
        }

        return -1;
    }

    // Calculate parking duration
    public int calculateHours(Vehicle vehicle) {

        long milliseconds = Duration.between(
                vehicle.getEntryTime(),
                LocalDateTime.now()
        ).toMillis();

        int hours = (int) Math.ceil(
                milliseconds / 3600000.0);

        if (hours < 1) {

            hours = 1;
        }

        return hours;
    }

    // Checkout and generate receipt
    public String checkoutVehicle(String vehicleNumber) {

        Vehicle vehicle = findVehicle(vehicleNumber);

        if (vehicle == null) {

            throw new IllegalArgumentException(
                    "Vehicle not found.");
        }

        int hours = calculateHours(vehicle);

        int fee = vehicle.calculateFee(hours);

        ArrayList<Vehicle> updated =
                new ArrayList<>(vehicles);

        updated.remove(vehicle);

        int newRevenue = totalRevenue + fee;

        saveData(updated, newRevenue);

        vehicles = updated;
        totalRevenue = newRevenue;

        return "ParkSmart Receipt"
                + "\nOwner: " + vehicle.getOwnerName()
                + "\nVehicle: " + vehicle.getVehicleNumber()
                + "\nType: " + vehicle.getVehicleType()
                + "\nSlot: " + vehicle.getParkingSlot()
                + "\nBillable Hours: " + hours
                + "\nTotal Fee: BDT " + fee;
    }

    // Delete vehicle without collecting fee
    public void removeVehicle(String vehicleNumber) {

        Vehicle vehicle = findVehicle(vehicleNumber);

        if (vehicle == null) {

            throw new IllegalArgumentException(
                    "Vehicle not found.");
        }

        ArrayList<Vehicle> updated =
                new ArrayList<>(vehicles);

        updated.remove(vehicle);

        saveData(updated, totalRevenue);

        vehicles = updated;
    }

    // Save all parking data
    private void saveData(ArrayList<Vehicle> records,
                          int revenue) {

        Properties properties = new Properties();

        properties.setProperty(
                "totalRevenue", String.valueOf(revenue));

        properties.setProperty(
                "vehicleCount", String.valueOf(records.size()));

        for (int i = 0; i < records.size(); i++) {

            Vehicle vehicle = records.get(i);

            String key = "vehicle." + i + ".";

            properties.setProperty(
                    key + "owner",
                    vehicle.getOwnerName());

            properties.setProperty(
                    key + "number",
                    vehicle.getVehicleNumber());

            properties.setProperty(
                    key + "type",
                    vehicle.getVehicleType());

            properties.setProperty(
                    key + "slot",
                    String.valueOf(vehicle.getParkingSlot()));

            properties.setProperty(
                    key + "entryTime",
                    vehicle.getEntryTime().toString());
        }

        Path tempFile = null;

        try {

            Files.createDirectories(dataFile.getParent());

            tempFile = Files.createTempFile(
                    dataFile.getParent(), "parking-", ".tmp");

            try (OutputStream output =
                         Files.newOutputStream(tempFile)) {

                properties.store(output, "ParkSmart Saved Data");
            }

            try {

                Files.move(tempFile, dataFile,
                        StandardCopyOption.REPLACE_EXISTING,
                        StandardCopyOption.ATOMIC_MOVE);

            } catch (AtomicMoveNotSupportedException e) {

                Files.move(tempFile, dataFile,
                        StandardCopyOption.REPLACE_EXISTING);
            }

        } catch (IOException | SecurityException e) {

            throw new IllegalArgumentException(
                    "Unable to save parking data.", e);

        } finally {

            if (tempFile != null) {

                try {

                    Files.deleteIfExists(tempFile);

                } catch (IOException | SecurityException e) {

                    System.out.println(
                            "Unable to remove temporary file.");
                }
            }
        }
    }

    // Load saved parking data
    private void loadData() {

        try {

            if (Files.notExists(dataFile)) {

                return;
            }

            Properties properties = new Properties();

            try (InputStream input =
                         Files.newInputStream(dataFile)) {

                properties.load(input);
            }

            totalRevenue = Integer.parseInt(
                    readProperty(properties, "totalRevenue"));

            int count = Integer.parseInt(
                    readProperty(properties, "vehicleCount"));

            if (count < 0 || count > capacity
                    || totalRevenue < 0) {

                throw new IllegalArgumentException(
                        "Invalid saved parking data.");
            }

            for (int i = 0; i < count; i++) {

                String key = "vehicle." + i + ".";

                String owner = readProperty(
                        properties, key + "owner");

                String number = readProperty(
                        properties, key + "number");

                String type = readProperty(
                        properties, key + "type");

                int slot = Integer.parseInt(
                        readProperty(properties, key + "slot"));

                LocalDateTime entryTime = LocalDateTime.parse(
                        readProperty(properties, key + "entryTime"));

                if (slot < 1 || slot > capacity
                        || isSlotOccupied(slot)
                        || findVehicle(number) != null) {

                    throw new IllegalArgumentException(
                            "Invalid saved vehicle or parking slot.");
                }

                Vehicle vehicle = createVehicle(
                        owner, number, type, slot);

                vehicle.restoreEntryTime(entryTime);

                vehicles.add(vehicle);
            }

            System.out.println(
                    "ParkSmart data loaded successfully.");

        } catch (IOException | RuntimeException e) {

            throw new IllegalStateException(
                    "Unable to load saved parking data. "
                    + "The original file has not been changed.", e);
        }
    }

    // Read required property
    private String readProperty(Properties properties,
                                String key) {

        String value = properties.getProperty(key);

        if (value == null || value.trim().isEmpty()) {

            throw new IllegalArgumentException(
                    "Missing saved information: " + key);
        }

        return value;
    }

    // Get all vehicles
    public ArrayList<Vehicle> getVehicles() {

        return new ArrayList<>(vehicles);
    }

    public int getTotalVehicles() {

        return vehicles.size();
    }

    public int getCapacity() {

        return capacity;
    }

    public int getAvailableSlots() {

        return capacity - vehicles.size();
    }

    public int getTotalRevenue() {

        return totalRevenue;
    }
}