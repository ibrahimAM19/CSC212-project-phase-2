public class TimeSlot implements ITimeSlot {

    private final IDateTime start;
    private final IDateTime end;

    public TimeSlot(IDateTime start, IDateTime end) {
        if (start == null || end == null ||
                start.compareTo(end) >= 0) {
            throw new IllegalArgumentException("Invalid time slot");
        }

        this.start = start;
        this.end = end;
    }

    public IDateTime getStart() {
        return start;
    }

    public IDateTime getEnd() {
        return end;
    }

    public int compareTo(ITimeSlot other) {

        // This slot is before the other slot
        if (end.compareTo(other.getStart()) <= 0)
            return -1;

        // This slot is after the other slot
        if (start.compareTo(other.getEnd()) >= 0)
            return 1;

        // The two slots overlap
        return 0;
    }
}
