package use_case.save_analysis;

/**
 * The output boundary for the Save Analysis use case.
 */
public interface SaveAnalysisOutputBoundary {

    /**
     * Prepares the view shown after the analysis was saved.
     *
     * @param outputData the saved title and time
     */
    void prepareSuccessView(SaveAnalysisOutputData outputData);

    /**
     * Asks the user whether an existing analysis with the same title should be replaced.
     *
     * @param title the title that is already used
     */
    void prepareConfirmOverwriteView(String title);

    /**
     * Prepares the view shown when the analysis cannot be saved.
     *
     * @param errorMessage a message explaining what went wrong
     */
    void prepareFailView(String errorMessage);
}
