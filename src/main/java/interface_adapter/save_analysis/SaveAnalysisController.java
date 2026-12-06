package interface_adapter.save_analysis;

import use_case.save_analysis.SaveAnalysisInputBoundary;
import use_case.save_analysis.SaveAnalysisInputData;

import java.util.List;

/**
 * The controller for the Save Analysis use case.
 */
public class SaveAnalysisController {
    private final SaveAnalysisInputBoundary interactor;

    public SaveAnalysisController(SaveAnalysisInputBoundary interactor) {
        this.interactor = interactor;
    }

    /**
     * Runs the Save Analysis use case for the analysis currently shown.
     *
     * @param title         the title the user entered
     * @param countryCode   the country code of the current analysis
     * @param countryName   the country name of the current analysis
     * @param indicatorCode the indicator code of the current analysis
     * @param years         the years of the current analysis
     * @param values        the values of the current analysis
     * @param overwrite     true if an existing analysis with the same title may be replaced
     */
    public void execute(String title, String countryCode, String countryName, String indicatorCode,
                        List<Integer> years, List<Double> values, boolean overwrite) {
        interactor.execute(new SaveAnalysisInputData(
                title, countryCode, countryName, indicatorCode, years, values, overwrite));
    }
}
