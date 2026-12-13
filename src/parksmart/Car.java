package parksmart;

public class Car extends Vehicle {

    public Car(String ownerName, String vehicleNumber, int parkingSlot) {
        super(ownerName, vehicleNumber, parkingSlot);
    }

    @Override
    public String getVehicleType() {
        return "Car";
    }

    @Override
    public int calculateFee(int hours) {
        return hours * 30;
    }
}
