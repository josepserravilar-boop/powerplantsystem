package edu.uoc.uoctron.model.system;

import edu.uoc.uoctron.model.PowerPlant.Font;
import edu.uoc.uoctron.model.PowerPlant.PlantType;
import edu.uoc.uoctron.model.PowerPlant.PowerPlant;
import edu.uoc.uoctron.model.PowerPlant.Renewable;
import edu.uoc.uoctron.model.PowerPlant.Thermal;
import edu.uoc.uoctron.model.exception.PowerPlantException;
import javafx.beans.property.ListProperty;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * This class is the system which implements the logic and simulates the Blackout
 * @author Josep Serra Vilar
 * @version 1.0
 * Qualsevol dubte, pdeu contactar-me a: jserravilar4@uoc.edu
 */

public class PowerPlantSystem {

    private final List<PowerPlant> plants;
    private final DemandForecast forecast;
    private final List<JSONObject> results = new ArrayList<>();


    public PowerPlantSystem(List<PowerPlant> plants,
                            DemandForecast forecast) throws PowerPlantException {
        this.plants = plants;
        this.forecast = forecast;
    }

    /**
     * This method filters the list and gets only the renewable plants
     * @param plants is a List of power plants
     *
     */
    public List<PowerPlant> getReneweables(List<PowerPlant> plants) {
        List<PowerPlant> renewablesPlants = new ArrayList<>();
        for (PowerPlant renewable : plants) {
            if (renewable instanceof Renewable) {
                renewablesPlants.add(renewable);
            }
        }

        return renewablesPlants;
    }
    /**
     * This method filters the list and gets only the thermal plants
     * @param plants is a List of power plants
     *
     */
    public List<PowerPlant> getThermal(List<PowerPlant> plants) {
        List<PowerPlant> thermalPlants = new ArrayList<>();
        for (PowerPlant thermal : plants) {
            if (thermal instanceof Thermal) {
                thermalPlants.add(thermal);
            }
        }

        return thermalPlants;
    }
    /**
     * This method filters the list and gets only the nuclear plants
     * @param plants is a List of power plants
     *
     */
    public List<PowerPlant> getNuclear(List<PowerPlant> plants) {
        List<PowerPlant> nuclearPlants = plants.stream()
                .filter(p -> p.getType() == PlantType.NUCLEAR)
                .sorted(Comparator.comparingDouble((PowerPlant p) ->
                        p.getType().getStability()).reversed())
                .collect(Collectors.toList());


        return nuclearPlants;
    }
    /**
     * This method filters the list and gets only the plants with the worst stability
     * @param plants is a List of power plants
     *
     */
    public List<PowerPlant> getWorstStability(List<PowerPlant> plants) {
        double minStab = plants.stream()
                .mapToDouble(p -> p.getType().getStability())
                .min()
                .orElse(Double.MAX_VALUE);
        return plants.stream()
                .filter(p -> p.getType().getStability() == minStab)
                .collect(Collectors.toList());
    }

    /**
     * This method returns the sum of the maxmimum MW all the plants in the list can make
     * @param plants is a List of power plants
     *
     */
    public double sumCapacityMW(List<PowerPlant> plants) {
        double total = 0.0;
        for (int i = 0; i < plants.size(); i++) {
            total += plants.get(i).getMaxCapacity();
        }
        return total;
    }

    /**
     * This method adds the nuclear plants to another list
     * @param plants is a List of power plants
     * @param renewables is a List of power plants
     */
    public List<PowerPlant> listNuclears(List<PowerPlant> plants,
                                         List<PowerPlant> renewables) {

        List<PowerPlant> nuclearList = new ArrayList<>(renewables);
        for (PowerPlant p : plants) {
            if (p.getType() == PlantType.NUCLEAR) {
                nuclearList.add(p);
            }
        }
        return nuclearList;
    }
    /**
     * This method removes the solar plants from the list
     * @param plants is a List of power plants
     *
     */
    public void removeSolar(List<PowerPlant> plants) {
        plants.removeIf(p -> p.getType() == PlantType.SOLAR);
    }

    /**
     * This method checks if we are between 8.00 am and 17.59 pm
     *
     */
    private boolean isPeakHour(LocalTime time) {
        return !time.isBefore(LocalTime.of(7, 0))
                && !time.isAfter(LocalTime.of(18, 59));
    }

    public List<JSONObject> getResults() {
        return results;
    }
    /**
     * This method sorts the List by prority. First, we add the renewables by stability,
     * then nuclears and finally the thermics with the same order as in the document plants.txt
     * @param plants is a List of power plants
     *
     */
    public List<PowerPlant> sortByPriority(List<PowerPlant> plants) {

        List<PowerPlant> renew = plants.stream()
                .filter(p -> p instanceof Renewable)
                .sorted(Comparator.comparingDouble((PowerPlant p) ->
                        p.getType().getStability()).reversed())
                .collect(Collectors.toList());

        List<PowerPlant> nuc = plants.stream()
                .filter(p -> p.getType() == PlantType.NUCLEAR)
                .sorted(Comparator.comparingDouble((PowerPlant p) ->
                        p.getType().getStability()).reversed())
                .collect(Collectors.toList());


        List<PowerPlant> therm = plants.stream()
                .filter(p -> {
                    PlantType t = p.getType();
                    return t != PlantType.NUCLEAR && !(p instanceof Renewable);
                })
                .sorted(Comparator.comparingInt(p -> {
                    switch (p.getType()) {
                        case COMBINED_CYCLE: return 0;
                        case COAL:           return 1;
                        case BIOMASS:       return 2;
                        case FUEL_GAS:        return 3;
                        default:             return Integer.MAX_VALUE;
                    }
                }))
                .collect(Collectors.toList());

        List<PowerPlant> sorted = new ArrayList<>(renew.size() + nuc.size() + therm.size());
        sorted.addAll(renew);
        sorted.addAll(nuc);
        sorted.addAll(therm);
        return sorted;
    }
    /**
     * This returns the weighted average stability from a list of plants
     * @param plants is a List of power plants
     * @param demand is the amount of MW generated
     */
    private double weightedAverageStability(List<PowerPlant> plants, double demand) {
        double remaining = demand;
        double totalGen  = 0.0;
        double stabSum   = 0.0;

        for (PowerPlant p : plants) {
            if (remaining <= 0) break;
            double give = Math.min(p.getMaxCapacity(), remaining);
            remaining -= give;
            totalGen += give;
            stabSum  += p.getType().getStability() * give;
        }
        return totalGen > 0 ? (stabSum / totalGen) : 0.0;
    }
    /**
     * This method adds the oinformation to a Map
     * @param plants is a List of power plants
     * @param remaining is the amount of MW we still have to generate
     */
    private double distributeLoad(List<PowerPlant> plants, double remaining, Map<String, Double> byType) {
        for (PowerPlant p : plants) {
            if (remaining <= 0) break;
            double give = Math.min(p.getMaxCapacity(), remaining);
            remaining -= give;
            byType.merge(p.getType().getType(), give, Double::sum);
        }
        return remaining;
    }
    /**
     * This method simulates a Blackout. First it checks if the restart time of the plants have passed and, if so, we add them to the list.
     * Then, we check if its peak hour and if so, we delete solar plants from the list.
     * Afterwards, we check how many plants we need to supply the demand, if the generated MW is bigger, we calculate how much MW the least priority plant has to do.
     * We check the stability, if its under 70% we delete the renewable plants with the lowest stability in order.
     * Finally, we creat a Map and return the results in a JSONObject.
     *
     */
    public void simulate() throws PowerPlantException {
        results.clear();
        List<PowerPlant> globallySorted = sortByPriority(plants);
        List<ForecastEntry> demandForecast = forecast.getAllEntries();
        int dayMinutes = demandForecast.size();
        int totalMinutes = dayMinutes + 12 * 60;
        //We iterate through all 36 hours
        for (int minuteIndex = 0; minuteIndex < totalMinutes; minuteIndex++) {
            ForecastEntry entry = demandForecast.get(minuteIndex % dayMinutes);
            LocalTime time = entry.getTime();
            double demand = entry.getDemand();
            //The list is created taking into account the restart time
            List<PowerPlant> available = new ArrayList<>();
            for (PowerPlant p : globallySorted) {
                if (p.getType().getRestartTime().toMinutes() < minuteIndex) {
                    available.add(p);
                }
            }

            sortByPriority(available); //we sort the list by priority, not stability

            if (!isPeakHour(time)) {
                removeSolar(available);
            } //we remove solar plants if we aren't between peak hour

            List<PowerPlant> selection = getReneweables(available);
            if (sumCapacityMW(selection) < demand) {
                selection = listNuclears(available, selection);
                if (sumCapacityMW(selection) < demand) {
                    selection = available;
                }
            }

            //We create a map so we don't change the values of plants.txt
            List<PowerPlant> copiaList = new ArrayList<>(selection);
            Map<PowerPlant, Double> allocated = new HashMap<>();
            for (PowerPlant p : copiaList) {
                allocated.put(p, p.getMaxCapacity());
            }
            double generated = 0.0;
            for (double v : allocated.values()) {
                generated += v;
            }
            //We check if the generated amount exceeds the demand, if so, we try to delete a whole powerplant.
            //If the powerplant max MW exceeds we readjust its MW
            while (generated > demand && !copiaList.isEmpty()) {
                PowerPlant lastPlant = copiaList.get(copiaList.size() - 1);
                double mwAlloc = allocated.get(lastPlant);
                double sobra = generated - demand;
                if (mwAlloc <= sobra) {
                    allocated.remove(lastPlant);
                    copiaList.remove(copiaList.size() - 1);
                    generated -= mwAlloc;
                } else {
                    double newCap = mwAlloc - sobra;
                    allocated.put(lastPlant, newCap);
                    generated -= sobra;
                }
            }


            double average = weightedAverageStability(copiaList, generated);
            //If the average is less than 70% we remove the renewable plants until its above it
            while (average < 0.7 && !copiaList.isEmpty()) {
                // get renewables, if not empty we continue
                List<PowerPlant> renews = getReneweables(copiaList);
                if (renews.isEmpty()) {
                    break;
                }

                //we get the worst plant
                PowerPlant worst = getWorstStability(renews).get(0);

                // we remove it and recalculate the generated MW. Afterwards, we get the new average
                double cap = worst.getMaxCapacity();
                copiaList.remove(worst);
                generated -= cap;

                average = weightedAverageStability(copiaList, generated);
            }



            Map<String, Double> byType = new LinkedHashMap<>();
            double remaining = demand;

            List<PowerPlant> onlyRenew = getReneweables(copiaList);
            remaining = distributeLoad(onlyRenew, remaining, byType);
            List<PowerPlant> onlyNuc = getNuclear(available); //Com que si a l'eliminar renovables s'ha de suplir amb nuclears,
            // tornem a agafar-les de la llista available (dit a l'anunci Suport Pràctoica)

            if (remaining > 0) {
                for (PowerPlant p : onlyNuc) {
                    if (remaining <= 0) break;
                    double cap = p.getMaxCapacity();
                    double give = Math.min(cap, remaining);
                    remaining -= give;
                    byType.merge(p.getType().getType(), give, Double::sum);
                    generated += give;
                }
            }
            List<PowerPlant> onlyTherm = getThermal(copiaList);
            if (remaining > 0 ) {
                for (PowerPlant p : onlyTherm) {
                    if (remaining <= 0) break;
                    double mwAlloc = allocated.get(p);
                    double give = Math.min(mwAlloc, remaining);
                    remaining -= give;
                    byType.merge(p.getType().getType(), give, Double::sum);
                }
            }
            generated = demand - remaining;
            average = weightedAverageStability(copiaList, generated);
                // we create the JSONObject
            JSONObject minuteObj = new JSONObject()
                    .put("time", time.toString())
                    .put("expectedDemandMW", demand)
                    .put("generatedMW", generated)
                    .put("averageStability", average)
                    .put("generatedByTypeMW", new JSONObject(byType));
            results.add(minuteObj);
        }

    }


}

