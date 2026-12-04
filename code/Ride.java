public abstract class Ride implements IRide {
 
    private final int rideId;
    private final String pickupLocation;
    private final String dropoffLocation;
    private final ITimeSlot timeSlot;
    private final IDriver driver;
 
    public Ride(int rideId, String pickupLocation, String dropoffLocation,ITimeSlot timeSlot, IDriver driver) {
 
        if (pickupLocation == null || dropoffLocation == null
                || timeSlot == null || driver == null) {
            throw new IllegalArgumentException("Ride fields must not be null");
        }
 
        this.rideId = rideId;
        this.pickupLocation = pickupLocation;
        this.dropoffLocation = dropoffLocation;
        this.timeSlot = timeSlot;
        this.driver = driver;
    }
 
    @Override
    public int getRideId() {
        return rideId;
    }
 
    @Override
    public String getPickupLocation() {
        return pickupLocation;
    }
 
    @Override
    public String getDropoffLocation() {
        return dropoffLocation;
    }
 
    @Override
    public ITimeSlot getTimeSlot() {
        return timeSlot;
    }
 
    @Override
    public IDriver getDriver() {
        return driver;
    }
 
   
    @Override
    public abstract boolean hasRider(int riderId);
 
    
    @Override
    public int compareTo(IRide other) {
        if (rideId < other.getRideId())
            return -1;
        if (rideId > other.getRideId())
            return 1;
        return 0;
    }
 
   
    @Override
    public String toString() {
        return "Ride ID: " + rideId
                + ", From: " + pickupLocation
                + ", To: " + dropoffLocation
                + ", Pickup: " + timeSlot.getStart().format()
                + ", Drop-off: " + timeSlot.getEnd().format()
                + ", Driver ID: " + driver.getId();
    }
}
 
