package service;

import enums.AnimalCondition;
import enums.PriorityLevel;
import model.RescueIncident;

public class PriorityCalculator {

    public int calculatePriority(RescueIncident incident) {

        if (incident == null) {
            throw new IllegalArgumentException("Invalid incident");
        }

        int score = 0;


        //score += assessCondition(incident.getCondition());
        score += assessDanger(incident.isImmediateDanger());
        score += assessAnimalCount(incident.getAnimalCount());
        return score;
    }

    public PriorityLevel classifyPriority(int score) {

        if (score < 0) {
            throw new IllegalArgumentException("Invalid priority score");
        }

        if (score >= 9) {
            return PriorityLevel.CRITICAL;
        } else if (score >= 6) {
            return PriorityLevel.HIGH;
        } else if (score >= 3) {
            return PriorityLevel.MEDIUM;
        } else {
            return PriorityLevel.LOW;
        }
    }

    private int assessCondition(AnimalCondition condition) {

        if (condition == null) {
            throw new IllegalArgumentException("Invalid animal condition");
        }

        switch (condition) {
            case INJURED:
                return 4;

            case TRAPPED:
                return 3;

            case ABANDONED:
                return 2;

            case DISPLACED:
                return 1;

            default:
                throw new IllegalArgumentException("Unknown condition");
        }
    }

    private int assessDanger(boolean danger) {

        if (danger) {
            return 5;
        }

        return 0;
    }

    private int assessAnimalCount(int count) {

        if (count <= 0) {
            throw new IllegalArgumentException("Invalid animal count");
        }

        if (count >= 5) {
            return 3;
        } else if (count >= 2) {
            return 2;
        } else {
            return 1;
        }
    }
}
