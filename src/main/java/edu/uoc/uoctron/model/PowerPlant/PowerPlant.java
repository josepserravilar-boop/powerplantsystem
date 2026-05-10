package edu.uoc.uoctron.model.PowerPlant;

import edu.uoc.uoctron.model.exception.PowerPlantException;

import javafx.scene.image.Image;


import java.io.IOException;
import java.io.InputStream;
import java.util.Locale;

/**
 * This class is the structure for all the Power Plants
 * @author Josep Serra Vilar
 * @version 1.0
 *
 */
public abstract class PowerPlant implements Cloneable{
    private String name;
    private double latitud;
    private double longitud;
    private String city;
    private double maxCapacity;
    private final PlantType type;
    private final String   imageFile;
    private  Image    icon;

    public PowerPlant(String name, double latitud,
                      double longitud, String city,
                      double maxCapacity, PlantType type) throws PowerPlantException {
        setName(name);
        setLatitud(latitud);
        setLongitud(longitud);
        setCity(city);
        setMaxCapacity(maxCapacity);
        this.type = type;
        this.imageFile = type.getImageFile();

        InputStream image = Thread.currentThread()
                .getContextClassLoader()
                .getResourceAsStream("images/icons/" + imageFile);
        //InputStream image = PowerPlant.class.getResourceAsStream("/images/icons/" + imageFile);
        if (image == null) {
            throw new PowerPlantException(PowerPlantException.ERROR_IMAGE);
        }
        this.icon = new Image(image);

    }

    public String getName() {
        return name;
    }

    public void setName(String name) throws PowerPlantException{
        if(name == null || name.trim().isEmpty()){
            throw new PowerPlantException(PowerPlantException.ERROR_NAME);
        }
        this.name = name;
    }

    public double getLatitud() {
        return latitud;
    }

    public void setLatitud(double latitud) throws PowerPlantException{
        if(latitud > 90 || latitud < -90){
            throw new PowerPlantException(PowerPlantException.ERROR_LATITUD);
        }
        this.latitud = latitud;
    }

    public double getLongitud() {
        return longitud;
    }

    public void setLongitud(double longitud) throws PowerPlantException{
        if(longitud > 180 || longitud < -180){
            throw new PowerPlantException(PowerPlantException.ERROR_LONGITUD);
        }
        this.longitud = longitud;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) throws PowerPlantException{
        if(city ==null || city.trim().isEmpty()){
            throw new PowerPlantException(PowerPlantException.ERROR_CITY);
        }
        this.city = city;
    }

    public double getMaxCapacity() {
        return maxCapacity;
    }

    public void setMaxCapacity(double maxCapacity) throws PowerPlantException{
        if(maxCapacity<0.0){
            throw new PowerPlantException(PowerPlantException.ERROR_MAX_CAPACITY_MW);
        }
        this.maxCapacity = maxCapacity;
    }

    public PlantType getType() {
        return type;
    }




    @Override
    public String toString() {
        return "{" +
                "\"name\":" + name +
                ", \"latitude\":" + String.format(Locale.US,"%.2f", latitud) +
                ", \"longitude\":" + String.format(Locale.US,"%.2f", longitud) +
                ", \"city\":" + city +
                ", \"maxCapacityMW\":" + String.format(Locale.US,"%.2f", maxCapacity) +
                ", \"type\":" + type.getType() +
                ", \"icon\":" + imageFile +
                "}";

    }

}