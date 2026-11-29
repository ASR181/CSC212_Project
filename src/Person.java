// Common stuff for riders and drivers: ID, name, phone, and schedule
public abstract class Person implements IPerson {

    private int id;
    private String name;
    private String phoneNumber;
    private IBST<ITimeSlot, IRide> schedule; // this person's rides, sorted by time

    public Person(int id, String name, String phoneNumber) {
        if (!isValidPhone(phoneNumber))
            throw new IllegalArgumentException("Phone number must be exactly 10 digits: " + phoneNumber);

        this.id = id;
        this.name = name;
        this.phoneNumber = phoneNumber;
        this.schedule = new BST<ITimeSlot, IRide>();
    }

    @Override
    public int getId() {
        return id;
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public String getPhoneNumber() {
        return phoneNumber;
    }

    @Override
    public void setPhoneNumber(String phoneNumber) {
        if (!isValidPhone(phoneNumber))
            throw new IllegalArgumentException("Phone number must be exactly 10 digits: " + phoneNumber);
        this.phoneNumber = phoneNumber;
    }

    // phone must be exactly 10 digits
    private boolean isValidPhone(String phone) {
        if (phone == null || phone.length() != 10)
            return false;
        for (int i = 0; i < phone.length(); i++) {
            char c = phone.charAt(i);
            if (c < '0' || c > '9')
                return false;
        }
        return true;
    }

    @Override
    public IBST<ITimeSlot, IRide> getSchedule() {
        return schedule;
    }

    @Override
    public String toString() {
        return "ID: " + id + ", Name: " + name + ", Phone: " + phoneNumber;
    }
}
