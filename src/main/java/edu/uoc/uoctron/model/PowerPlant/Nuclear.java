package edu.uoc.uoctron.model.PowerPlant;
import edu.uoc.uoctron.model.exception.PowerPlantException;

/**
 * This class is the specific structure for the Nuclear plants
 * @author Josep Serra Vilar
 * @version 1.0
 *
 */
public class Nuclear extends PowerPlant{


    public Nuclear(String name, double latitud,
                   double longitud, String city,
                   double maxCapacity, PlantType type) throws PowerPlantException {
        super(name, latitud, longitud, city, maxCapacity, type);
    }

}
