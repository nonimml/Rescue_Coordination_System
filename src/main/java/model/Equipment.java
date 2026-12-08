package model;

public class Equipment {

    private String equipmentId;
    private String name;
    private String AnimalCategory;

    public Equipment(String equipmentId,String name,String AnimalCategory){
        this.setEquipmentId(equipmentId);
        this.name=name;
        this.AnimalCategory = AnimalCategory;
    }

    public String getEquipmentId(){
        return equipmentId;
    }

    public String getEquipmentName(){
        return name;
    }

    public void setEquipmentId(String Id){
        this.equipmentId=Id;
    }

    public String getAnimalCategory() {
        return AnimalCategory;
    }

    @Override
    public String toString(){
        return equipmentId + "," + name + "," + AnimalCategory;
    }
}
