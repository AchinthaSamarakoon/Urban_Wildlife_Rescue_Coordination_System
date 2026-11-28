package wild_life_rescue.model;

public abstract class Person {
    private String name;
    private String contactDetails;

    public person(String name, String contactDetails){
        this.name=name;
        this.contactDetails=contactDetails;
    }
    public String getName(){
        return name;
    }
    public String getContactDetails(){
        return contactDetails;
    }
    public abstract String getRole();
}
