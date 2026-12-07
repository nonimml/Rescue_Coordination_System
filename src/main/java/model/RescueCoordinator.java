package model;

import service.IncidentManager;

public class RescueCoordinator {
    private String coordinatorId;
    private String name;
    private IncidentManager manager;

    public RescueCoordinator(String coordinatorId,String name,IncidentManager manager){
        this.coordinatorId = coordinatorId;
        this.name = name;
        this.manager = manager;
    }

    public String getCoordinatorId() {
        return coordinatorId;
    }

    public String getName() {
        return name;
    }
//     public String genarateReport(){
//        return ;
//     }
}
