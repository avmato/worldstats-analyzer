package use_case.analyze;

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
