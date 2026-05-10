package edu.uoc.uoctron.model.PowerPlant;

import java.time.Duration;
import java.time.LocalTime;
/**
 * This enumerator has all the static atributes each power plant has
 * @author Josep Serra Vilar
 * @version 1.0
 *
 */

public enum PlantType {

    BIOMASS("Biomass", LocalTime.of(0,0), LocalTime.of(23,59), Duration.ofHours(3), 0.5, "biomass.png"),
    COAL("Coal", LocalTime.of(0,0),  LocalTime.of(23,59), Duration.ofHours(8),  0.9, "coal.png"),
    COMBINED_CYCLE("Combined cycle", LocalTime.of(0,0),  LocalTime.of(23,59), Duration.ofHours(2),  0.7, "combined_cycle.png"),
    FUEL_GAS("Fuel gas",LocalTime.of(0,0),  LocalTime.of(23,59), Duration.ofHours(4),  0.6, "fuel_gas.png"),
    GEOTHERMAL("Geothermal",LocalTime.of(0,0),  LocalTime.of(23,59), Duration.ofHours(1),  0.7, "geothermal.png"),
    HYDRO("Hydroelectric",LocalTime.of(0,0),  LocalTime.of(23,59), Duration.ofMinutes(3),0.8, "hydro.png"),
    NUCLEAR("Nuclear",LocalTime.of(0,0),  LocalTime.of(23,59), Duration.ofHours(24),  1.0, "nuclear.png"),
    SOLAR("Solar",LocalTime.of(7,0),  LocalTime.of(18,59), Duration.ofMinutes(6),0.1, "solar.png"),
    WIND("Wind",LocalTime.of(0,0),  LocalTime.of(23,59), Duration.ofMinutes(6),0.2, "wind.png");

    private final String type;
    private final LocalTime availableFrom;
    private final LocalTime availableTo;
    private final Duration  restartTime;
    private final double    stability;
    private final String    imageFile;

    PlantType(String type,LocalTime availableFrom, LocalTime availableTo,
              Duration restartTime, double stability, String imageFile) {
        this.type = type;
        this.availableFrom = availableFrom;
        this.availableTo = availableTo;
        this.restartTime = restartTime;
        this.stability = stability;
        this.imageFile = imageFile;
    }

    public String getType() {
        return type;
    }

    public LocalTime getAvailableFrom() {
        return availableFrom;
    }

    public LocalTime getAvailableTo() {
        return availableTo;
    }

    public Duration getRestartTime() {
        return restartTime;
    }

    public double getStability() {
        return stability;
    }

    public String getImageFile() {
        return imageFile;
    }
}
