package wild_life_rescue.model;

import wild_life_rescue.exception.InvalidTeamInfoException;

public class Equipment {
    private String equipmentId;
    private String name;
    public Equipment(String equipmentId, String name) throws InvalidTeamInfoException {
        if(name==null||name.isBlank()){
            throw new InvalidTeamInfoException("Equipment name cannot be empty");
        }
        if (name == null || name.isBlank()) {
            throw new InvalidTeamInfoException("Equipment name cannot be empty.");
        }
        this.name=name.trim();
        this.equipmentId = equipmentId.trim();
    }
    public String getName() {
        return name;
    }
    public String getEquipmentId() {
        return equipmentId;
    }

    // true if both objects have the same ID
    public boolean hasSameId(Equipment other) {
        return other != null && equipmentId.equalsIgnoreCase(other.equipmentId);
    }

    // true if this equipment matches a required name
    public boolean matchesName(String requiredName) {
        return requiredName != null && name.equalsIgnoreCase(requiredName.trim());
    }
}
