import java.io.File;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.Locale;
import java.util.NoSuchElementException;
import java.util.Scanner;

class main {
    private static final String DATE_TIME_HINT = "MM/DD/YYYY HH:MM";
    private static final DateTimeFormatter DATE_TIME_FORMAT = DateTimeFormatter
            .ofPattern("MM/dd/uuuu HH:mm", Locale.ROOT)
            .withResolverStyle(ResolverStyle.STRICT);

    public static void main(String[] args) {
        IRideSharingSystem system = new RideSharingSystem();
        loadData(system);
        runMenu(system);
    }

    private static void loadData(IRideSharingSystem system) {
        // BONUS (Section 6, question 3): Add balanced ID-index loading here.
        String ridersFile = "riders_100.csv";
        String driversFile = "drivers_30.csv";
        String ridesFile = "rides_40.csv";

        printLoadResult(ridersFile, system.loadRidersFromCSV(("../" +ridersFile)));
        printLoadResult(driversFile, system.loadDriversFromCSV(("../" +driversFile)));
        printLoadResult(ridesFile, system.loadRidesFromCSV(("../" +ridesFile)));
    }

    // private static String csvPath(String filename) {
    // File current = new File(filename);
    // File parent = new File("..", filename);
    // // Support launching from the repository root or its code directory.
    // return !current.isFile() && parent.isFile() ? parent.getPath() :
    // current.getPath();
    // }

    private static void printLoadResult(String filename, int count) {
        if (count == -1) {
            System.out.println("Could not open " + filename + ".");
        } else {
            System.out.println("Loaded " + count + " records from " + filename + ".");
        }
    }

    private static void runMenu(IRideSharingSystem system) {
        Scanner input = new Scanner(System.in);
        while (true) {
            printMenu();
            try {
                switch (readInt(input, "Choose an option: ")) {
                    case 0:
                        System.out.println("Exiting.");
                        return;
                    case 1:
                        printResults(system.getAllRiders());
                        break;
                    case 2:
                        // 1 print rider
                        int riderId = readInt(input, "Rider ID: ");
                        IRider rider = system.searchRiderById(riderId);
                        if (rider == null) {
                            System.out.println("Rider not found.");
                        } else {
                            System.out.println(rider);
                        }
                        // 2 print comparisons
                        int comparisons = system.nbKeyCompRiderById(riderId);
                        System.out.println("Key comparisons: " + comparisons);
                        break;
                    case 3:
                        String city = readLine(input, "Home city: ");
                        printResults(system.searchRidersByHomeCity(city));
                        break;
                    case 4:
                        printResults(system.getAllRidesAlphabetically());
                        break;
                                        case 5:
                        String personKind = readLine(input, "Rider or driver (R/D): ").toUpperCase();
                        int personId = readInt(input, "ID: ");
                        IPerson person;
                        if (personKind.equals("R"))
                            person = system.searchRiderById(personId);
                        else if (personKind.equals("D"))
                            person = system.searchDriverById(personId);
                        else
                            throw new IllegalArgumentException("choose R or D.");

                        if (person == null)
                            System.out.println("Person not found.");
                        else
                            printResults(person.getSchedule().inOrder());
                        break;
                    case 6:
                        for (IndexName indexName : IndexName.values()) {
                            int indexSize = system.indexSize(indexName);
                            int smallestHeight = 0;
                            while ((1 << smallestHeight) - 1 < indexSize)
                                smallestHeight++;

                            System.out.println(indexName + ": size = " + indexSize
                                    + ", height = " + system.indexHeight(indexName)
                                    + ", smallest possible height = " + smallestHeight);
                        }
                        break;
                    case 7:
                        int newRiderId = readInt(input, "Rider ID: ");
                        String newName = readLine(input, "Full name: ");
                        String newEmail = readLine(input, "Email: ");
                        String newPhone = readLine(input, "Phone number: ");
                        String newCity = readLine(input, "Home city: ");

                        IRider newRider = new Rider(newRiderId, newName, newEmail, newPhone, newCity);
                        if (system.addRider(newRider))
                            System.out.println("Rider added.");
                        else
                            System.out.println("Could not add the rider.");
                        break;
                    case 8:
                        IDateTime rangeFrom = readDateTime(input, "From");
                        IDateTime rangeTo = readDateTime(input, "To");
                        printResults(system.searchRidesByPickupTimeRange(rangeFrom, rangeTo));
                        break;
                    case 9:
                        VehicleType availableType;
                        try {
                            availableType = VehicleType.valueOf(readLine(input,
                                    "Vehicle type (SEDAN, LUXURY_SEDAN, SUV, VAN): ").toUpperCase());
                        } catch (IllegalArgumentException e) {
                            throw new IllegalArgumentException("vehicle type must be SEDAN, LUXURY_SEDAN, SUV or VAN.");
                        }
                        ITimeSlot availableSlot = new TimeSlot(readDateTime(input, "Pickup"),
                                readDateTime(input, "Drop-off"));
                        printResults(system.findAvailableDrivers(availableSlot, availableType));
                        break;
                    case 10:
                        String rideType = readLine(input, "Private or shared (P/S): ").toUpperCase();
                        if (!rideType.equals("P") && !rideType.equals("S"))
                            throw new IllegalArgumentException("choose P or S.");

                        String pickupLocation = readLine(input, "Pickup location: ");
                        String dropoffLocation = readLine(input, "Drop-off location: ");
                        ITimeSlot rideSlot = new TimeSlot(readDateTime(input, "Pickup"),
                                readDateTime(input, "Drop-off"));
                        int rideDriverId = readInt(input, "Driver ID: ");

                        int newRideId;
                        if (rideType.equals("P")) {
                            int rideRiderId = readInt(input, "Rider ID: ");
                            newRideId = system.schedulePrivateRide(pickupLocation, dropoffLocation, rideSlot,
                                    rideRiderId, rideDriverId);
                        } else {
                            int riderCount = readInt(input, "Number of riders: ");
                            if (riderCount < 2)
                                throw new IllegalArgumentException("a shared ride needs at least two riders.");

                            int[] rideRiderIds = new int[riderCount];
                            for (int i = 0; i < riderCount; i++)
                                rideRiderIds[i] = readInt(input, "Rider ID " + (i + 1) + ": ");

                            newRideId = system.scheduleSharedRide(pickupLocation, dropoffLocation, rideSlot,
                                    rideRiderIds, rideDriverId);
                        }

                        if (newRideId == -1)
                            System.out.println("Could not add the ride.");
                        else
                            System.out.println("Ride added. Ride ID: " + newRideId);
                        break;

                    case 11:
                        int rideId = readInt(input, "Ride ID: ");
                        if (system.cancelRide(rideId)) 
                            System.out.println("Ride cancelled.");
                        else 
                            System.out.println("Could not cancel the ride.");
                        
                        break;
                    case 12:
                        int RriderId = readInt(input, "Rider ID: ");
                        if(system.removeRider(RriderId))
                            System.out.println("Rider removed.");
                        else
                            System.out.println("Could not remove the rider.");

                        break;
                    default:
                        System.out.println("Choose a menu option from 0 to 12.");
                }
            } catch (IllegalArgumentException e) {
                System.out.println("Invalid input: " + e.getMessage());
            }
        }
    }



    // printer method
    private static void printMenu() {
        System.out.println();
        System.out.println("1. List all riders");
        System.out.println("2. Search for a rider by ID and show key comparisons");
        System.out.println("3. Search for riders by home city");
        System.out.println("4. List all rides by pickup location");
        System.out.println("5. Show a rider or driver schedule");
        System.out.println("6. Show index statistics");
        System.out.println("7. Add a rider");
        System.out.println("8. List rides in a pickup time range");
        System.out.println("9. Find available drivers");
        System.out.println("10. Add a ride");
        System.out.println("11. Cancel a ride");
        System.out.println("12. Remove a rider");
        System.out.println("0. Exit");
    }

    private static <T> void printResults(LinkedList<T> results) {
        if (results.empty()) {
            System.out.println("No results found.");
            return;
        }

        results.findFirst();
        while (!results.last()) {
            System.out.println(results.retrieve());
            results.findNext();
        }
        System.out.println(results.retrieve());
    }

    // input reading methods

    

    private static IDateTime readDateTime(Scanner input, String label) {
        String text = readLine(input, label + " date/time (" + DATE_TIME_HINT + "): ");
        try {
            LocalDateTime t = LocalDateTime.parse(text, DATE_TIME_FORMAT);
            return new DateTime(t.getYear(), t.getMonthValue(), t.getDayOfMonth(), t.getHour(), t.getMinute());
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("date and time must look like " + DATE_TIME_HINT + ".");
        }
    }


    private static int readInt(Scanner input, String prompt) {
        return parseInt(readLine(input, prompt));
    }

    private static int parseInt(String value) {
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("must be a whole number.");
        }
    }

    private static String readLine(Scanner input, String prompt) {
        System.out.print(prompt);
        return input.nextLine().trim();
    }

}
