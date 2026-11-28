package wild_life_rescue.model;

public class RescueCoordinator extends Person {
    private String coordinatorId;
    public RescueCoordinator(String name, String contactDetails, String coordinatorId){
        super(name, contactDetails);
        this.coordinatorId=coordinatorId;
    }
    public String getCoordinatorId(){
        return coordinatorId;
    }
    @Override
    public String getRole() {
        return "Rescue Coordinator";
    }
}
