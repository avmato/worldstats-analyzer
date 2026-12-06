package use_case.save_analysis;

import entity.Analysis;
import entity.Country;
import entity.DataPoint;
import entity.Indicator;
import entity.IndicatorCatalog;
import entity.TimeSeries;
import use_case.DataAccessException;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.Supplier;

/**
 * The interactor for the Save Analysis use case.
 */
public class SaveAnalysisInteractor implements SaveAnalysisInputBoundary {
    private final SaveAnalysisDataAccessInterface dataAccess;
    private final SaveAnalysisOutputBoundary presenter;
    private final Supplier<LocalDateTime> clock;

    public SaveAnalysisInteractor(SaveAnalysisDataAccessInterface dataAccess, SaveAnalysisOutputBoundary presenter) {
        this(dataAccess, presenter, () -> LocalDateTime.now().withNano(0));
    }

    /**
     * Creates the interactor with a custom clock (useful for tests).
     */
    public SaveAnalysisInteractor(SaveAnalysisDataAccessInterface dataAccess, SaveAnalysisOutputBoundary presenter,
                                  Supplier<LocalDateTime> clock) {
        this.dataAccess = dataAccess;
        this.presenter = presenter;
        this.clock = clock;
    }

    @Override
    public void execute(SaveAnalysisInputData inputData) {
        String title = inputData.getTitle() == null ? "" : inputData.getTitle().trim();
        if (title.isEmpty()) {
            presenter.prepareFailView("Please enter a title.");
            return;
        }

        List<Integer> years = inputData.getYears();
        List<Double> values = inputData.getValues();
        String countryCode = inputData.getCountryCode();
        if (years.isEmpty() || years.size() != values.size() || countryCode == null || countryCode.isBlank()) {
            presenter.prepareFailView("There is no analysis to save. Run an analysis first.");
            return;
        }

        Optional<Indicator> indicator = IndicatorCatalog.findByCode(inputData.getIndicatorCode());
        if (indicator.isEmpty()) {
            presenter.prepareFailView("The analysis has an unknown indicator.");
            return;
        }

        try {
            if (!inputData.isOverwrite() && dataAccess.existsByTitle(title)) {
                presenter.prepareConfirmOverwriteView(title);
                return;
            }

            List<DataPoint> points = new ArrayList<>();
            for (int i = 0; i < years.size(); i++) {
                points.add(new DataPoint(years.get(i), values.get(i)));
            }
            String countryName = inputData.getCountryName();
            if (countryName == null || countryName.isBlank()) {
                countryName = countryCode;
            }
            TimeSeries series = new TimeSeries(new Country(countryCode, countryName), indicator.get(), points);
            LocalDateTime savedAt = clock.get();
            dataAccess.save(new Analysis(title, series, savedAt));
            presenter.prepareSuccessView(new SaveAnalysisOutputData(title, savedAt));
        } catch (DataAccessException e) {
            presenter.prepareFailView("Could not save the analysis: " + e.getMessage());
        }
    }
}
