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
                       
                        break;
                    case 6:
                        
                        break;
                    case 7:
                       
                        break;
                    case 8:
                       
                        break;
                    case 9:
                        
                        break;
                    case 10:
                        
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
