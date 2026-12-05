import java.io.*;
import java.util.Scanner;

public class RideSharingSystem implements IRideSharingSystem {

    //Rider index
    private IBST<Integer, IRider> ridersById = new BST<>();
    private IBST<String, IBST<Integer, IRider>> ridersByName = new BST<>();
    private IBST<String, IBST<Integer, IRider>> ridersByCity = new BST<>();
    //Driver index
    private IBST<Integer, IDriver> driversById = new BST<>();
    private IBST<String, IDriver> driversByPlate = new BST<>();
    private IBST<VehicleType, IBST<Integer, IDriver>> driversByType = new BST<>();
    //Ride index
    private IBST<Integer, IRide> ridesById = new BST<>();
    private IBST<String, IBST<Integer, IRide>> ridesByLocation = new BST<>();
    private IBST<IDateTime, IBST<Integer, IRide>> ridesByTime = new BST<>();

    private int lastRideId = 0;

    public RideSharingSystem(){
    }


    // loading files using scanner
    // returns the number of riders added, or -1 if the file cannot be opened
    public int loadRidersFromCSV(String ridersFilePath){

        Scanner input = null;
        int count = 0;
        try{
            input = new Scanner(new File(ridersFilePath));
            while(input.hasNextLine()){
                String riderData = input.nextLine().trim();
                if(riderData.isEmpty())
                    continue;
                try{        // trim the data and store them in variable
                    String[] data = riderData.split(",");
                    int id = Integer.parseInt(data[0].trim());
                    String name = data[1].trim();
                    String email = data[2].trim();
                    String phoneNumber = data[3].trim();
                    String city = data[4].trim();

                    Rider rider = new Rider(id, name, email, phoneNumber, city);
                    if(addRider(rider))
                        count++;
                } catch(IllegalArgumentException e){
                // there is no specific need to adjust exception
                } catch(ArrayIndexOutOfBoundsException e){
                // there is no specific need to adjust exception
                }
            }
            ridersById = balanceIdIndex(ridersById, new IRider[ridersById.size()]);     //balancing
            return count;
        } catch(FileNotFoundException e){
            return -1;
        } finally {
            if(input != null)
                input.close();      // must close the stream
        }
    }

    // returns the number of drivers added, or -1 if the file cannot be opened
    public int loadDriversFromCSV(String driversFilePath){

        Scanner input = null;
        int count = 0;
        try{
            input = new Scanner(new File(driversFilePath));
            while(input.hasNextLine()){
                String driverData = input.nextLine().trim();
                if(driverData.isEmpty())
                    continue;
                try{
                    String[] data = driverData.split(",");
                    int id = Integer.parseInt(data[0].trim());
                    String name = data[1].trim();
                    String phoneNumber = data[2].trim();
                    String vehiclePlate = data[3].trim();
                    VehicleType vehicleType = VehicleType.valueOf(data[4].trim()); // enum must be parsed after trimming

                    Driver driver = new Driver(id, name, phoneNumber, vehiclePlate, vehicleType);
                    if(addDriver(driver))
                        count++;
                } catch(IllegalArgumentException e){

                } catch(ArrayIndexOutOfBoundsException e){

                }
            }
            driversById = balanceIdIndex(driversById, new IDriver[driversById.size()]);
            return count;
        } catch(FileNotFoundException e){
            return -1;
        } finally {
            if(input != null)
                input.close();
        }
    }

    // returns the number of rides scheduled, or -1 if the file cannot be opened
    // note: in the file the driver ID comes BEFORE the rider IDs
    public int loadRidesFromCSV(String ridesFilePath){

        Scanner input = null;
        int count = 0;
        try{
            input = new Scanner(new File(ridesFilePath));
            while(input.hasNextLine()){
                String rideData = input.nextLine().trim();
                if(rideData.isEmpty())
                    continue;
                try{
                    String[] data = rideData.split(",");
                    String rideType = data[0].trim();
                    String pickupLocation = data[1].trim();
                    IDateTime pickupTime = formatDateTime(data[2]);
                    IDateTime dropoffTime = formatDateTime(data[3]);
                    String dropoffLocation = data[4].trim();
                    int driverID = Integer.parseInt(data[5].trim());
                    int[] riderIDs = formatRiderIds(data[6]);
                    ITimeSlot timeSlot = new TimeSlot(pickupTime, dropoffTime); // throws if pickup is not before drop-off

                    int rideId = -1;
                    // depending on the ride type:
                    if(rideType.equals("PRIVATE"))
                        rideId = schedulePrivateRide(pickupLocation, dropoffLocation, timeSlot, riderIDs[0], driverID);
                    else if(rideType.equals("SHARED"))
                        rideId = scheduleSharedRide(pickupLocation, dropoffLocation, timeSlot, riderIDs, driverID);

                    if(rideId != -1)
                        count++;
                } catch(IllegalArgumentException e){

                } catch(ArrayIndexOutOfBoundsException e){

                }
            }
            return count;
        } catch(FileNotFoundException e){
            return -1;
        } finally {
            if(input != null)
                input.close();
        }
    }

    private IDateTime formatDateTime(String text){
        String[] dateAndTime = text.trim().split(" ");
        String[] date = dateAndTime[0].split("/");
        String[] time = dateAndTime[1].split(":");

        int month = Integer.parseInt(date[0]);
        int day = Integer.parseInt(date[1]);
        int year = Integer.parseInt(date[2]);
        int hour = Integer.parseInt(time[0]);
        int minute = Integer.parseInt(time[1]);

        IDateTime result = new DateTime(year, month, day, hour, minute);

        return result;
    }

    private int[] formatRiderIds(String data){
        String[] records = data.trim().split(";");
        int[] ids = new int[records.length];
        for(int i = 0; i < records.length; i++)
            ids[i] = Integer.parseInt(records[i].trim());
        return ids;
    }

    // riders

    public boolean addRider(IRider rider){

        if(rider == null)
            return false;

        // check the ID first, so a rejected rider is not left in any index
        if(ridersById.findKey(rider.getId()))
            return false;

        ridersById.insert(rider.getId(), rider);
        addToRiderIndex(ridersByName, rider.getName(), rider);
        addToRiderIndex(ridersByCity, rider.getHomeCity(), rider);
        return true;
    }

    // adds a rider to a BST inside a BST (by name or by city)
    private void addToRiderIndex(IBST<String, IBST<Integer, IRider>> index, String key, IRider rider){
        if(index.findKey(key))
            index.retrieve().insert(rider.getId(), rider);   // key exists: add to its inner BST
        else{
            IBST<Integer, IRider> inner = new BST<>();       // new key: make a new inner BST
            inner.insert(rider.getId(), rider);
            index.insert(key, inner);
        }
    }

    // removes a rider from a BST inside a BST; if the inner BST becomes empty, its key is removed too
    private void removeFromRiderIndex(IBST<String, IBST<Integer, IRider>> index, String key, int riderId){
        if(!index.findKey(key))
            return;
        IBST<Integer, IRider> inner = index.retrieve();
        inner.removeKey(riderId);
        if(inner.empty())
            index.removeKey(key);
    }

    public IRider searchRiderById(int riderId){
        if(ridersById.findKey(riderId))
            return ridersById.retrieve();
        return null;
    }

    // the inner BST is keyed by ID, so inOrder gives the riders sorted by ID
    public LinkedList<IRider> searchRidersByName(String fullName){
        if(ridersByName.findKey(fullName))
            return ridersByName.retrieve().inOrder();
        return new LinkedList<IRider>();
    }

    public LinkedList<IRider> searchRidersByHomeCity(String homeCity){
        if(ridersByCity.findKey(homeCity))
            return ridersByCity.retrieve().inOrder();
        return new LinkedList<IRider>();
    }

    public LinkedList<IRider> getAllRiders(){
        return ridersById.inOrder();
    }

    // remove rider from all records
    public boolean removeRider(int riderId){
        IRider rider = searchRiderById(riderId);
        if(rider == null)
            return false;

        // take a copy of the schedule first, because it changes while we remove rides
        LinkedList<IRide> rides = rider.getSchedule().inOrder();
        if(!rides.empty()){
            rides.findFirst();
            while(true){
                IRide ride = rides.retrieve();

                if(ride instanceof IPrivateRide)
                    cancelRide(ride.getRideId());          // private ride: delete it
                else if(ride instanceof ISharedRide){
                    ISharedRide shared = (ISharedRide) ride;
                    shared.removeParticipantById(riderId); // shared ride: take the rider out
                    rider.getSchedule().removeKey(ride.getTimeSlot());
                    if(shared.isEmpty())
                        cancelRide(ride.getRideId());      // no riders left: delete it
                }

                if(rides.last())
                    break;
                rides.findNext();
            }
        }

        ridersById.removeKey(riderId);
        removeFromRiderIndex(ridersByName, rider.getName(), riderId);
        removeFromRiderIndex(ridersByCity, rider.getHomeCity(), riderId);
        return true;
    }

    // drivers

    public boolean addDriver(IDriver driver){

        if(driver == null)
            return false;

        // ID and plate must both be unique; check before adding anything
        if(driversById.findKey(driver.getId()))
            return false;
        if(driversByPlate.findKey(driver.getVehiclePlate()))
            return false;

        driversById.insert(driver.getId(), driver);
        driversByPlate.insert(driver.getVehiclePlate(), driver);

        VehicleType type = driver.getVehicleType();
        if(driversByType.findKey(type))
            driversByType.retrieve().insert(driver.getId(), driver);
        else{
            IBST<Integer, IDriver> inner = new BST<>();
            inner.insert(driver.getId(), driver);
            driversByType.insert(type, inner);
        }
        return true;
    }

    public IDriver searchDriverById(int driverId){
        if(driversById.findKey(driverId))
            return driversById.retrieve();
        return null;
    }

    public LinkedList<IDriver> searchDriversByVehicleType(VehicleType vehicleType){
        if(driversByType.findKey(vehicleType))
            return driversByType.retrieve().inOrder();
        return new LinkedList<IDriver>();
    }

    public LinkedList<IDriver> getAllDrivers(){
        return driversById.inOrder();
    }

    // remove driver from all records
    public boolean removeDriver(int driverId){

        IDriver driver = searchDriverById(driverId);
        if(driver == null)
            return false;

        // delete all the driver's rides (copy first, since cancelRide changes the schedule)
        LinkedList<IRide> rides = driver.getSchedule().inOrder();
        if(!rides.empty()){
            rides.findFirst();
            while(true){
                cancelRide(rides.retrieve().getRideId());
                if(rides.last())
                    break;
                rides.findNext();
            }
        }

        driversById.removeKey(driverId);
        driversByPlate.removeKey(driver.getVehiclePlate());

        VehicleType type = driver.getVehicleType();
        if(driversByType.findKey(type)){
            IBST<Integer, IDriver> inner = driversByType.retrieve();
            inner.removeKey(driverId);
            if(inner.empty())
                driversByType.removeKey(type);
        }
        return true;
    }

    // rides

    // schedules a private ride, returns the new ride ID, or -1 if any check fails
    public int schedulePrivateRide(String pickupLocation, String dropoffLocation, ITimeSlot timeSlot, int riderId, int driverId){

        if(pickupLocation == null || timeSlot == null)
            return -1;

        IRider rider = searchRiderById(riderId);
        IDriver driver = searchDriverById(driverId);
        if(rider == null || driver == null)
            return -1;

        // a conflict check is one BST search: findKey is true if any ride overlaps the slot
        if(rider.getSchedule().findKey(timeSlot) || driver.getSchedule().findKey(timeSlot))
            return -1;

        lastRideId++;
        IRide ride = new PrivateRide(lastRideId, pickupLocation, dropoffLocation, timeSlot, rider, driver);
        addRideToIndexes(ride);
        rider.getSchedule().insert(timeSlot, ride);
        return lastRideId;
    }

    // every check is done before anything changes
    public int scheduleSharedRide(String pickupLocation, String dropoffLocation, ITimeSlot timeSlot, int[] riderIds, int driverId){

        if(pickupLocation == null || timeSlot == null || riderIds == null || riderIds.length < 2)
            return -1;

        IDriver driver = searchDriverById(driverId);
        if(driver == null || driver.getSchedule().findKey(timeSlot))
            return -1;

        IRider[] riders = new IRider[riderIds.length];
        IBST<Integer, IRider> checked = new BST<>();    // temporary BST to detect duplicate IDs
        for(int i = 0; i < riderIds.length; i++){
            riders[i] = searchRiderById(riderIds[i]);
            if(riders[i] == null || riders[i].getSchedule().findKey(timeSlot))
                return -1;                              // rider missing or busy
            if(!checked.insert(riderIds[i], riders[i]))
                return -1;                              // same rider given twice
        }

        lastRideId++;
        ISharedRide ride = new SharedRide(lastRideId, pickupLocation, dropoffLocation, timeSlot, driver);
        for(int i = 0; i < riders.length; i++){
            ride.addParticipant(riders[i]);
            riders[i].getSchedule().insert(timeSlot, ride);
        }
        addRideToIndexes(ride);
        return lastRideId;
    }


    // deletes the ride from every index and from the schedules of the driver and riders
    public boolean cancelRide(int rideId){

        if(!ridesById.findKey(rideId))
            return false;
        IRide ride = ridesById.retrieve();

        ridesById.removeKey(rideId);
        removeFromRideIndex(ridesByLocation, ride.getPickupLocation(), rideId);
        removeFromRideIndex(ridesByTime, ride.getTimeSlot().getStart(), rideId);

        removeFromSchedule(ride.getDriver(), ride);
        if(ride instanceof IPrivateRide)
            removeFromSchedule(((IPrivateRide) ride).getRider(), ride);
        else if(ride instanceof ISharedRide){
            LinkedList<IRider> participants = ((ISharedRide) ride).getParticipants();
            if(!participants.empty()){
                participants.findFirst();
                while(true){
                    removeFromSchedule(participants.retrieve(), ride);
                    if(participants.last())
                        break;
                    participants.findNext();
                }
            }
        }
        return true;
    }

    // rides from this pickup location, sorted by ride ID
    public LinkedList<IRide> searchRidesByPickupLocation(String pickupLocation){
        if(pickupLocation != null && ridesByLocation.findKey(pickupLocation))
            return ridesByLocation.retrieve().inOrder();
        return new LinkedList<IRide>();
    }

    // rides of every rider with this name, found through their schedules, each ride once, sorted by ride ID
    public LinkedList<IRide> searchRidesByRiderName(String riderName){

        IBST<Integer, IRide> found = new BST<>();    // temporary BST: removes repeats and sorts by ride ID
        if(riderName == null)
            return found.inOrder();

        LinkedList<IRider> riders = searchRidersByName(riderName);
        if(riders.empty())
            return found.inOrder();

        riders.findFirst();
        while(true){
            LinkedList<IRide> rides = riders.retrieve().getSchedule().inOrder();
            if(!rides.empty()){
                rides.findFirst();
                while(true){
                    found.insert(rides.retrieve().getRideId(), rides.retrieve());   // a repeated ID is ignored
                    if(rides.last())
                        break;
                    rides.findNext();
                }
            }
            if(riders.last())
                break;
            riders.findNext();
        }
        return found.inOrder();
    }

    // participants of the shared ride with this ID, sorted by rider ID
    public LinkedList<IRider> getSharedRideParticipants(int rideId){
        if(ridesById.findKey(rideId) && ridesById.retrieve() instanceof ISharedRide)
            return ((ISharedRide) ridesById.retrieve()).getParticipants();
        return new LinkedList<IRider>();
    }

    // all rides by pickup location (outer BST), ties by ride ID (inner BST)
    public LinkedList<IRide> getAllRidesAlphabetically(){

        LinkedList<IRide> result = new LinkedList<IRide>();
        LinkedList<IBST<Integer, IRide>> trees = ridesByLocation.inOrder();
        if(trees.empty())
            return result;

        trees.findFirst();
        while(true){
            LinkedList<IRide> rides = trees.retrieve().inOrder();
            if(!rides.empty()){
                rides.findFirst();
                while(true){
                    result.insert(rides.retrieve());
                    if(rides.last())
                        break;
                    rides.findNext();
                }
            }
            if(trees.last())
                break;
            trees.findNext();
        }
        return result;
    }

    // adds a new ride to the three ride indexes and to its driver's schedule
    private void addRideToIndexes(IRide ride){
        ridesById.insert(ride.getRideId(), ride);
        addToRideIndex(ridesByLocation, ride.getPickupLocation(), ride);
        addToRideIndex(ridesByTime, ride.getTimeSlot().getStart(), ride);
        ride.getDriver().getSchedule().insert(ride.getTimeSlot(), ride);
    }

    // adds a ride to a BST inside a BST (by pickup location or by pickup time)
    private <K extends Comparable<K>> void addToRideIndex(IBST<K, IBST<Integer, IRide>> index, K key, IRide ride){
        if(index.findKey(key))
            index.retrieve().insert(ride.getRideId(), ride);
        else{
            IBST<Integer, IRide> inner = new BST<>();
            inner.insert(ride.getRideId(), ride);
            index.insert(key, inner);
        }
    }

    // removes a ride from a BST inside a BST; if the inner BST becomes empty, its key is removed also
    private <K extends Comparable<K>> void removeFromRideIndex(IBST<K, IBST<Integer, IRide>> index, K key, int rideId){
        if(!index.findKey(key))
            return;
        IBST<Integer, IRide> inner = index.retrieve();
        inner.removeKey(rideId);
        if(inner.empty())
            index.removeKey(key);
    }

    // removes the ride from a person's schedule, only if that exact ride is there
    private void removeFromSchedule(IPerson person, IRide ride){
        IBST<ITimeSlot, IRide> schedule = person.getSchedule();
        if(schedule.findKey(ride.getTimeSlot()) && schedule.retrieve() == ride)
            schedule.removeKey(ride.getTimeSlot());
    }

    public LinkedList<IRide> searchRidesByPickupTimeRange(IDateTime from, IDateTime to) {
        LinkedList<IRide> result = new LinkedList<IRide>();
        if (from == null || to == null)
            return result;

        //one tree for each pickup time in range
        LinkedList<IBST<Integer, IRide>> trees = ridesByTime.rangeSearch(from, to);
        if (trees.empty())
            return result;

        trees.findFirst();
        while (true) {
            LinkedList<IRide> rides = trees.retrieve().inOrder(); //get them in order
            if (!rides.empty()) {
                rides.findFirst();
                while (true) { //copy all rides to the result
                    result.insert(rides.retrieve());
                    if (rides.last())
                        break;
                    rides.findNext();
                }
            }
            if (trees.last())
                break;
            trees.findNext();
        }
        return result;
    }

    public LinkedList<IDriver> findAvailableDrivers(ITimeSlot timeSlot, VehicleType vehicleType) {
        LinkedList<IDriver> result = new LinkedList<IDriver>();
        if (timeSlot == null || vehicleType == null || !driversByType.findKey(vehicleType))
            return result;

        LinkedList<IDriver> drivers = driversByType.retrieve().inOrder();
        if (drivers.empty())
            return result;

        drivers.findFirst();
        while (true) {
            IDriver driver = drivers.retrieve();
            if (!driver.getSchedule().findKey(timeSlot))
                result.insert(driver);
            if (drivers.last())
                break;
            drivers.findNext();
        }
        return result;
    }

    public int nbKeyCompRiderById(int riderId) {
        return ridersById.nbKeyComp(riderId);
    }

    public int indexSize(IndexName index) {
        switch (index) {
            case RIDERS_BY_ID:
                return ridersById.size();
            case RIDERS_BY_NAME:
                return ridersByName.size();
            case RIDERS_BY_HOME_CITY:
                return ridersByCity.size();
            case DRIVERS_BY_ID:
                return driversById.size();
            case DRIVERS_BY_PLATE:
                return driversByPlate.size();
            case DRIVERS_BY_VEHICLE_TYPE:
                return driversByType.size();
            case RIDES_BY_ID:
                return ridesById.size();
            case RIDES_BY_PICKUP_LOCATION:
                return ridesByLocation.size();
            case RIDES_BY_PICKUP_TIME:
                return ridesByTime.size();
            default:
                return 0;
        }
    }

    public int indexHeight(IndexName index) {
        switch (index) {
            case RIDERS_BY_ID:
                return ridersById.height();
            case RIDERS_BY_NAME:
                return ridersByName.height();
            case RIDERS_BY_HOME_CITY:
                return ridersByCity.height();
            case DRIVERS_BY_ID:
                return driversById.height();
            case DRIVERS_BY_PLATE:
                return driversByPlate.height();
            case DRIVERS_BY_VEHICLE_TYPE:
                return driversByType.height();
            case RIDES_BY_ID:
                return ridesById.height();
            case RIDES_BY_PICKUP_LOCATION:
                return ridesByLocation.height();
            case RIDES_BY_PICKUP_TIME:
                return ridesByTime.height();
            default:
                return 0;
        }
    }

    // rebuilds ID index so it has the smallest possible height
    // the middle is inserted, then the middle of each half
    private <T extends IPerson> IBST<Integer, T> balanceIdIndex(IBST<Integer, T> index, T[] sorted){
        LinkedList<T> people = index.inOrder();     // inOrder gives the people sorted by ID
        int i = 0;
        if(!people.empty()){
            people.findFirst();
            while(true){
                sorted[i++] = people.retrieve();
                if(people.last())
                    break;
                people.findNext();
            }
        }
        IBST<Integer, T> balanced = new BST<>();
        insertMiddleFirst(balanced, sorted, 0, sorted.length - 1);
        return balanced;
    }

    // inserts sorted[middle] first, then does the same for the left and the right half
    private <T extends IPerson> void insertMiddleFirst(IBST<Integer, T> tree, T[] sorted, int low, int high){
        if(low > high)
            return;
        int middle = (low + high) / 2;
        tree.insert(sorted[middle].getId(), sorted[middle]);
        insertMiddleFirst(tree, sorted, low, middle - 1);
        insertMiddleFirst(tree, sorted, middle + 1, high);
    }
}
