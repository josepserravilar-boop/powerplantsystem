package edu.uoc.uoctron.model.system;

import java.time.LocalTime;
/**
 * This class gets the primitive types oh the demand forecast
 * @author Josep Serra Vilar
 * @version 1.0
 *
 */

public class ForecastEntry {

    private final LocalTime time;
    private final double demand;

    public ForecastEntry(LocalTime time, double demand) {
        this.time   = time;
        this.demand = demand;
    }

    public LocalTime getTime() {
        return time;
    }

    public double getDemand() {
        return demand;
    }

}
