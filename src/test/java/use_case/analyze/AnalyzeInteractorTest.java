package use_case.analyze;

import entity.Country;
import entity.DataPoint;
import entity.Indicator;
import entity.IndicatorCatalog;
import entity.TimeSeries;
import org.junit.jupiter.api.Test;
import use_case.DataAccessException;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class AnalyzeInteractorTest {
    private static final String LIFE = IndicatorCatalog.LIFE_EXPECTANCY.getCode();

    /** A data access object that returns fixed data instead of calling the API. */
    private static class FakeDataAccess implements AnalyzeDataAccessInterface {
        private final List<DataPoint> points;
        private final boolean fail;
        String requestedCountry;
        int requestedStart;
        int requestedEnd;

        FakeDataAccess(List<DataPoint> points, boolean fail) {
            this.points = points;
            this.fail = fail;
        }

        @Override
        public TimeSeries getTimeSeries(String countryCode, Indicator indicator, int startYear, int endYear)
                throws DataAccessException {
            requestedCountry = countryCode;
            requestedStart = startYear;
            requestedEnd = endYear;
            if (fail) {
                throw new DataAccessException("network down");
            }
            return new TimeSeries(new Country(countryCode, "Canada"), indicator, points);
        }
    }

    /** A presenter that records what the interactor sent it. */
    private static class RecordingPresenter implements AnalyzeOutputBoundary {
        AnalyzeOutputData output;
        String error;

        @Override
        public void prepareSuccessView(AnalyzeOutputData outputData) {
            output = outputData;
        }

        @Override
        public void prepareFailView(String errorMessage) {
            error = errorMessage;
        }
    }

    private static final List<DataPoint> POINTS = List.of(
            new DataPoint(2000, 100), new DataPoint(2001, 150), new DataPoint(2002, 121));

    private RecordingPresenter run(FakeDataAccess dataAccess, AnalyzeInputData input) {
        RecordingPresenter presenter = new RecordingPresenter();
        new AnalyzeInteractor(dataAccess, presenter, 2025).execute(input);
        return presenter;
    }

    @Test
    void successComputesStatistics() {
        FakeDataAccess dataAccess = new FakeDataAccess(POINTS, false);
        RecordingPresenter presenter = run(dataAccess, new AnalyzeInputData("CAN", LIFE, " 2000 ", "2002"));

        assertNull(presenter.error);
        AnalyzeOutputData out = presenter.output;
        assertEquals("CAN", dataAccess.requestedCountry);
        assertEquals(2000, dataAccess.requestedStart);
        assertEquals(2002, dataAccess.requestedEnd);
        assertEquals("CAN", out.getCountryCode());
        assertEquals("Canada", out.getCountryName());
        assertEquals(LIFE, out.getIndicatorCode());
        assertEquals("Life expectancy at birth", out.getIndicatorName());
        assertEquals("years", out.getUnit());
        assertEquals(List.of(2000, 2001, 2002), out.getYears());
        assertEquals(List.of(100.0, 150.0, 121.0), out.getValues());
        assertEquals(123.666666, out.getMean(), 1e-5);
        assertEquals(121.0, out.getMedian(), 1e-9);
        assertEquals(2000, out.getMinYear());
        assertEquals(100.0, out.getMinValue());
        assertEquals(2001, out.getMaxYear());
        assertEquals(150.0, out.getMaxValue());
        assertEquals(0.10, out.getGrowthRate(), 1e-9);
    }

    @Test
    void growthRateIsNullWhenItCannotBeComputed() {
        FakeDataAccess dataAccess = new FakeDataAccess(List.of(new DataPoint(2000, 5)), false);
        RecordingPresenter presenter = run(dataAccess, new AnalyzeInputData("CAN", LIFE, "2000", "2000"));
        assertNull(presenter.output.getGrowthRate());
    }

    @Test
    void failsWhenNoCountryIsChosen() {
        FakeDataAccess dataAccess = new FakeDataAccess(POINTS, false);
        assertEquals("Please choose a country.",
                run(dataAccess, new AnalyzeInputData(null, LIFE, "2000", "2002")).error);
        assertEquals("Please choose a country.",
                run(dataAccess, new AnalyzeInputData(" ", LIFE, "2000", "2002")).error);
        assertNull(dataAccess.requestedCountry);
    }

    @Test
    void failsWhenIndicatorIsUnknown() {
        RecordingPresenter presenter = run(new FakeDataAccess(POINTS, false),
                new AnalyzeInputData("CAN", "NOT.REAL", "2000", "2002"));
        assertEquals("Please choose an indicator.", presenter.error);
    }

    @Test
    void failsWhenYearsAreInvalid() {
        FakeDataAccess dataAccess = new FakeDataAccess(POINTS, false);
        String expected = "Years must be whole numbers between 1960 and 2025.";
        assertEquals(expected, run(dataAccess, new AnalyzeInputData("CAN", LIFE, "abc", "2002")).error);
        assertEquals(expected, run(dataAccess, new AnalyzeInputData("CAN", LIFE, "2000", null)).error);
        assertEquals(expected, run(dataAccess, new AnalyzeInputData("CAN", LIFE, "1959", "2002")).error);
        assertEquals(expected, run(dataAccess, new AnalyzeInputData("CAN", LIFE, "2000", "2026")).error);
        assertNull(dataAccess.requestedCountry);
    }

    @Test
    void failsWhenStartYearIsAfterEndYear() {
        RecordingPresenter presenter = run(new FakeDataAccess(POINTS, false),
                new AnalyzeInputData("CAN", LIFE, "2010", "2000"));
        assertEquals("The start year must not be after the end year.", presenter.error);
    }

    @Test
    void failsWhenDataAccessFails() {
        RecordingPresenter presenter = run(new FakeDataAccess(POINTS, true),
                new AnalyzeInputData("CAN", LIFE, "2000", "2002"));
        assertEquals("Could not load data: network down", presenter.error);
        assertNull(presenter.output);
    }

    @Test
    void failsWhenThereIsNoData() {
        RecordingPresenter presenter = run(new FakeDataAccess(List.of(), false),
                new AnalyzeInputData("CAN", LIFE, "2000", "2002"));
        assertEquals("No data is available for Life expectancy at birth in 2000–2002.", presenter.error);
    }

    @Test
    void defaultConstructorAcceptsTheCurrentYear() {
        RecordingPresenter presenter = new RecordingPresenter();
        String thisYear = String.valueOf(java.time.Year.now().getValue());
        new AnalyzeInteractor(new FakeDataAccess(POINTS, false), presenter)
                .execute(new AnalyzeInputData("CAN", LIFE, "2000", thisYear));
        assertNull(presenter.error);
    }

    @Test
    void dataAccessExceptionKeepsMessageAndCause() {
        RuntimeException cause = new RuntimeException("cause");
        DataAccessException e = new DataAccessException("message", cause);
        assertEquals("message", e.getMessage());
        assertSame(cause, e.getCause());
    }
}
