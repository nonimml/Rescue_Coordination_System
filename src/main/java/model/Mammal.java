package model;

import enums.AnimalCondition;

public class Mammal extends Animal {

    public Mammal(AnimalCondition condition) {
        super(condition);
    }

    @Override
    public String getAnimalType() {
        return "Mammal";
    }
}
