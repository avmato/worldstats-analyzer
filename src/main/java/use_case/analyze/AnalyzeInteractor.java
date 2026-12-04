package use_case.analyze;

import entity.DataPoint;
import entity.Indicator;
import entity.IndicatorCatalog;
import entity.TimeSeries;
import use_case.DataAccessException;

import java.time.Year;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * The interactor for the Analyze Indicator use case.
 */
public class AnalyzeInteractor implements AnalyzeInputBoundary {

    /** The first year the World Bank publishes data for. */
    public static final int FIRST_YEAR = 1960;

    private final AnalyzeDataAccessInterface dataAccess;
    private final AnalyzeOutputBoundary presenter;
    private final int lastYear;

    /**
     * Creates the interactor; the latest year a user can enter is the current year.
     */
    public AnalyzeInteractor(AnalyzeDataAccessInterface dataAccess, AnalyzeOutputBoundary presenter) {
        this(dataAccess, presenter, Year.now().getValue());
    }

    /**
     * Creates the interactor with a fixed latest year (useful for tests).
     */
    public AnalyzeInteractor(AnalyzeDataAccessInterface dataAccess, AnalyzeOutputBoundary presenter,
                             int lastYear) {
        this.dataAccess = dataAccess;
        this.presenter = presenter;
        this.lastYear = lastYear;
    }

    @Override
    public void execute(AnalyzeInputData inputData) {
        String countryCode = inputData.getCountryCode();
        if (countryCode == null || countryCode.isBlank()) {
            presenter.prepareFailView("Please choose a country.");
            return;
        }

        Optional<Indicator> indicator = IndicatorCatalog.findByCode(inputData.getIndicatorCode());
        if (indicator.isEmpty()) {
            presenter.prepareFailView("Please choose an indicator.");
            return;
        }

        Integer startYear = parseYear(inputData.getStartYear());
        Integer endYear = parseYear(inputData.getEndYear());
        if (startYear == null || endYear == null) {
            presenter.prepareFailView(
                    "Years must be whole numbers between " + FIRST_YEAR + " and " + lastYear + ".");
            return;
        }
        if (startYear > endYear) {
            presenter.prepareFailView("The start year must not be after the end year.");
            return;
        }

        TimeSeries series;
        try {
            series = dataAccess.getTimeSeries(countryCode, indicator.get(), startYear, endYear);
        } catch (DataAccessException e) {
            presenter.prepareFailView("Could not load data: " + e.getMessage());
            return;
        }

        if (series.isEmpty()) {
            presenter.prepareFailView("No data is available for "
                    + indicator.get().getName() + " in " + startYear + "–" + endYear + ".");
            return;
        }

        presenter.prepareSuccessView(toOutputData(series));
    }

    private Integer parseYear(String text) {
        if (text == null) {
            return null;
        }
        try {
            int year = Integer.parseInt(text.trim());
            if (year < FIRST_YEAR || year > lastYear) {
                return null;
            }
            return year;
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private AnalyzeOutputData toOutputData(TimeSeries series) {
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
}
