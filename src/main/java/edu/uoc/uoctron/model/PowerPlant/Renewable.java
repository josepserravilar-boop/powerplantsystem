package edu.uoc.uoctron.model.PowerPlant;
import edu.uoc.uoctron.model.exception.PowerPlantException;
/**
 * This class is the structure for all the renewable Power Plants
 * @author Josep Serra Vilar
 * @version 1.0
 *
 */

public abstract class Renewable extends PowerPlant{

    private double eficiency = 1.0;

    public Renewable(String name, double latitud, double longitud,
                     String city, double maxCapacity, double eficiency,
                     PlantType type) throws PowerPlantException {
        super(name, latitud, longitud, city, maxCapacity, type);
        setEficiency(eficiency);
    }

    public double getEficiency() {
        return eficiency;
    }

    public void setEficiency(double eficiency) throws PowerPlantException{

        if(eficiency < 0.0 || eficiency > 1.0){
            throw new PowerPlantException(PowerPlantException.ERROR_EFICIENCY);
        }
        this.eficiency = eficiency;
    }

}
