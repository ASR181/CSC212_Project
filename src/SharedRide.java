// Represents a shared ride with participants stored by rider ID.
public class SharedRide extends Ride implements ISharedRide {

    private final IBST<Integer, IRider> participants;

    // Constructor, O(1)
    public SharedRide(int rideId, String pickupLocation, String dropoffLocation,
                      ITimeSlot timeSlot, IDriver driver) {
        super(rideId, pickupLocation, dropoffLocation, timeSlot, driver);
        participants = new BST<Integer, IRider>();
    }

    // Returns the list of riders sorted by ID, O(n)
    @Override
    public LinkedList<IRider> getParticipants() {
        return participants.inOrder();
    }

    // Adds a rider to the BST, O(h)
    @Override
    public boolean addParticipant(IRider rider) {
        if (rider == null)
            return false;

        return participants.insert(rider.getId(), rider);
    }

    // Removes a rider by ID, O(h)
    @Override
    public boolean removeParticipantById(int riderId) {
        return participants.removeKey(riderId);
    }

    // Checks if the BST is empty, O(1)
    @Override
    public boolean isEmpty() {
        return participants.empty();
    }

    // Checks if a rider with the given ID exists, O(h)
    @Override
    public boolean hasRider(int riderId) {
        return participants.findKey(riderId);
    }

    // Returns the ride information, O(1)
    @Override
    public String toString() {
        return "SHARED " + super.toString() + "\n" +
                "Number of riders: " + participants.size();
    }
}
