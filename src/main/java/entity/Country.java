package entity;

import java.util.Objects;

/**
 * A country (or economy) that the World Bank publishes data for.
 */
public class Country {
    private final String code;
    private final String name;

    /**
     * Creates a country.
     *
     * @param code the ISO3 country code, for example "CAN"
     * @param name the country's name, for example "Canada"
     * @throws IllegalArgumentException if the code or name is null or blank
     */
    public Country(String code, String name) {
        if (code == null || code.isBlank()) {
            throw new IllegalArgumentException("Country code must not be empty.");
        }
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Country name must not be empty.");
        }
        this.code = code;
        this.name = name;
    }

    public String getCode() {
        return code;
    }

    public String getName() {
        return name;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof Country)) {
            return false;
        }
        return code.equals(((Country) other).code);
    }

    @Override
    public int hashCode() {
        return Objects.hash(code);
    }

    @Override
    public String toString() {
        return name + " (" + code + ")";
    }
}
