// A rider has everything a person has, plus an email and a home city
public class Rider extends Person implements IRider {

    private String email;
    private String homeCity;

    // same order as the CSV file: id, name, email, phone, homeCity
    public Rider(int id, String name, String email, String phoneNumber, String homeCity) {
        super(id, name, phoneNumber);
        this.email = email;
        this.homeCity = homeCity;
    }

    @Override
    public String getEmail() {
        return email;
    }

    @Override
    public String getHomeCity() {
        return homeCity;
    }

    // riders are compared by ID
    @Override
    public int compareTo(IRider other) {
        return getId() - other.getId();
    }

    @Override
    public String toString() {
        return "Rider [" + super.toString() + ", Email: " + email + ", Home city: " + homeCity + "]";
    }
}
