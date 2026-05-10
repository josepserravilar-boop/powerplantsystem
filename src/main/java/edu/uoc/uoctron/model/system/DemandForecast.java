package edu.uoc.uoctron.model.system;

import edu.uoc.uoctron.model.exception.PowerPlantException;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.time.DateTimeException;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * This class creats the list of the Forecast entries
 * @author Josep Serra Vilar
 * @version 1.0
 *
 */

public class DemandForecast {

    private final List <ForecastEntry> demand;
    private DemandForecast(List<ForecastEntry> entries) {

        this.demand = Collections.unmodifiableList(entries);
    }

    public static DemandForecast loadList() throws PowerPlantException {
        List<ForecastEntry> demandList = new ArrayList<>();
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("HH:mm");
        try (InputStream data = DemandForecast.class.getClassLoader()
                .getResourceAsStream("data/demand_forecast.txt");
             BufferedReader reader = new BufferedReader(new InputStreamReader(data))) {

            if (data == null) {
                throw new PowerPlantException(PowerPlantException.ERROR_TXT);
            }

            String line;
            while ((line = reader.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty() || line.startsWith("#")) {
                    continue;
                }

                String[] parts = line.split(",", 2);
                if (parts.length < 2) {
                    throw new PowerPlantException(PowerPlantException.ERROR_TXT);
                }

                LocalTime time = LocalTime.parse(parts[0], fmt);
                double demandValue = Integer.parseInt(parts[1]);

                demandList.add(new ForecastEntry(time, demandValue));
            }

        } catch (IOException e) {
            throw new PowerPlantException(PowerPlantException.ERROR_TXT);
        }

        return new DemandForecast(demandList);
    }
    public List<ForecastEntry> getAllEntries() {
        return demand;
    }
    public double getDemandAt(LocalTime time) {
        return demand.stream()
                .filter(e -> e.getTime().equals(time))
                .mapToDouble(ForecastEntry::getDemand)
                .findFirst()
                .orElse(0);
    }


}