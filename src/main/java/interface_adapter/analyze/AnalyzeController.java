package interface_adapter.analyze;

import use_case.analyze.AnalyzeInputBoundary;
import use_case.analyze.AnalyzeInputData;

/**
 * The controller for the Analyze Indicator use case.
 */
public class AnalyzeController {
    private final AnalyzeInputBoundary interactor;

    public AnalyzeController(AnalyzeInputBoundary interactor) {
        this.interactor = interactor;
    }

    /**
     * Runs the Analyze Indicator use case.
     *
     * @param countryCode   the ISO3 code of the chosen country
     * @param indicatorCode the code of the chosen indicator
     * @param startYear     the start year as typed by the user
     * @param endYear       the end year as typed by the user
     */
    public void execute(String countryCode, String indicatorCode, String startYear, String endYear) {
        interactor.execute(new AnalyzeInputData(countryCode, indicatorCode, startYear, endYear));
    }
}
