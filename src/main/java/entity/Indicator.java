package entity;

import java.util.Objects;

/**
 * A World Bank development indicator, such as life expectancy at birth.
 */
public class Indicator {
    private final String code;
    private final String name;
    private final String unit;

    /**
     * Creates an indicator.
     *
     * @param code the World Bank indicator code, for example "SP.DYN.LE00.IN"
     * @param name a readable name, for example "Life expectancy at birth"
     * @param unit the unit of the values, for example "years"
     * @throws IllegalArgumentException if the code or name is null or blank, or the unit is null
     */
    public Indicator(String code, String name, String unit) {
        if (code == null || code.isBlank()) {
            throw new IllegalArgumentException("Indicator code must not be empty.");
        }
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Indicator name must not be empty.");
        }
        if (unit == null) {
            throw new IllegalArgumentException("Indicator unit must not be null.");
        }
        this.code = code;
        this.name = name;
        this.unit = unit;
    }

    public String getCode() {
        return code;
    }

    public String getName() {
        return name;
    }

    public String getUnit() {
        return unit;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof Indicator)) {
            return false;
        }
        return code.equals(((Indicator) other).code);
    }

    @Override
    public int hashCode() {
        return Objects.hash(code);
    }

    @Override
    public String toString() {
        return name;
    }
}
