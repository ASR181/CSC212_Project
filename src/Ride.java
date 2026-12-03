public abstract class Ride implements IRide {

    private final int rideId;
    private final String pickupLocation;
    private final String dropoffLocation;
    private final ITimeSlot timeSlot;
    private final IDriver driver;

    // Constructor, O(1)
    protected Ride(int rideId, String pickupLocation, String dropoffLocation,
                   ITimeSlot timeSlot, IDriver driver) {
        this.rideId = rideId;
        this.pickupLocation = pickupLocation;
        this.dropoffLocation = dropoffLocation;
        this.timeSlot = timeSlot;
        this.driver = driver;
    }

    // Returns the ride ID, O(1)
    @Override
    public int getRideId() {
        return rideId;
    }

    // Returns the pickup location, O(1)
    @Override
    public String getPickupLocation() {
        return pickupLocation;
    }

    // Returns the drop-off location, O(1)
    @Override
    public String getDropoffLocation() {
        return dropoffLocation;
    }

    // Returns the pickup and drop-off time slot, O(1)
    @Override
    public ITimeSlot getTimeSlot() {
        return timeSlot;
    }

    // Returns the assigned driver, O(1)
    @Override
    public IDriver getDriver() {
        return driver;
    }

    // Compares rides by their ID, O(1)
    @Override
    public int compareTo(IRide other) {
        return Integer.compare(rideId, other.getRideId());
    }

    // Subclasses implement the rider check
    @Override
    public abstract boolean hasRider(int riderId);

    // Returns a description of the ride, O(1)
    @Override
    public String toString() {
        return "Ride ID: " + rideId + "\n" +
                "Pickup Location: " + pickupLocation + ", Drop off Location: " + dropoffLocation + "\n" +
                "Pickup Time: " + timeSlot.getStart().format() +
                ", Drop off Time: " + timeSlot.getEnd().format() + "\n" +
                "Driver: " + driver;
    }
}
