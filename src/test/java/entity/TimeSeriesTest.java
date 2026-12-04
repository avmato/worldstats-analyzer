package entity;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class TimeSeriesTest {
    private static final Country CANADA = new Country("CAN", "Canada");
    private static final Indicator INDICATOR = IndicatorCatalog.LIFE_EXPECTANCY;

    private static TimeSeries series(DataPoint... points) {
        return new TimeSeries(CANADA, INDICATOR, Arrays.asList(points));
    }

    @Test
    void pointsAreSortedByYearAndUnmodifiable() {
        TimeSeries s = series(new DataPoint(2002, 3), new DataPoint(2000, 1), new DataPoint(2001, 2));
        assertEquals(List.of(2000, 2001, 2002), s.getPoints().stream().map(DataPoint::getYear).toList());
        assertEquals(3, s.size());
        assertFalse(s.isEmpty());
        assertEquals(CANADA, s.getCountry());
        assertEquals(INDICATOR, s.getIndicator());
        assertThrows(UnsupportedOperationException.class, () -> s.getPoints().add(new DataPoint(2003, 4)));
    }

    @Test
    void changingTheOriginalListDoesNotChangeTheSeries() {
        List<DataPoint> points = new ArrayList<>(List.of(new DataPoint(2000, 1)));
        TimeSeries s = new TimeSeries(CANADA, INDICATOR, points);
        points.add(new DataPoint(2001, 2));
        assertEquals(1, s.size());
    }

    @Test
    void constructorRejectsInvalidArguments() {
        List<DataPoint> empty = List.of();
        assertThrows(IllegalArgumentException.class, () -> new TimeSeries(null, INDICATOR, empty));
        assertThrows(IllegalArgumentException.class, () -> new TimeSeries(CANADA, null, empty));
        assertThrows(IllegalArgumentException.class, () -> new TimeSeries(CANADA, INDICATOR, null));
        assertThrows(IllegalArgumentException.class,
                () -> series(new DataPoint(2000, 1), null));
        assertThrows(IllegalArgumentException.class,
                () -> series(new DataPoint(2000, 1), new DataPoint(2000, 2)));
    }

    @Test
    void meanMedianMinMaxWithOddNumberOfPoints() {
        TimeSeries s = series(new DataPoint(2000, 5), new DataPoint(2001, 1), new DataPoint(2002, 9));
        assertEquals(5.0, s.mean(), 1e-9);
        assertEquals(5.0, s.median(), 1e-9);
        assertEquals(2001, s.min().getYear());
        assertEquals(1.0, s.min().getValue());
        assertEquals(2002, s.max().getYear());
        assertEquals(9.0, s.max().getValue());
    }

    @Test
    void medianWithEvenNumberOfPoints() {
        TimeSeries s = series(new DataPoint(2000, 4), new DataPoint(2001, 1),
                new DataPoint(2002, 3), new DataPoint(2003, 10));
        assertEquals(3.5, s.median(), 1e-9);
    }

    @Test
    void minAndMaxPickEarliestYearOnTie() {
        TimeSeries s = series(new DataPoint(2000, 2), new DataPoint(2001, 2));
        assertEquals(2000, s.min().getYear());
        assertEquals(2000, s.max().getYear());
    }

    @Test
    void statisticsOfEmptySeriesThrow() {
        TimeSeries s = series();
        assertTrue(s.isEmpty());
        assertThrows(IllegalStateException.class, s::mean);
        assertThrows(IllegalStateException.class, s::median);
        assertThrows(IllegalStateException.class, s::min);
        assertThrows(IllegalStateException.class, s::max);
    }

    @Test
    void averageAnnualGrowthRateIsCompound() {
        TimeSeries s = series(new DataPoint(2000, 100), new DataPoint(2001, 150), new DataPoint(2002, 121));
        assertTrue(s.hasGrowthRate());
        assertEquals(0.10, s.averageAnnualGrowthRate(), 1e-9);
    }

    @Test
    void growthRateNeedsTwoPositiveEndpoints() {
        assertFalse(series().hasGrowthRate());
        assertFalse(series(new DataPoint(2000, 1)).hasGrowthRate());
        assertFalse(series(new DataPoint(2000, 0), new DataPoint(2001, 1)).hasGrowthRate());
        assertFalse(series(new DataPoint(2000, 1), new DataPoint(2001, -1)).hasGrowthRate());
        TimeSeries single = series(new DataPoint(2000, 1));
        assertThrows(IllegalStateException.class, single::averageAnnualGrowthRate);
    }

    @Test
    void analysisStoresFields() {
        TimeSeries s = series(new DataPoint(2000, 1));
        LocalDateTime time = LocalDateTime.of(2026, 12, 3, 20, 0);
        Analysis analysis = new Analysis("Canada life expectancy", s, time);
        assertEquals("Canada life expectancy", analysis.getTitle());
        assertSame(s, analysis.getSeries());
        assertEquals(time, analysis.getSavedAt());
    }

    @Test
    void analysisRejectsInvalidArguments() {
        TimeSeries s = series();
        LocalDateTime time = LocalDateTime.now();
        assertThrows(IllegalArgumentException.class, () -> new Analysis(null, s, time));
        assertThrows(IllegalArgumentException.class, () -> new Analysis(" ", s, time));
        assertThrows(IllegalArgumentException.class, () -> new Analysis("t", null, time));
        assertThrows(IllegalArgumentException.class, () -> new Analysis("t", s, null));
    }
}
