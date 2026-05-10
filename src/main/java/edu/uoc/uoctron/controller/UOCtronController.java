package edu.uoc.uoctron.controller;

import edu.uoc.uoctron.model.PowerPlant.*;
import edu.uoc.uoctron.model.exception.PowerPlantException;
import edu.uoc.uoctron.model.system.DemandForecast;
import edu.uoc.uoctron.model.system.ForecastEntry;
import edu.uoc.uoctron.*;

import edu.uoc.uoctron.model.system.PowerPlantSystem;
import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.LinkedList;
import java.util.List;

public class UOCtronController {

    private final List<PowerPlant> plants;
    private final List<ForecastEntry> minuteDemand;
    private final List<JSONObject> results;

    public UOCtronController(String plantsFile, String demandFile) {
        this.plants       = new LinkedList<>();
        this.minuteDemand = new LinkedList<>();
        this.results      = new LinkedList<>();

        loadPlants(plantsFile);
        loadMinuteDemand(demandFile);
    }

    /**
     * Load the plants from a file.
     * @param filename The name of the file to load the plants from.
     */
    private void loadPlants(String filename) {
        try (InputStream is = getClass().getResourceAsStream("/data/" + filename)) {
            assert is != null;
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(is))) {

                String line;
                while ((line = reader.readLine()) != null) {
                    // Skip comments or empty lines
                    if (line.startsWith("#") || line.trim().isEmpty()) {
                        continue;
                    }

                    // Split the values
                    int columns = 6;
                    String[] parts = line.split(",", columns);
                    if (parts.length < columns) {
                        continue; // Skip malformed lines
                    }

                    String type = parts[0].trim();
                    String name = parts[1].trim();
                    double latitude = Double.parseDouble(parts[2].trim());
                    double longitude = Double.parseDouble(parts[3].trim());
                    String city = parts[4].trim();
                    double maxCapacityMW = Double.parseDouble(parts[5].trim());
                    double efficiency = 1.0;

                    addPlant(type, name, latitude, longitude, city, maxCapacityMW, efficiency);
                }
            }
        } catch (Exception e) {
            System.err.println("Error reading file: " + e.getMessage());
        }
    }

    /**
     * Load the minute demand from a file.
     * @param filename The name of the file to load the minute demand from.
     */
    private void loadMinuteDemand(String filename) {
        try (InputStream is = getClass().getResourceAsStream("/data/" + filename)) {
            assert is != null;
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(is))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    if (line.startsWith("#") || line.trim().isEmpty()) continue;

                    String[] parts = line.split(",", 2);
                    if (parts.length != 2) continue;

                    LocalTime time = LocalTime.parse(parts[0].trim());
                    double demand = Double.parseDouble(parts[1].trim());

                    addMinuteDemand(time, demand);
                }
            }
        } catch (Exception e) {
            System.err.println("Error reading demand forecast file: " + e.getMessage());
        }
    }

    /**
     * Add a new power plant to the system.
     * @param type Type of the plant (e.g., "NUCLEAR", "HYDRO", etc.)
     * @param name Name of the plant
     * @param latitude Latitude of the plant
     * @param longitude Longitude of the plant
     * @param city City where the plant is located
     * @param maxCapacityMW Maximum generation capacity of the plant in MW
     * @param efficiency Efficiency of the plant (0.0 to 1.0)
     */
    private void addPlant(String type, String name, double latitude, double longitude, String city, double maxCapacityMW, double efficiency) throws PowerPlantException {
        PlantType plantType;
        try {
            plantType = PlantType.valueOf(type.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new PowerPlantException(PowerPlantException.ERROR_TYPE);
        }


        PowerPlant plant;
        switch (plantType) {
            case NUCLEAR:
                plant = new Nuclear(name, latitude, longitude, city, maxCapacityMW, plantType);
                break;
            case HYDRO:
                plant = new Hidroelectric(name, latitude, longitude, city, maxCapacityMW, efficiency, plantType);
                break;
            case GEOTHERMAL:
                plant = new Geothermic(name, latitude, longitude, city, maxCapacityMW, efficiency, plantType);
                break;
            case WIND:
                plant = new Wind(name, latitude, longitude, city, maxCapacityMW, efficiency, plantType);
                break;
            case SOLAR:
                plant = new Solar(name, latitude, longitude, city, maxCapacityMW, efficiency, plantType);
                break;
            case COAL:
                plant = new Carbon(name, latitude, longitude, city, maxCapacityMW, Font.COAL, plantType);
                break;
            case COMBINED_CYCLE:
                plant = new CombinedCycle(name, latitude, longitude, city, maxCapacityMW, Font.GAS, plantType);
                break;
            case FUEL_GAS:
                plant = new Benzin(name, latitude, longitude, city, maxCapacityMW, Font.GAS, plantType);
                break;
            case BIOMASS:
                plant = new Biomass(name, latitude, longitude, city, maxCapacityMW, Font.BIOMASS, plantType);
                break;
            default:
                throw new PowerPlantException(PowerPlantException.ERROR_TYPE);
        }


        plants.add(plant);
    }

    /**
     * Add a new minute demand to the system.
     * @param time The time of the demand
     * @param demand The demand value
     */
    private void addMinuteDemand(LocalTime time, double demand) {
        minuteDemand.add(new ForecastEntry(time, demand));
    }

    /**
     * Get the power plants in the system.
     * @return An array of power plants
     */
    public Object[] getPowerPlants() {
        return plants.toArray();
    }

    /**
     * Simulate a blackout according to the given start time.
     * @param blackoutStart The start time of the blackout
     */
    public void runBlackoutSimulation(LocalDateTime blackoutStart) {
        results.clear();
        try{
            addMinuteDemand(blackoutStart.toLocalTime(), 0.0);
            DemandForecast df = DemandForecast.loadList();

            PowerPlantSystem system = new PowerPlantSystem(plants, df);

            system.simulate();
            results.addAll(system.getResults());
        } catch (PowerPlantException e) {
            results.clear();
        }
    }

    /**
     * Return the simulation results in JSON format.
     */
    public JSONArray getSimulationResults() {
        JSONArray arr = new JSONArray();
        for (JSONObject o : results) {
            arr.put(o);
        }
        return arr;
    }

}
