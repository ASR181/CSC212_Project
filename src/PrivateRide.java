// Represents a private ride with one rider.
public class PrivateRide extends Ride implements IPrivateRide {

    private final IRider rider;

    // Constructor, O(1)
    public PrivateRide(int rideId, String pickupLocation, String dropoffLocation,
                       ITimeSlot timeSlot, IRider rider, IDriver driver) {
        super(rideId, pickupLocation, dropoffLocation, timeSlot, driver);
        this.rider = rider;
    }

    // Returns the rider of this ride, O(1)
    @Override
    public IRider getRider() {
        return rider;
    }

    // Checks if the rider has the given ID, O(1)
    @Override
    public boolean hasRider(int riderId) {
        return rider != null && rider.getId() == riderId;
    }

    // Returns the ride information, O(1)
    @Override
    public String toString() {
        return "PRIVATE " + super.toString() + "\n" +
                "Rider: " + rider;
    }
}
