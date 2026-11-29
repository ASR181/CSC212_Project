import java.io.*;
import java.util.Scanner;

public class RideSharingSystem implements IRideSharingSystem {

    //Rider index
    private IBST<Integer, IRider> riderById = new BST<>();
    private IBST<String, IBST<Integer, IRider>> ridersByName = new BST<>();
    private IBST<String, IBST<Integer, IRider>> ridersByCity = new BST<>();
    //Driver index
    private IBST<Integer, IDriver> driverById = new BST<>();
    private IBST<String, IDriver> driversByPlate = new BST<>();
    private IBST<VehicleType, IBST<Integer, IDriver>> driversByType = new BST<>();
    //Ride index
    private IBST<Integer, IRide> ridesById = new BST<>();
    private IBST<String, IBST<Integer, IRide>> ridesByLocation = new BST<>();
    private IBST<IDateTime, IBST<Integer, IRide>> ridesByTime = new BST<>();

    public RideSharingSystem(){
    }


    // loading files using scanner
    public boolean loadRidersFromCSV(String ridersFilePath){

        Scanner input = null;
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
                    addRider(rider);
                } catch(IllegalArgumentException e){
                // there is no specific need to adjust exception
                } catch(ArrayIndexOutOfBoundsException e){
                // there is no specific need to adjust exception
                }
            }
            return true;
        } catch(FileNotFoundException e){
            return false;
        } finally {
            if(input != null)
                input.close();      // must close the stream
        }
    }

    public boolean loadDriversFromCSV(String driversFilePath){

        Scanner input = null;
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
                    addDriver(driver);
                } catch(IllegalArgumentException e){

                } catch(ArrayIndexOutOfBoundsException e){

                }
            }
            return true;
        } catch(FileNotFoundException e){
            return false;
        } finally {
            if(input != null)
                input.close();
        }
    }

    public boolean loadRidesFromCSV(String ridesFilePath){

        Scanner input = null;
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
                    // depending on the ride type:
                    if(rideType.equals("PRIVATE"))
                        schedulePrivateRide(pickupLocation, pickupTime, dropoffTime, dropoffLocation, riderIDs[0], driverID);
                    else if(rideType.equals("SHARED"))
                        scheduleSharedRide(pickupLocation, pickupTime, dropoffTime, dropoffLocation, riderIDs, driverID);

                } catch(IllegalArgumentException e){

                } catch(ArrayIndexOutOfBoundsException e){

                }
            }
            return true;
        } catch(FileNotFoundException e){
            return false;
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

    public boolean addRider(IRider rider){

        if(rider == null)
            return false;

        if(riders.findByEmail(rider.getEmail()) != null)
            return false;

        boolean result = riders.add(rider);
        return result;
    }

    public boolean addDriver(IDriver driver){

        if(driver == null)
            return false;

        if(drivers.findByVehiclePlate(driver.getVehiclePlate()) != null)
            return false;

        boolean result = drivers.add(driver);
        return result;
    }

    public IRider searchRiderById(int riderId){
        return riders.findById(riderId);
    }

    public IRider searchRiderByEmail(String email){
        return riders.findByEmail(email);
    }

    public LinkedList<IRider> searchRidersByName(String fullName){
        return riders.findByName(fullName);
    }

    public LinkedList<IRider> searchRidersByHomeCity(String homeCity){
        return riders.findByHomeCity(homeCity);
    }

    public LinkedList<IRider> getAllRiders(){
        return riders.getAll();
    }

    public IDriver searchDriverById(int driverId){
        return drivers.findById(driverId);
    }

    public IDriver searchDriverByVehiclePlate(String vehiclePlate){
        return drivers.findByVehiclePlate(vehiclePlate);
    }

    public LinkedList<IDriver> searchDriversByVehicleType(VehicleType vehicleType){
        return drivers.findByVehicleType(vehicleType);
    }

    public LinkedList<IDriver> getAllDrivers(){
        return drivers.getAll();
    }

    public boolean removeRider(int riderId){
        IRider rider = riders.findById(riderId);
        if(rider == null)
            return false;
        // remove rider from all records
        LinkedList<IRide> history = rider.getRideHistory();
        if(!history.empty()){
            history.findFirst();
            while(true){
                IRide ride = history.retrieve();

                if(ride instanceof IPrivateRide){

                    rides.removeRideById(ride.getRideId());
                    removeFromHistory(ride.getDriver().getRideHistory(), ride.getRideId());
                }
                else if(ride instanceof ISharedRide){
                    ISharedRide shared = (ISharedRide) ride;
                    shared.removeParticipantById(riderId);
                    if(shared.isEmpty()){
                        rides.removeRideById(ride.getRideId());
                        removeFromHistory(ride.getDriver().getRideHistory(), ride.getRideId());
                    }
                }

                if(history.last())
                    break;
                history.findNext();
            }
        }

        riders.removeById(riderId);
        return true;
    }
    // private are used to minimize code redundency
    private void removeFromHistory(LinkedList<IRide> history, int rideId){
        if(history.empty())
            return;
        history.findFirst();
        while(true){
            if(history.retrieve().getRideId() == rideId){
                history.remove();
                return;
            }
            if(history.last())
                return;
            history.findNext();
        }
    }
    // remove driver from all records
    public boolean removeDriver(int driverId){

        IDriver driver = drivers.findById(driverId);
        if(driver == null)
            return false;

        LinkedList<IRide> history = driver.getRideHistory();
        if(!history.empty()){
            history.findFirst();
            while(true){
                IRide ride = history.retrieve();
                rides.removeRideById(ride.getRideId());

                if(ride instanceof IPrivateRide){
                    IRider rider = ((IPrivateRide) ride).getRider();
                    removeFromHistory(rider.getRideHistory(), ride.getRideId());
                }
                else if(ride instanceof ISharedRide){
                    LinkedList<IRider> participants = ((ISharedRide) ride).getParticipants();
                    if(!participants.empty()){
                        participants.findFirst();
                        while(true){
                            removeFromHistory(participants.retrieve().getRideHistory(), ride.getRideId());
                            if(participants.last())
                                break;
                            participants.findNext();
                        }
                    }
                }

                if(history.last())
                    break;
                history.findNext();
            }
        }

        drivers.removeById(driverId);
        return true;
    }
    // checking the validity of time
    private boolean timeIsValid(IDateTime pickup, IDateTime dropoff){
        return pickup != null && dropoff != null && pickup.compareTo(dropoff) < 0;
    }

    public boolean schedulePrivateRide(String pickupLocation, IDateTime pickupTime, IDateTime dropoffTime, String dropoffLocation, int riderId, int driverId){

        if(!timeIsValid(pickupTime, dropoffTime))
            return false;
        // only one rider
        IRider rider = riders.findById(riderId);
        IDriver driver = drivers.findById(driverId);
        if(rider == null || driver == null)
            return false;

        if(hasConflict(rider, pickupTime, dropoffTime) || hasConflict(driver, pickupTime, dropoffTime))
            return false;

        IRide ride = new PrivateRide(pickupLocation, pickupTime, dropoffTime, dropoffLocation, driver, rider);
        rides.addRide(ride);
        addToHistory(rider, ride);
        addToHistory(driver, ride);
        return true;
    }
    // all riders ids must be added
    public boolean scheduleSharedRide(String pickupLocation, IDateTime pickupTime, IDateTime dropoffTime, String dropoffLocation, int[] riderIds, int driverId){

        if(riderIds == null || riderIds.length == 0 || !timeIsValid(pickupTime, dropoffTime))
            return false;

        IDriver driver = drivers.findById(driverId);
        if(driver == null || hasConflict(driver, pickupTime, dropoffTime))
            return false;


        IRider[] rideRiders = new IRider[riderIds.length];
        for(int i = 0; i < riderIds.length; i++){
            for(int j = 0; j < i; j++)
                if(riderIds[j] == riderIds[i])
                    return false;

            rideRiders[i] = riders.findById(riderIds[i]);
            if(rideRiders[i] == null || hasConflict(rideRiders[i], pickupTime, dropoffTime))
                return false;
        }

        ISharedRide ride = new SharedRide(pickupLocation, pickupTime, dropoffTime, dropoffLocation, driver);
        for(int i = 0; i < rideRiders.length; i++){
            ride.addParticipant(rideRiders[i]);
            addToHistory(rideRiders[i], ride);
        }
        rides.addRide(ride);
        addToHistory(driver, ride);
        return true;
    }
    // to check for any conflict or overlapping
    private boolean hasConflict(IPerson person, IDateTime pickup, IDateTime dropoff){
        LinkedList<IRide> history = person.getRideHistory();
        if(history.empty())
            return false;
        history.findFirst();
        while(true){
            IRide ride = history.retrieve();
            if(pickup.compareTo(ride.getDropoffTime()) < 0 && ride.getPickupTime().compareTo(dropoff) < 0)
                return true;
            if(history.last())
                return false;
            history.findNext();
        }
    }

    private void addToHistory(IPerson person, IRide ride){
        LinkedList<IRide> history = person.getRideHistory();
        if(!history.empty()){
            history.findFirst();
            while(!history.last())
                history.findNext();
        }
        history.insert(ride);
    }

    public LinkedList<IRide> searchRidesByPickupLocation(String pickupLocation){
        return rides.findByPickupLocation(pickupLocation);
    }

    public LinkedList<IRide> searchRidesByRiderName(String riderName){
        return rides.findByRiderName(riderName);
    }

    public LinkedList<IRider> getSharedRideParticipants(String pickupLocation){

        LinkedList<IRider> result = new LinkedList<IRider>();
        LinkedList<IRide> ridesAtPickup = rides.findByPickupLocation(pickupLocation);
        if(ridesAtPickup.empty())
            return result;
        // all rides including shared and private, so must cast it.
        ridesAtPickup.findFirst();
        while(true){
            IRide ride = ridesAtPickup.retrieve();
            if(ride instanceof ISharedRide){

                LinkedList<IRider> participants = ((ISharedRide) ride).getParticipants();
                if(!participants.empty()){
                    participants.findFirst();
                    while(true){
                        result.insert(participants.retrieve());
                        if(participants.last())
                            break;
                        participants.findNext();
                    }
                }
                return result;
            }
            if(ridesAtPickup.last())
                return result;
            ridesAtPickup.findNext();
        }
    }

    public LinkedList<IRide> getAllRidesAlphabetically(){
        return rides.getAllAlphabetically();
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
}
