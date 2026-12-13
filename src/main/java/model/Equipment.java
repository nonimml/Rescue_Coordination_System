package model;

public class Equipment {

    private String equipmentId;
    private String name;
    private String AnimalCategory;
    private String type;

    public Equipment(String equipmentId,String name,String AnimalCategory,String type){
        this.setEquipmentId(equipmentId);
        this.name=name;
        this.AnimalCategory = AnimalCategory;
        this.type = type;
    }

    public String getEquipmentId(){
        return equipmentId;
    }

    public String getEquipmentName(){
        return name;
    }

    public String getType() {
        return type;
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
