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

    public static Animal create(String type, AnimalCondition condition) {
        if ("Bird".equalsIgnoreCase(type)) return new Bird(condition);
        if ("Mammal".equalsIgnoreCase(type)) return new Mammal(condition);
        if ("Reptile".equalsIgnoreCase(type)) return new Reptile(condition);
        throw new exception.InvalidAnimalTypeException("Unknown animal type: " + type);
    }

    public abstract String toString();
}
