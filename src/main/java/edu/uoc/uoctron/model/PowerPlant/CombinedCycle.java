package edu.uoc.uoctron.model.PowerPlant;

import edu.uoc.uoctron.model.exception.PowerPlantException;

/**
 * This class is the specific structure for the Combined cycle plants
 * @author Josep Serra Vilar
 * @version 1.0
 *
 */

public class CombinedCycle extends Thermal{

    public CombinedCycle(String name, double latitud, double longitud,
                         String city, double maxCapacity, Font fuel,
                         PlantType type) throws PowerPlantException {
        super(name, latitud, longitud, city, maxCapacity, fuel, type);
    }

}