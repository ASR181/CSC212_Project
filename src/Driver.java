// A driver has everything a person has, plus a vehicle plate and a vehicle type
public class Driver extends Person implements IDriver {

    private String vehiclePlate;
    private VehicleType vehicleType;

    // same order as the CSV file: id, name, phone, plate, vehicleType
    public Driver(int id, String name, String phoneNumber, String vehiclePlate, VehicleType vehicleType) {
        super(id, name, phoneNumber);

        if (!isValidPlate(vehiclePlate))
            throw new IllegalArgumentException("Invalid vehicle plate: " + vehiclePlate);

        this.vehiclePlate = vehiclePlate;
        this.vehicleType = vehicleType;
    }

    // plate must be 3 capital letters then 4 digits, like "ABC1234"
    private boolean isValidPlate(String plate) {
        if (plate == null || plate.length() != 7)
            return false;
        for (int i = 0; i < 3; i++) {
            char c = plate.charAt(i);
            if (c < 'A' || c > 'Z')
                return false;
        }
        for (int i = 3; i < 7; i++) {
            char c = plate.charAt(i);
            if (c < '0' || c > '9')
                return false;
        }
        return true;
    }

    @Override
    public String getVehiclePlate() {
        return vehiclePlate;
    }

    @Override
    public VehicleType getVehicleType() {
        return vehicleType;
    }

    // drivers are compared by ID
    @Override
    public int compareTo(IDriver other) {
        return getId() - other.getId();
    }

    @Override
    public String toString() {
        return "Driver [" + super.toString() + ", Plate: " + vehiclePlate + ", Vehicle type: " + vehicleType + "]";
    }
}
