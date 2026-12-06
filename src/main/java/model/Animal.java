package model;

import enums.AnimalCondition;

public abstract class Animal {
    private AnimalCondition condition;

    public Animal(AnimalCondition condition){
        this.condition = condition;
    }

    public AnimalCondition getCondition(){
        return condition;
    }

    public void setCondition(AnimalCondition condition) {
        this.condition = condition;
    }

    public abstract String getAnimalType();
}
