package edu.uoc.uoctron.model.PowerPlant;
import edu.uoc.uoctron.model.exception.PowerPlantException;

/**
 * This class is the specific structure for the Benzin plants
 * @author Josep Serra Vilar
 * @version 1.0
 *
 */

public class Benzin extends Thermal{

    public Benzin(String name, double latitud, double longitud,
                  String city, double maxCapacity, Font fuel,
                  PlantType type) throws PowerPlantException {
        super(name, latitud, longitud, city, maxCapacity, fuel, type);
    }

}
