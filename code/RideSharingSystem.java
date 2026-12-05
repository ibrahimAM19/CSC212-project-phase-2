import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;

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

    int rowCount = 0;

    try {
        BufferedReader file = new BufferedReader(new FileReader(ridersFilePath));
        while (file.readLine() != null) {
            rowCount++;
        }
        file.close();
    } catch (IOException e) {
        return -1;
    }
    IRider[] riders = new IRider[rowCount];
    int count = 0;
        try {
            BufferedReader file = new BufferedReader(new FileReader(ridersFilePath));
            
            String line;
            while (( line = file.readLine()) != null) {
                
                String[] fields = line.split(",", -1);
                if (fields.length != 5) {
                    continue;
                }

                try {
                    int id = Integer.parseInt(fields[0].trim());
                    String name = fields[1].trim();
                    String email = fields[2].trim();
                    String phone = fields[3].trim();
                    String city = fields[4].trim();

                    IRider rider = new Rider(id, name, email, phone, city);
                    riders[count++] = rider;
                } catch (IllegalArgumentException e) {
                    // Skip invalid rider records.
                }
            }
            file.close();
            addbalanced(0, count - 1, riders);
        } catch (IOException e) {
            return -1;
        }

        return count;
    }



    @Override
    public int loadDriversFromCSV(String driversFilePath) {
    int rowCount = 0;

    try {
        BufferedReader file = new BufferedReader(new FileReader(driversFilePath));
        while (file.readLine() != null) {
            rowCount++;
        }
        file.close();
    } catch (IOException e) {
        return -1;
    }
    IDriver[] drivers = new IDriver[rowCount];
        int count = 0;
        BufferedReader file;
        try {
            file = new BufferedReader(new FileReader(driversFilePath));
            String line;

            while ((line = file.readLine()) != null) {
               
                String[] fields = line.split(",", -1);
                if (fields.length != 5) {
                    continue;
                }

                try {
                    int id = Integer.parseInt(fields[0].trim());
                    String name = fields[1].trim();
                    String phone = fields[2].trim();
                    String plate = fields[3].trim();
                    VehicleType type = VehicleType.valueOf(fields[4].trim());

                    IDriver driver = new Driver(id, name, phone, plate, type);
                    drivers[count++] = driver;
                } catch (IllegalArgumentException e) {
                    // Skip rows with invalid IDs, phone numbers, plates, or vehicle types.
                }
            }
            file.close();
        } catch (IOException e) {
            return -1;
        }
        addbalanced(0, count - 1, drivers);
        return count;
}
        private <T> int addbalanced(int low, int high, T[] array) {
        // Ibrahim
        // array is sorted so we can apply binary search to add elements in a balanced way.
        // becuase binary produces a balanced tree if the array is sorted
        if (low > high) {
            return 0;
        }
        int mid = (low + high) / 2;
        if (array[mid] instanceof IRider) {
           if (addRider((IRider) array[mid])) {
                return 1;
            }
        } else if (array[mid] instanceof IDriver) {
            if (addDriver((IDriver) array[mid])) {
                return 1;
            }
        }
        return addbalanced(low, mid - 1, array) + addbalanced(mid + 1, high, array);
    }
    @Override
    public int loadRidesFromCSV(String ridesFilePath) {
        // ibrahim
        int count = 0;
        BufferedReader file = null;
        try {

            file = new BufferedReader(new FileReader(ridesFilePath));
            String line;

            while ((line = file.readLine()) != null) {
                String[] args = line.split(",");

                try {
                    String type = args[0].trim();
                    String pickup = args[1].trim();
                    String dropoff = args[4].trim();

                    IDateTime start = parseDateTime(args[2].trim());
                    IDateTime end = parseDateTime(args[3].trim());
                    ITimeSlot timeSlot = new TimeSlot(start,end);

                    int driverId = Integer.parseInt(args[5].trim());

                    if (type.equals("PRIVATE")) {
                        int riderId = Integer.parseInt(args[6].trim());

                        if (schedulePrivateRide(pickup,dropoff,timeSlot,riderId,driverId) != -1)
                            count++;
                    }
                    else if (type.equals("SHARED")) {
                        String[] ids = args[6].split(";");
                        int[] riderIds = new int[ids.length];

                        for (int i = 0; i < ids.length; i++)
                            riderIds[i] = Integer.parseInt(ids[i].trim());

                        if (scheduleSharedRide(pickup,dropoff,timeSlot,riderIds,driverId) != -1)
                            count++;
                    }

                } catch (Exception e) {
                    // Skip invalid ride
                }
            }

            file.close();

        } catch (IOException e) {
            return -1;
        }

        return count;
    }
    private IDateTime parseDateTime(String dateTime) {

    String[] parts = dateTime.split(" ");

    String[] date = parts[0].split("/");
    String[] time = parts[1].split(":");

    int month = Integer.parseInt(date[0]);
    int day = Integer.parseInt(date[1]);
    int year = Integer.parseInt(date[2]);

    int hour = Integer.parseInt(time[0]);
    int minute = Integer.parseInt(time[1]);

    return new DateTime(year,month,day,hour,minute);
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
        // Ibrahim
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

        if (pickupLocation == null || dropoffLocation == null || timeSlot == null)
            return -1;

        IRider rider = searchRiderById(riderId);
        IDriver driver = searchDriverById(driverId);
        if (rider == null || driver == null)
            return -1;

        if (rider.getSchedule().findKey(timeSlot) || driver.getSchedule().findKey(timeSlot))
            return -1;

        int id = nextRideId;
        nextRideId++;
        IRide ride = new PrivateRide(id, pickupLocation, dropoffLocation, timeSlot, rider, driver);

        ridesById.insert(id, ride);

        if (!ridesByPickupLocation.findKey(pickupLocation))
            ridesByPickupLocation.insert(pickupLocation, new BST<Integer, IRide>());
        ridesByPickupLocation.retrieve().insert(id, ride);

        if (!ridesByPickupTime.findKey(timeSlot.getStart()))
            ridesByPickupTime.insert(timeSlot.getStart(), new BST<Integer, IRide>());
        ridesByPickupTime.retrieve().insert(id, ride);

        driver.getSchedule().insert(timeSlot, ride);
        rider.getSchedule().insert(timeSlot, ride);

        return id;
    }

    @Override
    public int scheduleSharedRide(String pickupLocation, String dropoffLocation, ITimeSlot timeSlot, int[] riderIds,
            int driverId) {

        if (pickupLocation == null || dropoffLocation == null || timeSlot == null
                || riderIds == null || riderIds.length < 2)
            return -1;

        IDriver driver = searchDriverById(driverId);
        if (driver == null || driver.getSchedule().findKey(timeSlot))
            return -1;

        IRider[] riders = new IRider[riderIds.length];
        for (int i = 0; i < riderIds.length; i++) {
            for (int j = 0; j < i; j++)
                if (riderIds[i] == riderIds[j])
                    return -1;

            riders[i] = searchRiderById(riderIds[i]);
            if (riders[i] == null || riders[i].getSchedule().findKey(timeSlot))
                return -1;
        }

        int id = nextRideId;
        nextRideId++;
        SharedRide ride = new SharedRide(id, pickupLocation, dropoffLocation, timeSlot, driver);

        for (int i = 0; i < riders.length; i++) {
            ride.addParticipant(riders[i]);
            riders[i].getSchedule().insert(timeSlot, ride);
        }

        ridesById.insert(id, ride);

        if (!ridesByPickupLocation.findKey(pickupLocation))
            ridesByPickupLocation.insert(pickupLocation, new BST<Integer, IRide>());
        ridesByPickupLocation.retrieve().insert(id, ride);

        if (!ridesByPickupTime.findKey(timeSlot.getStart()))
            ridesByPickupTime.insert(timeSlot.getStart(), new BST<Integer, IRide>());
        ridesByPickupTime.retrieve().insert(id, ride);

        driver.getSchedule().insert(timeSlot, ride);

        return id;
    }

    @Override
    public boolean cancelRide(int rideId) {
        if (!ridesById.findKey(rideId))
            return false;

        IRide ride = ridesById.retrieve();

        ridesById.removeKey(rideId);
        removeFromNestedTree(ridesByPickupLocation, ride.getPickupLocation(), rideId);
        removeFromNestedTree(ridesByPickupTime, ride.getTimeSlot().getStart(), rideId);
        ride.getDriver().getSchedule().removeKey(ride.getTimeSlot());

        if (ride instanceof IPrivateRide) {
            IPrivateRide pr = (IPrivateRide) ride;
            pr.getRider().getSchedule().removeKey(ride.getTimeSlot());
        } else {
            ISharedRide sr = (ISharedRide) ride;
            LinkedList<IRider> participants = sr.getParticipants();

            if (!participants.empty()) {
                participants.findFirst();
                while (true) {
                    participants.retrieve().getSchedule().removeKey(ride.getTimeSlot());
                    if (participants.last())
                        break;
                    participants.findNext();
                }
            }
        }

        return true;
    }

    @Override
    public LinkedList<IRide> searchRidesByPickupLocation(String pickupLocation) {
        if (pickupLocation != null && ridesByPickupLocation.findKey(pickupLocation))
            return ridesByPickupLocation.retrieve().inOrder();

        return new LinkedList<>();
    }

    @Override
    public LinkedList<IRide> searchRidesByRiderName(String riderName) {
        IBST<Integer, IRide> found = new BST<>();

        if (riderName != null && ridersByName.findKey(riderName)) {
            LinkedList<IRider> riders = ridersByName.retrieve().inOrder();

            riders.findFirst();
            while (true) {
                LinkedList<IRide> rides = riders.retrieve().getSchedule().inOrder();

                if (!rides.empty()) {
                    rides.findFirst();
                    while (true) {
                        IRide r = rides.retrieve();
                        found.insert(r.getRideId(), r);
                        if (rides.last())
                            break;
                        rides.findNext();
                    }
                }

                if (riders.last())
                    break;
                riders.findNext();
            }
        }

        return found.inOrder();
    }

    @Override
    public LinkedList<IRider> getSharedRideParticipants(int rideId) {
        if (ridesById.findKey(rideId)) {
            IRide ride = ridesById.retrieve();
            if (ride instanceof ISharedRide)
                return ((ISharedRide) ride).getParticipants();
        }

        return new LinkedList<>();
    }

    @Override
    public LinkedList<IRide> getAllRidesAlphabetically() {
        LinkedList<IRide> result = new LinkedList<>();
        LinkedList<IBST<Integer, IRide>> groups = ridesByPickupLocation.inOrder();

        if (groups.empty())
            return result;

        groups.findFirst();
        while (true) {
            LinkedList<IRide> rides = groups.retrieve().inOrder();

            rides.findFirst();
            while (true) {
                result.insert(rides.retrieve());
                if (rides.last())
                    break;
                rides.findNext();
            }

            if (groups.last())
                break;
            groups.findNext();
        }

        return result;
    }

    @Override
    public LinkedList<IRide> searchRidesByPickupTimeRange(
            IDateTime from,
            IDateTime to) {

        LinkedList<IRide> result = new LinkedList<>();

        if (from == null || to == null)
            return result;

        LinkedList<IBST<Integer, IRide>> groups = ridesByPickupTime.rangeSearch(from, to);

        if (groups.empty())
            return result;

        groups.findFirst();
        while (true) {
            LinkedList<IRide> rides = groups.retrieve().inOrder();

            rides.findFirst();
            while (true) {
                result.insert(rides.retrieve());
                if (rides.last())
                    break;
                rides.findNext();
            }

            if (groups.last())
                break;
            groups.findNext();
        }

        return result;
    }

    @Override
    public LinkedList<IDriver> findAvailableDrivers(
            ITimeSlot timeSlot,
            VehicleType vehicleType) {

        LinkedList<IDriver> result = new LinkedList<>();

        if (timeSlot == null || vehicleType == null || !driversByVehicleType.findKey(vehicleType))
            return result;

        LinkedList<IDriver> drivers = driversByVehicleType.retrieve().inOrder();

        drivers.findFirst();
        while (true) {
            IDriver d = drivers.retrieve();
            if (!d.getSchedule().findKey(timeSlot))
                result.insert(d);

            if (drivers.last())
                break;
            drivers.findNext();
        }

        return result;
    }

    // ---------------- TREE STATISTICS ----------------

    @Override
    public int nbKeyCompRiderById(int riderId) {
        return ridersById.nbKeyComp(riderId);
    }

    @Override
    public int indexSize(IndexName index) {
        switch (index) {
            case RIDERS_BY_ID:
                return ridersById.size();
            case RIDERS_BY_NAME:
                return ridersByName.size();
            case RIDERS_BY_HOME_CITY:
                return ridersByHomeCity.size();
            case DRIVERS_BY_ID:
                return driversById.size();
            case DRIVERS_BY_PLATE:
                return driversByPlate.size();
            case DRIVERS_BY_VEHICLE_TYPE:
                return driversByVehicleType.size();
            case RIDES_BY_ID:
                return ridesById.size();
            case RIDES_BY_PICKUP_LOCATION:
                return ridesByPickupLocation.size();
            case RIDES_BY_PICKUP_TIME:
                return ridesByPickupTime.size();
            default:
                return -1;
        }
    }

    @Override
    public int indexHeight(IndexName index) {
        switch (index) {
            case RIDERS_BY_ID:
                return ridersById.height();
            case RIDERS_BY_NAME:
                return ridersByName.height();
            case RIDERS_BY_HOME_CITY:
                return ridersByHomeCity.height();
            case DRIVERS_BY_ID:
                return driversById.height();
            case DRIVERS_BY_PLATE:
                return driversByPlate.height();
            case DRIVERS_BY_VEHICLE_TYPE:
                return driversByVehicleType.height();
            case RIDES_BY_ID:
                return ridesById.height();
            case RIDES_BY_PICKUP_LOCATION:
                return ridesByPickupLocation.height();
            case RIDES_BY_PICKUP_TIME:
                return ridesByPickupTime.height();
            default:
                return -1;
        }
    }
}

