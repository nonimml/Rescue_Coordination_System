package model;

public class Reporter {
    private String name;
    private int mobileNumber;

    public Reporter(String name,int mobileNumber){
        this.setMobileNumber(mobileNumber);
        this.setName(name);
    }

    public String getName() {
        return name;
    }

    public int getMobileNumber() {
        return mobileNumber;
    }

    public void setMobileNumber(int mobileNumber) {
        this.mobileNumber = mobileNumber;
    }

    public void setName(String name) {
        this.name = name;
    }

    @Override
    public String toString(){
        return name +" : "+ mobileNumber;
    }
}
