package parksmart;

import java.time.LocalDateTime;

public abstract class Vehicle {

    private String ownerName;
    private String vehicleNumber;
    private int parkingSlot;
    private LocalDateTime entryTime;

    public Vehicle(String ownerName, String vehicleNumber, int parkingSlot) {

        this.ownerName = ownerName;
        this.vehicleNumber = vehicleNumber;
        this.parkingSlot = parkingSlot;
        this.entryTime = LocalDateTime.now();
    }

    public String getOwnerName() {
        return ownerName;
    }

    public void setOwnerName(String ownerName) {
        this.ownerName = ownerName;
    }

    public String getVehicleNumber() {
        return vehicleNumber;
    }

    public void setVehicleNumber(String vehicleNumber) {
        this.vehicleNumber = vehicleNumber;
    }

    public int getParkingSlot() {
        return parkingSlot;
    }

    public LocalDateTime getEntryTime() {
        return entryTime;
    }

    // Restore the original entry time from saved data
    void restoreEntryTime(LocalDateTime entryTime) {
        this.entryTime = entryTime;
    }

    public abstract String getVehicleType();

    public abstract int calculateFee(int hours);
}