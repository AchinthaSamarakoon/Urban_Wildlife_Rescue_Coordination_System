package wild_life_rescue.model;

public class TeamMember extends Person {
    private String memberRole;
    public TeamMember(String name, String contactDetails, String memberRole){
        super(name, contactDetails);
        this.memberRole=memberRole;
    }
    public String getMemberRole(){
        return memberRole;
    }

    @Override
    public String getRole(){
        return "Team Member";
    }
}
