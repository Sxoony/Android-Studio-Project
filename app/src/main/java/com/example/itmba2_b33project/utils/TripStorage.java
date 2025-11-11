package com.example.itmba2_b33project.utils;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;

import com.example.itmba2_b33project.TripPlanning;
import com.google.gson.Gson;
import com.example.itmba2_b33project.models.Trip;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class TripStorage {


        private static final String PREFS_NAME = "TripData";
        private static final String KEY_TRIPS = "trips";

        // Save a new trip
        public static void saveTrip(Context context, Trip trip) {
            SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
            SharedPreferences.Editor editor = prefs.edit();

            // Load existing trips
            Set<String> tripsSet = prefs.getStringSet(KEY_TRIPS, new HashSet<>());

            // Convert the new trip to JSON
            Gson gson = new Gson();

            String tripJson = gson.toJson(trip);

            tripsSet.add(tripJson); // add new trip
            editor.putStringSet(KEY_TRIPS, tripsSet);
            editor.apply();
        }

        // Load all trips
        public static List<Trip> loadTrips(Context context) {
            SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
            Set<String> tripsSet = prefs.getStringSet(KEY_TRIPS, new HashSet<>());

            List<Trip> tripList = new ArrayList<>();
            Gson gson = new Gson();
            for (String tripJson : tripsSet) {
                try {
                    Trip trip = gson.fromJson(tripJson, Trip.class);
                    if (trip != null) tripList.add(trip);
                } catch (Exception e) {
                    e.printStackTrace(); // skip bad JSON
                }
            }
            return tripList;
        }


    // Get number of trips
    public static int getTripCount(Context context) {
        List<Trip> trips = loadTrips(context);
        Log.d("TripStorage", "Trip count: " + trips.size());
        return trips.size();
    }}


