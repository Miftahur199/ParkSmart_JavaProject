package parksmart;

public class Motorcycle extends Vehicle {

    public Motorcycle(String ownerName, String vehicleNumber, int parkingSlot) {
        super(ownerName, vehicleNumber, parkingSlot);
    }

    @Override
    public String getVehicleType() {
        return "Motorcycle";
    }

    @Override
    public int calculateFee(int hours) {
        return hours * 10;
    }
}
