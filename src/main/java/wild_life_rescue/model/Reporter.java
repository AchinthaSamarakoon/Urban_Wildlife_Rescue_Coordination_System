package wild_life_rescue.model;

public class Reporter extends Person {
    private String reporterType;//public or staff
    public Reporter(String name, String contactDetails, String reporterType){
        super(name, contactDetails);
        this.reporterType=reporterType;
    }
    public String getRepoterType(){
        return reporterType;
    }
    @Override
    public String getRole() {
        return "Reporter";
    }
}
