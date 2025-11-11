package com.example.itmba2_b33project.models;

import java.util.Calendar;
import java.util.List;

public class Trip {
    private String destination;

    private List<String> activities;
    private double extraExpenses;

    // Constructor
    public Trip(String destination, List<String> activities, double extraExpenses) {
        this.destination = destination;

        this.activities = activities;
        this.extraExpenses = extraExpenses;
    }

    //  Getters
    public String getDestination() {
        return destination;
    }

    // Return as Calendar (for UI use)




    // Return raw long (for persistence/logic)


    public List<String> getActivities() {
        return activities;
    }

    public double getExtraExpenses() {
        return extraExpenses;
    }

    //  Calculate duration in days


    //  Calculate total cost
    public double getTotalCost() {


        double total = 15000+
                 extraExpenses;
        for (int i =0; i<activities.size(); i++) {
            switch (activities.get(i).toLowerCase()) {
                case "hiking":
                    total += 400; break;
                case "skiing":
                    total += 1000; break;
                case "camping":
                    total += 200;break;
                case "dining":
                    total += 1000;
                case "entertainment":
                    total += 800;break;
                case "swimming":
                    total += 50;break;
                default:break;
            }
        }
        return total;
    }


}
