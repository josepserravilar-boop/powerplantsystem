package edu.uoc.uoctron.model.PowerPlant;

/**
 * This enumerator contains the fuel that the thermic plants need
 * @author Josep Serra Vilar
 * @version 1.0
 *
 */
public enum Font {
    COAL("Carbó"),
    GAS("Gas Natural"),
    BENZINE("Gasolina"),
    BIOMASS("Biomassa");

    private final String name;

    Font(String name){
        this.name = name;
    }

    public String getName() {
        return name;
    }

}