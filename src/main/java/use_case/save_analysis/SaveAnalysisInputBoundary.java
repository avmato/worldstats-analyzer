package use_case.save_analysis;

/**
 * The input boundary for the Save Analysis use case.
 */
public interface SaveAnalysisInputBoundary {

    /**
     * Runs the Save Analysis use case.
     *
     * @param inputData the title and the analysis to save
     */
    void execute(SaveAnalysisInputData inputData);
}
