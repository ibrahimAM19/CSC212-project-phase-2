
public class RideSharingSystem implements IRideSharingSystem {

    // Rider index
    private IBST<Integer, IRider> ridersById;
    private IBST<String, IBST<Integer, IRider>> ridersByName;
    private IBST<String, IBST<Integer, IRider>> ridersByHomeCity;

    // Driver index
    private IBST<Integer, IDriver> driversById;
    private IBST<String, IDriver> driversByPlate;
    private IBST<VehicleType, IBST<Integer, IDriver>> driversByVehicleType;

    // Ride index
    private IBST<Integer, IRide> ridesById;
    private IBST<String, IBST<Integer, IRide>> ridesByPickupLocation;
    private IBST<IDateTime, IBST<Integer, IRide>> ridesByPickupTime;

    private int nextRideId;

    public RideSharingSystem() {

        ridersById = new BST<>();
        ridersByName = new BST<>();
        ridersByHomeCity = new BST<>();

        driversById = new BST<>();
        driversByPlate = new BST<>();
        driversByVehicleType = new BST<>();

        ridesById = new BST<>();
        ridesByPickupLocation = new BST<>();
        ridesByPickupTime = new BST<>();

        nextRideId = 1;
    }

    // ---------------- CSV LOADING ----------------

    @Override
    public int loadRidersFromCSV(String ridersFilePath) {
        // TODO Ibrahim
        return -1;
    }

    @Override
    public int loadDriversFromCSV(String driversFilePath) {
        // TODO Ibrahim
        return -1;
    }

    @Override
    public int loadRidesFromCSV(String ridesFilePath) {
        // TODO Bader
        return -1;
    }

    // ---------------- RIDERS ----------------

    @Override
    public boolean addRider(IRider rider) {
        // Ibrahim

        if (ridersById.findKey(rider.getId()))
            return false;

        // add in tree 1 ID
        ridersById.insert(rider.getId(), rider);

        // add in tree 2 Name

        if (!ridersByName.findKey(rider.getName()))
            ridersByName.insert(rider.getName(), new BST<Integer, IRider>());

        ridersByName.retrieve().insert(rider.getId(), rider);

        // add in tree 3 home City
        if (!ridersByHomeCity.findKey(rider.getHomeCity()))
            ridersByHomeCity.insert(rider.getHomeCity(), new BST<Integer, IRider>());

        ridersByHomeCity.retrieve().insert(rider.getId(), rider);

        return true;

    }

    @Override
    public IRider searchRiderById(int riderId) {
        // Ibrahim
        if (ridersById.findKey(riderId))
            return ridersById.retrieve();
        return null;
    }

    @Override
    public LinkedList<IRider> searchRidersByName(String fullName) {
        // Ibrahim
        LinkedList<IRider> l = new LinkedList<>();
        if (ridersByName.findKey(fullName)) {
            IBST<Integer, IRider> innerBst = ridersByName.retrieve();
            l = innerBst.inOrder();
        }
        return l;
    }

    @Override
    public LinkedList<IRider> searchRidersByHomeCity(String homeCity) {
        // Ibrahim
        LinkedList<IRider> l = new LinkedList<>();

        if (ridersByHomeCity.findKey(homeCity)) {
            IBST<Integer, IRider> innerBst = ridersByHomeCity.retrieve();
            l = innerBst.inOrder();
        }

        return l;
    }

    @Override
    public LinkedList<IRider> getAllRiders() {
        // Ibrahim
        return ridersById.inOrder();
    }

    @Override
    public boolean removeRider(int riderId) {
        // TODO Ibrahim
        // loop through each ride 
        // if private them canel it
        // if shared remve paticipant then if no rider left remove the ride ot self
        IRider rider = searchRiderById(riderId);
        if (rider == null) {
            return false;
        }
        LinkedList<IRide> rides = rider.getSchedule().inOrder();
        if (!rides.empty()) {
            rides.findFirst();
            while(!rides.last()){
                IRide r = rides.retrieve();
                if (r instanceof IPrivateRide){
                    IPrivateRide pr = (IPrivateRide) r;
                    cancelRide(pr.getRideId());
                }
                else{
                    ISharedRide sr = (ISharedRide) r;
                    sr.removeParticipantById(riderId);
                    rider.getSchedule().removeKey(sr.getTimeSlot());
                    if (sr.isEmpty())
                        cancelRide(sr.getRideId());
                }
                rides.findNext();
            }
        // repeat for last ride
                IRide r = rides.retrieve();
                if (r instanceof IPrivateRide){
                    IPrivateRide pr = (IPrivateRide) r;
                    cancelRide(pr.getRideId());
                }
                else{
                    ISharedRide sr = (ISharedRide) r;
                    sr.removeParticipantById(riderId);
                    rider.getSchedule().removeKey(sr.getTimeSlot());
                    if (sr.isEmpty())
                        cancelRide(sr.getRideId());
                }
            }
        
        // delete the rider from the riders index
        ridersById.removeKey(riderId);
        removeFromNestedTree(ridersByHomeCity, rider.getHomeCity(), riderId);
        removeFromNestedTree(ridersByName, rider.getName(), riderId);
        return true;
    }

    // ---------------- DRIVERS ----------------

    @Override
    public boolean addDriver(IDriver driver) {
        // Ibrahim

        // Check duplicate ID or vehicle plate
        if (driversById.findKey(driver.getId()) || driversByPlate.findKey(driver.getVehiclePlate()))
            return false;

        // Add in tree 1: ID
        driversById.insert(driver.getId(), driver);

        // Add in tree 2: Vehicle Plate
        driversByPlate.insert(driver.getVehiclePlate(), driver);

        // Add in tree 3: Vehicle Type
        if (!driversByVehicleType.findKey(driver.getVehicleType()))

            driversByVehicleType.insert(driver.getVehicleType(), new BST<Integer, IDriver>());

        driversByVehicleType.retrieve().insert(driver.getId(), driver);

        return true;
    }

    @Override
    public IDriver searchDriverById(int driverId) {
        // Ibrahim
        if (driversById.findKey(driverId))
            return driversById.retrieve();

        return null;
    }

    @Override
    public LinkedList<IDriver> searchDriversByVehicleType(VehicleType vehicleType) {
        // Ibrahim
        LinkedList<IDriver> l = new LinkedList<>();

        if (driversByVehicleType.findKey(vehicleType)) {
            IBST<Integer, IDriver> innerBst = driversByVehicleType.retrieve();
            l = innerBst.inOrder();
        }

        return l;
    }

    @Override
    public LinkedList<IDriver> getAllDrivers() {
        // Ibrahim
        return driversById.inOrder();
    }
  

    @Override
    public boolean removeDriver(int driverId) {
        // Ibrahim

        // 1. Find the driver
        IDriver d = searchDriverById(driverId);

        if (d == null)
            return false;

        // 2. Get all rides
        LinkedList<IRide> rides = d.getSchedule().inOrder();

        // 3. Cancel all of the driver's rides
        if (!rides.empty()) {
            rides.findFirst();

            while (!rides.last()) {
                IRide ride = rides.retrieve();
                cancelRide(ride.getRideId());

                rides.findNext();
            }
            // repate for last ride
                 IRide ride = rides.retrieve();
                cancelRide(ride.getRideId());
                
        }

        // 4. Remove driver from all three indexes
        driversById.removeKey(driverId);
        driversByPlate.removeKey(d.getVehiclePlate());
        removeFromNestedTree(driversByVehicleType,d.getVehicleType(),driverId);
        return true;
    }



    private <K extends Comparable<K>, T> boolean removeFromNestedTree(IBST<K, IBST<Integer, T>> outerTree,K outerKey,int innerKey) {
        // this method remove form a nested tree, if the inner tree is empty after the remove it will remove the outer key as well

        if (!outerTree.findKey(outerKey))
            return false;

        IBST<Integer, T> innerTree = outerTree.retrieve();

        if (!innerTree.removeKey(innerKey))
            return false;

        if (innerTree.empty())
            outerTree.removeKey(outerKey);

        return true;
    }


    // ---------------- RIDES ----------------

    @Override
    public int schedulePrivateRide(String pickupLocation, String dropoffLocation, ITimeSlot timeSlot, int riderId,
            int driverId) {
        // TODO Bader
        return -1;
    }

    @Override
    public int scheduleSharedRide(String pickupLocation, String dropoffLocation, ITimeSlot timeSlot, int[] riderIds,
            int driverId) {
        // TODO Bader
        return -1;
    }

    @Override
    public boolean cancelRide(int rideId) {
        // TODO Bader
        return false;
    }

    @Override
    public LinkedList<IRide> searchRidesByPickupLocation(String pickupLocation) {
        // TODO Bader
        return new LinkedList<>();
    }

    @Override
    public LinkedList<IRide> searchRidesByRiderName(String riderName) {
        // TODO Bader
        return new LinkedList<>();
    }

    @Override
    public LinkedList<IRider> getSharedRideParticipants(int rideId) {
        // TODO Bader
        return new LinkedList<>();
    }

    @Override
    public LinkedList<IRide> getAllRidesAlphabetically() {
        // TODO Bader
        return new LinkedList<>();
    }

    @Override
    public LinkedList<IRide> searchRidesByPickupTimeRange(
            IDateTime from,
            IDateTime to) {
        // TODO Bader
        return new LinkedList<>();
    }

    @Override
    public LinkedList<IDriver> findAvailableDrivers(
            ITimeSlot timeSlot,
            VehicleType vehicleType) {
        // TODO Bader
        return new LinkedList<>();
    }

    // ---------------- TREE STATISTICS ----------------

    @Override
    public int nbKeyCompRiderById(int riderId) {
        // TODO Bader
        return -1;
    }

    @Override
    public int indexSize(IndexName index) {
        // TODO Bader
        return -1;
    }

    @Override
    public int indexHeight(IndexName index) {
        // TODO Bader
        return -1;
    }
}
