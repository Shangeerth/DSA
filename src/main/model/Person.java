package model;

public abstract class Person {

    private final String id;
    private final String name;
    private final String mobileNo;
    private final String emailID;

    public Person(String id, String name, String mobileNo, String emailID) {
        this.id = id;
        this.name = name;
        this.mobileNo = mobileNo;
        this.emailID = emailID;
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getMobileNo() {
        return mobileNo;
    }

    public String getEmailID() {
        return emailID;
    }

    public abstract String getRole();

    @Override
    public String toString() {
        return getRole() + "{id='" + id +
               "', name='" + name +
               "', mobileNo='" + mobileNo +
               "', emailID='" + emailID + "'}";
    }
}