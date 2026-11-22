
public abstract class Person implements IPerson {

    protected final int id;
    protected final String name;
    protected String phoneNumber;
    protected IBST<ITimeSlot, IRide> schedule;

    public Person(int id, String name, String phoneNumber) {
        this.id = id;
        this.name = name;
        setPhoneNumber(phoneNumber);
        this.schedule = new BST<>();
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
        if (phoneNumber == null ||
                !phoneNumber.matches("[0-9]{10}")) {
            throw new IllegalArgumentException(
                    "Phone number must contain exactly 10 digits");
        }

        this.phoneNumber = phoneNumber;
    }

    @Override
    public IBST<ITimeSlot, IRide> getSchedule() {
        return schedule;
    }

    @Override
    public String toString() {
        return "ID: " + id
                + ", Name: " + name
                + ", Phone: " + phoneNumber;
    }
}
