package use_case.analyze;

/**
 * The output boundary for the Analyze Indicator use case.
 */
public interface AnalyzeOutputBoundary {

    /**
     * Prepares the view shown after a successful analysis.
     *
     * @param outputData the data points and summary statistics
     */
    void prepareSuccessView(AnalyzeOutputData outputData);

    /**
     * Prepares the view shown when the analysis cannot be completed.
     *
     * @param errorMessage a message explaining what went wrong
     */
    void prepareFailView(String errorMessage);
}
