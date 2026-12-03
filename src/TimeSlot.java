// Represents the pickup and drop-off times of a ride.
public class TimeSlot implements ITimeSlot {

    private final IDateTime start;
    private final IDateTime end;

    // Constructor, O(1)
    public TimeSlot(IDateTime start, IDateTime end) {
        if (start == null || end == null || start.compareTo(end) >= 0)
            throw new IllegalArgumentException("Start time must be before end time.");

        this.start = start;
        this.end = end;
    }

    // Returns the pickup time, O(1)
    @Override
    public IDateTime getStart() {
        return start;
    }

    // Returns the drop-off time, O(1)
    @Override
    public IDateTime getEnd() {
        return end;
    }

    // Compares two time slots and returns 0 if they overlap, O(1)
    @Override
    public int compareTo(ITimeSlot other) {
        if (end.compareTo(other.getStart()) <= 0)
            return -1;
        if (start.compareTo(other.getEnd()) >= 0)
            return 1;
        return 0;
    }
}
