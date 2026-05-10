package edu.uoc.uoctron.model.exception;

/**
 * This class manages the different ERRORS our system can handle
 * @author Josep Serra Vilar
 * @version 1.0
 *
 */

public class PowerPlantException extends AppException {

    public static final String ERROR_NAME = "Name cannot be null or blank.";
    public static final String ERROR_LATITUD = "Latitud cannot be less than -90 or more than 90.";
    public static final String ERROR_LONGITUD = "Longitud cannot be less than -180 or more than 180.";
    public static final String ERROR_CITY = "City cannot be null or blank.";
    public static final String ERROR_MAX_CAPACITY_MW = "Maximum capacity cannot be negative.";
    public static final String ERROR_EFICIENCY = "The percentage must be between 0 and 100.";
    public static final String ERROR_FONT = "The fuel cannot be null.";
    public static final String ERROR_TXT = "The .txt has not been found.";
    public static final String ERROR_TYPE = "The type is not correct.";
    public static final String ERROR_IMAGE = "The Image cannot be found.";


    public PowerPlantException(String message) {
        super(message);
    }

}
