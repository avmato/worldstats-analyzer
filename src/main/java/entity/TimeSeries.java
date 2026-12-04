package entity;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * The yearly values of one indicator for one country, sorted by year,
 * together with the summary statistics that can be computed from them.
 */
public class TimeSeries {
    private final Country country;
    private final Indicator indicator;
    private final List<DataPoint> points;

    /**
     * Creates a time series. The points are copied and sorted by year.
     *
     * @param country   the country the values are for
     * @param indicator the indicator the values measure
     * @param points    the yearly values, in any order
     * @throws IllegalArgumentException if any argument is null, or two points share a year
     */
    public TimeSeries(Country country, Indicator indicator, List<DataPoint> points) {
        if (country == null || indicator == null || points == null) {
            throw new IllegalArgumentException("Country, indicator and points must not be null.");
        }
        List<DataPoint> sorted = new ArrayList<>(points);
        Set<Integer> years = new HashSet<>();
        for (DataPoint point : sorted) {
            if (point == null) {
                throw new IllegalArgumentException("Points must not contain null.");
            }
            if (!years.add(point.getYear())) {
                throw new IllegalArgumentException("Duplicate year: " + point.getYear());
            }
        }
        sorted.sort(Comparator.comparingInt(DataPoint::getYear));
        this.country = country;
        this.indicator = indicator;
        this.points = Collections.unmodifiableList(sorted);
    }

    public Country getCountry() {
        return country;
    }

    public Indicator getIndicator() {
        return indicator;
    }

    /**
     * Returns the data points sorted by year.
     *
     * @return an unmodifiable list of data points
     */
    public List<DataPoint> getPoints() {
        return points;
    }

    public int size() {
        return points.size();
    }

    public boolean isEmpty() {
        return points.isEmpty();
    }

    /**
     * Returns the average of the values.
     *
     * @return the mean value
     * @throws IllegalStateException if the series is empty
     */
    public double mean() {
        requireNotEmpty();
        double sum = 0;
        for (DataPoint point : points) {
            sum += point.getValue();
        }
        return sum / points.size();
    }

    /**
     * Returns the middle value (the average of the two middle values when the size is even).
     *
     * @return the median value
     * @throws IllegalStateException if the series is empty
     */
    public double median() {
        requireNotEmpty();
        List<Double> values = new ArrayList<>();
        for (DataPoint point : points) {
            values.add(point.getValue());
        }
        Collections.sort(values);
        int middle = values.size() / 2;
        if (values.size() % 2 == 1) {
            return values.get(middle);
        }
        return (values.get(middle - 1) + values.get(middle)) / 2;
    }

    /**
     * Returns the point with the lowest value (the earliest one if there is a tie).
     *
     * @return the minimum point
     * @throws IllegalStateException if the series is empty
     */
    public DataPoint min() {
        requireNotEmpty();
        DataPoint result = points.get(0);
        for (DataPoint point : points) {
            if (point.getValue() < result.getValue()) {
                result = point;
            }
        }
        return result;
    }

    /**
     * Returns the point with the highest value (the earliest one if there is a tie).
     *
     * @return the maximum point
     * @throws IllegalStateException if the series is empty
     */
    public DataPoint max() {
        requireNotEmpty();
        DataPoint result = points.get(0);
        for (DataPoint point : points) {
            if (point.getValue() > result.getValue()) {
                result = point;
            }
        }
        return result;
    }

    /**
     * Returns whether {@link #averageAnnualGrowthRate()} can be computed: there must be
     * at least two points and the first and last values must both be positive.
     *
     * @return true if the growth rate can be computed
     */
    public boolean hasGrowthRate() {
        return points.size() >= 2
                && first().getValue() > 0
                && last().getValue() > 0;
    }

    /**
     * Returns the compound average annual growth rate between the first and last year,
     * as a fraction (0.05 means 5% per year).
     *
     * @return the average annual growth rate
     * @throws IllegalStateException if {@link #hasGrowthRate()} is false
     */
    public double averageAnnualGrowthRate() {
        if (!hasGrowthRate()) {
            throw new IllegalStateException(
                    "Growth rate needs at least two points with positive first and last values.");
        }
        DataPoint first = first();
        DataPoint last = last();
        int years = last.getYear() - first.getYear();
        return Math.pow(last.getValue() / first.getValue(), 1.0 / years) - 1;
    }

    private DataPoint first() {
        return points.get(0);
    }

    private DataPoint last() {
        return points.get(points.size() - 1);
    }

    private void requireNotEmpty() {
        if (points.isEmpty()) {
            throw new IllegalStateException("The time series has no data points.");
        }
    }
}
