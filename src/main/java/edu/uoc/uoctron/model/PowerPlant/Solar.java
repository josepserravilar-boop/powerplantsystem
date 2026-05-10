package edu.uoc.uoctron.model.PowerPlant;

import edu.uoc.uoctron.model.exception.PowerPlantException;
/**
 * This class is the specific structure for the Solar plants
 * @author Josep Serra Vilar
 * @version 1.0
 *
 */

public class Solar extends Renewable{
    private static final String ICON = "solar.png";

    public Solar(String name, double latitud, double longitud, String city,
                 double maxCapacity, double eficiency,
                 PlantType type) throws PowerPlantException {
        super(name, latitud, longitud, city, maxCapacity, eficiency, type);
    }
}
