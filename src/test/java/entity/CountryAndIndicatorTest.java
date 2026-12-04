package entity;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CountryAndIndicatorTest {

    @Test
    void countryStoresCodeAndName() {
        Country canada = new Country("CAN", "Canada");
        assertEquals("CAN", canada.getCode());
        assertEquals("Canada", canada.getName());
        assertEquals("Canada (CAN)", canada.toString());
    }

    @Test
    void countriesWithSameCodeAreEqual() {
        Country a = new Country("CAN", "Canada");
        Country b = new Country("CAN", "Kanada");
        Country c = new Country("TUR", "Turkiye");
        assertEquals(a, a);
        assertEquals(a, b);
        assertEquals(a.hashCode(), b.hashCode());
        assertNotEquals(a, c);
        assertNotEquals(a, "CAN");
    }

    @Test
    void countryRejectsEmptyValues() {
        assertThrows(IllegalArgumentException.class, () -> new Country(null, "Canada"));
        assertThrows(IllegalArgumentException.class, () -> new Country(" ", "Canada"));
        assertThrows(IllegalArgumentException.class, () -> new Country("CAN", null));
        assertThrows(IllegalArgumentException.class, () -> new Country("CAN", ""));
    }

    @Test
    void indicatorStoresFields() {
        Indicator indicator = new Indicator("SP.DYN.LE00.IN", "Life expectancy", "years");
        assertEquals("SP.DYN.LE00.IN", indicator.getCode());
        assertEquals("Life expectancy", indicator.getName());
        assertEquals("years", indicator.getUnit());
        assertEquals("Life expectancy", indicator.toString());
    }

    @Test
    void indicatorsWithSameCodeAreEqual() {
        Indicator a = new Indicator("X", "A", "u");
        Indicator b = new Indicator("X", "B", "v");
        Indicator c = new Indicator("Y", "A", "u");
        assertEquals(a, a);
        assertEquals(a, b);
        assertEquals(a.hashCode(), b.hashCode());
        assertNotEquals(a, c);
        assertNotEquals(a, "X");
    }

    @Test
    void indicatorRejectsInvalidValues() {
        assertThrows(IllegalArgumentException.class, () -> new Indicator(null, "A", "u"));
        assertThrows(IllegalArgumentException.class, () -> new Indicator("", "A", "u"));
        assertThrows(IllegalArgumentException.class, () -> new Indicator("X", null, "u"));
        assertThrows(IllegalArgumentException.class, () -> new Indicator("X", " ", "u"));
        assertThrows(IllegalArgumentException.class, () -> new Indicator("X", "A", null));
    }

    @Test
    void catalogListsAndFindsIndicators() {
        assertEquals(5, IndicatorCatalog.all().size());
        assertEquals(IndicatorCatalog.LIFE_EXPECTANCY, IndicatorCatalog.findByCode("SP.DYN.LE00.IN").orElseThrow());
        assertTrue(IndicatorCatalog.findByCode("NOT.A.CODE").isEmpty());
        assertTrue(IndicatorCatalog.findByCode(null).isEmpty());
    }

    @Test
    void dataPointStoresYearAndValue() {
        DataPoint point = new DataPoint(2020, 81.5);
        assertEquals(2020, point.getYear());
        assertEquals(81.5, point.getValue());
        assertEquals("2020: 81.5", point.toString());
    }

    @Test
    void dataPointRejectsNonFiniteValues() {
        assertThrows(IllegalArgumentException.class, () -> new DataPoint(2020, Double.NaN));
        assertThrows(IllegalArgumentException.class, () -> new DataPoint(2020, Double.POSITIVE_INFINITY));
    }
}
