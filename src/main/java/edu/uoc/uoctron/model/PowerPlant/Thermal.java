package edu.uoc.uoctron.model.PowerPlant;
import edu.uoc.uoctron.model.exception.PowerPlantException;
/**
 * This class is the structure for all the Thermal Power Plants
 * @author Josep Serra Vilar
 * @version 1.0
 *
 */

public abstract class Thermal extends PowerPlant{

    private Font fuel;


    public Thermal(String name, double latitud,
                   double longitud, String city,
                   double maxCapacity, Font fuel,
                   PlantType type) throws PowerPlantException {
        super(name, latitud, longitud, city, maxCapacity, type);
        setFuel(fuel);
    }

    public Font getFuel() {
        return fuel;
    }

    public void setFuel(Font fuel) throws PowerPlantException{
        if(fuel == null){
            throw new PowerPlantException(PowerPlantException.ERROR_FONT);
        }
        this.fuel = fuel;
    }

}
