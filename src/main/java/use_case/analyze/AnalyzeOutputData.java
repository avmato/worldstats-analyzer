package use_case.analyze;

import entity.DataPoint;
import entity.TimeSeries;

import java.util.ArrayList;
import java.util.List;

/**
 * The output of the Analyze Indicator use case: the data points and their summary statistics.
 * Only plain Java types are used so that outer layers do not depend on entities.
 */
public class AnalyzeOutputData {
    private final String countryCode;
    private final String countryName;
    private final String indicatorCode;
    private final String indicatorName;
    private final String unit;
    private final List<Integer> years;
    private final List<Double> values;
    private final double mean;
    private final double median;
    private final int minYear;
    private final double minValue;
    private final int maxYear;
    private final double maxValue;
    private final Double growthRate;

    /**
     * Creates the output data.
     *
     * @param growthRate the average annual growth rate as a fraction, or null if it cannot be computed
     */
    public AnalyzeOutputData(String countryCode, String countryName,
                             String indicatorCode, String indicatorName, String unit,
                             List<Integer> years, List<Double> values,
                             double mean, double median,
                             int minYear, double minValue,
                             int maxYear, double maxValue,
                             Double growthRate) {
        this.countryCode = countryCode;
        this.countryName = countryName;
        this.indicatorCode = indicatorCode;
        this.indicatorName = indicatorName;
        this.unit = unit;
        this.years = List.copyOf(years);
        this.values = List.copyOf(values);
        this.mean = mean;
        this.median = median;
        this.minYear = minYear;
        this.minValue = minValue;
        this.maxYear = maxYear;
        this.maxValue = maxValue;
        this.growthRate = growthRate;
    }

    /**
     * Builds the output data for a non-empty time series, computing its summary statistics.
     * Used by Analyze Indicator and by Load Analysis (which shows a saved series the same way).
     *
     * @param series a non-empty time series
     * @return the output data
     * @throws IllegalStateException if the series is empty
     */
    public static AnalyzeOutputData from(TimeSeries series) {
        List<Integer> years = new ArrayList<>();
        List<Double> values = new ArrayList<>();
        for (DataPoint point : series.getPoints()) {
            years.add(point.getYear());
            values.add(point.getValue());
        }
        DataPoint min = series.min();
        DataPoint max = series.max();
        Double growthRate = series.hasGrowthRate() ? series.averageAnnualGrowthRate() : null;

        return new AnalyzeOutputData(
                series.getCountry().getCode(),
                series.getCountry().getName(),
                series.getIndicator().getCode(),
                series.getIndicator().getName(),
                series.getIndicator().getUnit(),
                years, values,
                series.mean(), series.median(),
                min.getYear(), min.getValue(),
                max.getYear(), max.getValue(),
                growthRate);
    }

    public String getCountryCode() {
        return countryCode;
    }

    public String getCountryName() {
        return countryName;
    }

    public String getIndicatorCode() {
        return indicatorCode;
    }

    public String getIndicatorName() {
        return indicatorName;
    }

    public String getUnit() {
        return unit;
    }

    public List<Integer> getYears() {
        return years;
    }

    public List<Double> getValues() {
        return values;
    }

    public double getMean() {
        return mean;
    }

    public double getMedian() {
        return median;
    }

    public int getMinYear() {
        return minYear;
    }

    public double getMinValue() {
        return minValue;
    }

    public int getMaxYear() {
        return maxYear;
    }

    public double getMaxValue() {
        return maxValue;
    }

    /**
     * Returns the average annual growth rate as a fraction.
     *
     * @return the growth rate, or null if it could not be computed
     */
    public Double getGrowthRate() {
        return growthRate;
    }
}
