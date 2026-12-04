package use_case.analyze;

/**
 * The input boundary for the Analyze Indicator use case.
 */
public interface AnalyzeInputBoundary {

    /**
     * Runs the Analyze Indicator use case.
     *
     * @param inputData the country, indicator and range of years to analyze
     */
    void execute(AnalyzeInputData inputData);
}
