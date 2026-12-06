package use_case.load_analysis;

/**
 * The input boundary for the Load Analysis use case.
 */
public interface LoadAnalysisInputBoundary {

    /**
     * Shows the list of saved analyses.
     */
    void listSaved();

    /**
     * Opens one saved analysis and shows its data and summary statistics.
     *
     * @param inputData the title of the analysis to open
     */
    void open(LoadAnalysisInputData inputData);
}
