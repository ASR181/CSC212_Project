import java.util.Scanner;

public class Main {

    // CSV files
    private static final String RIDERS_FILE = "riders_100.csv";
    private static final String DRIVERS_FILE = "drivers_30.csv";
    private static final String RIDES_FILE = "rides_40.csv";

    private static final Scanner input = new Scanner(System.in);
    private static final IRideSharingSystem system = new RideSharingSystem();

    public static void main(String[] args) {

        // Load data from CSV files, in this order
        int riders = system.loadRidersFromCSV(RIDERS_FILE);
        int drivers = system.loadDriversFromCSV(DRIVERS_FILE);
        int rides = system.loadRidesFromCSV(RIDES_FILE);

        if (riders == -1)
            System.out.println("Warning: could not open " + RIDERS_FILE);
        else
            System.out.println("Riders loaded: " + riders);

        if (drivers == -1)
            System.out.println("Warning: could not open " + DRIVERS_FILE);
        else
            System.out.println("Drivers loaded: " + drivers);

        if (rides == -1)
            System.out.println("Warning: could not open " + RIDES_FILE);
        else
            System.out.println("Rides loaded: " + rides);
        System.out.println();

        int operation;

        do {
            printMenu();
            operation = readInt("Enter your choice: ");

            switch (operation) {
                case 1:
                    printList(system.getAllRiders(), "No riders found");
                    break;

                case 2:
                    searchRiderById();
                    break;

                case 3:
                    String city = readText("Enter home city: ");
                    printList(system.searchRidersByHomeCity(city), "No riders found for this city");
                    break;

                case 4:
                    printList(system.getAllRidesAlphabetically(), "No rides found");
                    break;

                case 5:
                    showSchedule();
                    break;

                case 6:
                    showIndexStatistics();
                    break;

                case 7:
                    addRider();
                    break;

                case 8:
                    IDateTime from = readDateTime("Enter start date/time (MM/DD/YYYY HH:MM): ");
                    IDateTime to = readDateTime("Enter end date/time (MM/DD/YYYY HH:MM): ");
                    printList(system.searchRidesByPickupTimeRange(from, to), "No rides found in this range");
                    break;

                case 9:
                    VehicleType type = readVehicleType();
                    ITimeSlot slot = readTimeSlot();
                    printList(system.findAvailableDrivers(slot, type), "No available drivers found");
                    break;

                case 10:
                    addRide();
                    break;

                case 11:
                    int rideId = readInt("Enter ride ID: ");
                    if (system.cancelRide(rideId))
                        System.out.println("Ride cancelled successfully");
                    else
                        System.out.println("Failed to cancel, no ride with this ID");
                    break;

                case 12:
                    int riderId = readInt("Enter rider ID: ");
                    if (system.removeRider(riderId))
                        System.out.println("Rider removed successfully");
                    else
                        System.out.println("Failed to remove, no rider with this ID");
                    break;

                case 0:
                    System.out.println("Exiting the program");
                    break;

                default:
                    System.out.println("Invalid choice, please enter a number from 0 to 12");
            }

            System.out.println();

        } while (operation != 0);
    }

    // Displays the menu
    private static void printMenu() {
        System.out.println("========== Ride-Sharing System ==========");
        System.out.println("1. List all riders");
        System.out.println("2. Search for a rider by ID");
        System.out.println("3. Search for riders by home city");
        System.out.println("4. List all rides alphabetically by pickup location");
        System.out.println("5. Show the schedule of a rider or a driver");
        System.out.println("6. Show the size, height and smallest possible height of each index");
        System.out.println("7. Add a rider");
        System.out.println("8. List rides in a pickup time range");
        System.out.println("9. Find available drivers of a vehicle type for a time slot");
        System.out.println("10. Add a ride");
        System.out.println("11. Cancel a ride");
        System.out.println("12. Remove a rider");
        System.out.println("0. Exit");
    }

    //  searches a rider by ID and displays the number of key comparison
    private static void searchRiderById() {
        int id = readInt("Enter rider ID: ");
        IRider rider = system.searchRiderById(id);

        if (rider == null)
            System.out.println("No rider found with this ID");
        else
            System.out.println(rider);

        System.out.println("Key comparisons: " + system.nbKeyCompRiderById(id));
    }

    // shows the rides of a rider or a driver
    private static void showSchedule() {
        String person;
        while (true) {
            person = readText("Rider or driver? (R/D): ").toUpperCase();
            if (person.equals("R") || person.equals("D"))
                break;
            System.out.println("Enter R or D");
        }

        int id = readInt("Enter ID: ");
        IPerson selected;
        if (person.equals("R"))
            selected = system.searchRiderById(id);
        else
            selected = system.searchDriverById(id);

        if (selected == null) {
            System.out.println("No person found with this ID");
            return;
        }

        System.out.println(selected);
        printList(selected.getSchedule().inOrder(), "No rides in this schedule");
    }

    // shows size, height and smallest possible height of each index
    private static void showIndexStatistics() {
        IndexName[] indexes = IndexName.values();
        for (int i = 0; i < indexes.length; i++) {
            int size = system.indexSize(indexes[i]);
            int height = system.indexHeight(indexes[i]);
            System.out.println(indexes[i] + " | size: " + size + " | height: " + height
                    + " | min height: " + minHeight(size));
        }
    }

    // Smallest possible height of a tree
    private static int minHeight(int n) {
        int h = 0;
        while ((1 << h) - 1 < n) // a tree holds as largest as 2^h - 1
            h++;
        return h;
    }

    // adds a rider
    private static void addRider() {
        int id = readInt("Enter rider ID: ");
        String name = readText("Enter full name: ");
        String email = readText("Enter email: ");
        String phone = readText("Enter phone number: ");
        String city = readText("Enter home city: ");

        try {
            Rider rider = new Rider(id, name, email, phone, city);

            if (system.addRider(rider))
                System.out.println("Rider added successfully");
            else
                System.out.println("Failed to add rider, a rider with this ID already exists");

        } catch (IllegalArgumentException e) {
            System.out.println("Invalid rider information: " + e.getMessage());
        }
    }

    // adds a private or shared ride
    private static void addRide() {
        String type;
        while (true) {
            type = readText("Enter ride type (PRIVATE or SHARED): ").toUpperCase();
            if (type.equals("PRIVATE") || type.equals("SHARED"))
                break;
            System.out.println("Enter PRIVATE or SHARED");
        }

        String pickup = readText("Enter pickup location: ");
        String dropoff = readText("Enter dropoff location: ");
        ITimeSlot slot = readTimeSlot();
        int driverId = readInt("Enter driver ID: ");

        int rideId;

        if (type.equals("PRIVATE")) {
            int riderId = readInt("Enter rider ID: ");
            rideId = system.schedulePrivateRide(pickup, dropoff, slot, riderId, driverId);

        } else {
            int count = readInt("Enter number of riders (at least 2): ");
            while (count < 2) {
                System.out.println("A shared ride needs at least 2 riders");
                count = readInt("Enter number of riders: ");
            }

            int[] riderIds = new int[count];
            for (int i = 0; i < count; i++)
                riderIds[i] = readInt("Enter rider ID " + (i + 1) + ": ");

            rideId = system.scheduleSharedRide(pickup, dropoff, slot, riderIds, driverId);
        }

        if (rideId == -1)
            System.out.println("Failed to add ride, check the IDs and schedule conflicts");
        else
            System.out.println("Ride added successfully, ride ID: " + rideId);
    }

    // Print a list of one item per line or a message if it is empty
    private static <T> void printList(LinkedList<T> list, String emptyMessage) {
        if (list == null || list.empty()) {
            System.out.println(emptyMessage);
            return;
        }

        list.findFirst();
        while (true) {
            System.out.println(list.retrieve());
            if (list.last())
                break;
            list.findNext();
        }
    }

    // Read the vehiacle type
    private static VehicleType readVehicleType() {
        while (true) {
            System.out.println("Vehicle types: SEDAN, LUXURY_SEDAN, SUV, VAN");
            String value = readText("Enter vehicle type: ").toUpperCase().replace(' ', '_');

            try {
                return VehicleType.valueOf(value);
            } catch (IllegalArgumentException e) {
                System.out.println("Invalid vehicle type, please try again");
            }
        }
    }

    // Reads a pickup and drop-off date/time and returns a time slot
    private static ITimeSlot readTimeSlot() {
        while (true) {
            IDateTime start = readDateTime("Enter pickup date/time (MM/DD/YYYY HH:MM): ");
            IDateTime end = readDateTime("Enter drop-off date/time (MM/DD/YYYY HH:MM): ");

            try {
                return new TimeSlot(start, end);
            } catch (IllegalArgumentException e) {
                System.out.println("Drop-off must be after pickup, please try again");
            }
        }
    }

    // Read the date and time in the format MM/DD/YYYY HH:MM
    private static IDateTime readDateTime(String message) {
        while (true) {
            String value = readText(message);

            try {
                String[] dateTime = value.split("\\s+");
                if (dateTime.length != 2)
                    throw new IllegalArgumentException();

                String[] date = dateTime[0].split("/");
                String[] time = dateTime[1].split(":");
                if (date.length != 3 || time.length != 2)
                    throw new IllegalArgumentException();

                int month = Integer.parseInt(date[0]);
                int day = Integer.parseInt(date[1]);
                int year = Integer.parseInt(date[2]);
                int hour = Integer.parseInt(time[0]);
                int minute = Integer.parseInt(time[1]);

                return new DateTime(year, month, day, hour, minute);

            } catch (RuntimeException e) {
                System.out.println("Invalid date/time, example: 10/30/2026 14:30");
            }
        }
    }

    // Read integer
    private static int readInt(String message) {
        while (true) {
            System.out.print(message);
            try {
                return Integer.parseInt(input.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid whole number");
            }
        }
    }

    // Read line of text and trim it
    private static String readText(String message) {
        System.out.print(message);
        return input.nextLine().trim();
    }



}