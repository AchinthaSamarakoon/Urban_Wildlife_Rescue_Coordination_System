package wild_life_rescue.model;

import wild_life_rescue.exception.InvalidAnimalTypeException;

public class Animal {
    private AnimalType animalType;
    public Animal(AnimalType animalType) throws InvalidAnimalTypeException {
        if(animalType == null){
            throw new InvalidAnimalTypeException("animalType is requierd");
        }
        this.animalType=animalType;
    }
    public AnimalType getAnimalType() {
        return animalType;
    }
}
