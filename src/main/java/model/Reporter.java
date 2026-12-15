package model;

public class Reporter {
    private String name;
    private String mobileNumber;

    public Reporter(String name,String mobileNumber){
        this.setMobileNumber(mobileNumber);
        this.setName(name);
    }

    public String getName() {
        return name;
    }

    public String getMobileNumber() {
        return mobileNumber;
    }

    public void setMobileNumber(String mobileNumber) {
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
