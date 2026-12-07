package model;

public class Equipment {

    private String equipmentId;
    private String name;

    public Equipment(String equipmentId,String name){
        this.setEquipmentId(equipmentId);
        this.name=name;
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

    @Override
    public String toString(){
        return name;
    }
}
