package data_access;

import entity.Country;
import entity.IndicatorCatalog;
import entity.TimeSeries;
import org.junit.jupiter.api.Test;
import use_case.DataAccessException;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests the parsing of World Bank API responses without calling the network.
 */
class WorldBankDataAccessObjectTest {

    @Test
    void parsesIndicatorResponseAndSkipsNullValues() throws DataAccessException {
        String json = "[{\"page\":1,\"pages\":1,\"per_page\":50,\"total\":3},["
                + "{\"indicator\":{\"id\":\"SP.DYN.LE00.IN\"},\"country\":{\"id\":\"CA\",\"value\":\"Canada\"},"
                + "\"countryiso3code\":\"CAN\",\"date\":\"2021\",\"value\":null},"
                + "{\"indicator\":{\"id\":\"SP.DYN.LE00.IN\"},\"country\":{\"id\":\"CA\",\"value\":\"Canada\"},"
                + "\"countryiso3code\":\"CAN\",\"date\":\"2020\",\"value\":81.7},"
                + "{\"indicator\":{\"id\":\"SP.DYN.LE00.IN\"},\"country\":{\"id\":\"CA\",\"value\":\"Canada\"},"
                + "\"countryiso3code\":\"CAN\",\"date\":\"2019\",\"value\":82.2}]]";

        TimeSeries series = WorldBankDataAccessObject.parseTimeSeries(
                json, "CAN", IndicatorCatalog.LIFE_EXPECTANCY);

        assertEquals("Canada", series.getCountry().getName());
        assertEquals("CAN", series.getCountry().getCode());
        assertEquals(2, series.size());
        assertEquals(2019, series.getPoints().get(0).getYear());
        assertEquals(81.7, series.getPoints().get(1).getValue());
    }

    @Test
    void emptyResponseGivesEmptySeries() throws DataAccessException {
        String json = "[{\"page\":0,\"pages\":0,\"per_page\":50,\"total\":0},null]";
        TimeSeries series = WorldBankDataAccessObject.parseTimeSeries(
                json, "CAN", IndicatorCatalog.LIFE_EXPECTANCY);
        assertTrue(series.isEmpty());
        assertEquals("CAN", series.getCountry().getName());
    }

    @Test
    void errorResponseThrows() {
        String json = "[{\"message\":[{\"id\":\"120\",\"key\":\"Invalid value\","
                + "\"value\":\"The provided parameter value is not valid\"}]}]";
        DataAccessException e = assertThrows(DataAccessException.class,
                () -> WorldBankDataAccessObject.parseTimeSeries(json, "XXX", IndicatorCatalog.LIFE_EXPECTANCY));
        assertEquals("The provided parameter value is not valid", e.getMessage());
    }

    @Test
    void malformedResponseThrows() {
        assertThrows(DataAccessException.class,
                () -> WorldBankDataAccessObject.parseTimeSeries("not json", "CAN", IndicatorCatalog.LIFE_EXPECTANCY));
    }

    @Test
    void parsesCountriesWithoutAggregates() throws DataAccessException {
        String json = "[{\"page\":1,\"pages\":1,\"per_page\":\"400\",\"total\":3},["
                + "{\"id\":\"TUR\",\"name\":\"Turkiye\",\"region\":{\"id\":\"ECS\",\"value\":\"Europe & Central Asia\"}},"
                + "{\"id\":\"WLD\",\"name\":\"World\",\"region\":{\"id\":\"NA\",\"value\":\"Aggregates\"}},"
                + "{\"id\":\"CAN\",\"name\":\"Canada\",\"region\":{\"id\":\"NAC\",\"value\":\"North America\"}}]]";

        List<Country> countries = WorldBankDataAccessObject.parseCountries(json);

        assertEquals(List.of("Canada", "Turkiye"), countries.stream().map(Country::getName).toList());
        assertEquals("CAN", countries.get(0).getCode());
    }
}
