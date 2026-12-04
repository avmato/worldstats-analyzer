package use_case.analyze;

import entity.Indicator;
import entity.TimeSeries;
import use_case.DataAccessException;

/**
 * The data the Analyze Indicator use case needs. Implemented in the data access layer
 * (for example by a class that calls the World Bank API).
 */
public interface AnalyzeDataAccessInterface {

    /**
     * Gets the yearly values of an indicator for a country. Years with no value are left out.
     *
     * @param countryCode the ISO3 code of the country
     * @param indicator   the indicator to get
     * @param startYear   the first year (inclusive)
     * @param endYear     the last year (inclusive)
     * @return the time series, which may be empty
     * @throws DataAccessException if the data cannot be loaded
     */
    TimeSeries getTimeSeries(String countryCode, Indicator indicator, int startYear, int endYear)
            throws DataAccessException;
}
