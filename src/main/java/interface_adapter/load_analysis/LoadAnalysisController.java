package interface_adapter.load_analysis;

import use_case.load_analysis.LoadAnalysisInputBoundary;
import use_case.load_analysis.LoadAnalysisInputData;

/**
 * The controller for the Load Analysis use case.
 */
public class LoadAnalysisController {
    private final LoadAnalysisInputBoundary interactor;

    public LoadAnalysisController(LoadAnalysisInputBoundary interactor) {
        this.interactor = interactor;
    }

    /**
     * Shows the list of saved analyses.
     */
    public void listSaved() {
        interactor.listSaved();
    }

    /**
     * Opens the saved analysis with the given title.
     *
     * @param title the title of the analysis
     */
    public void open(String title) {
        interactor.open(new LoadAnalysisInputData(title));
    }
}
