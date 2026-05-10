package edu.uoc.uoctron.model.PowerPlant;

import edu.uoc.uoctron.model.exception.PowerPlantException;

/**
 * This class is the specific structure for the Hidroelectric plants
 * @author Josep Serra Vilar
 * @version 1.0
 *
 */
public class Hidroelectric extends Renewable{

    public Hidroelectric(String name, double latitud, double longitud,
                         String city, double maxCapacity, double eficiency,
                         PlantType type) throws PowerPlantException {
        super(name, latitud, longitud, city, maxCapacity, eficiency, type);
    }
}
