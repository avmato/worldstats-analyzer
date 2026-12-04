package entity;

/**
 * The value of an indicator for one country in one year.
 */
public class DataPoint {
    private final int year;
    private final double value;

    /**
     * Creates a data point.
     *
     * @param year  the year the value is for
     * @param value the value of the indicator in that year
     * @throws IllegalArgumentException if the value is NaN or infinite
     */
    public DataPoint(int year, double value) {
        if (Double.isNaN(value) || Double.isInfinite(value)) {
            throw new IllegalArgumentException("Value must be a finite number.");
        }
        this.year = year;
        this.value = value;
    }

    public int getYear() {
        return year;
    }

    public double getValue() {
        return value;
    }

    @Override
    public String toString() {
        return year + ": " + value;
    }
}
