package use_case.load_analysis;

import use_case.analyze.AnalyzeOutputData;

import java.util.List;

/**
 * The output boundary for the Load Analysis use case.
 */
public interface LoadAnalysisOutputBoundary {

    /**
     * Shows the list of saved analyses (which may be empty), newest first.
     *
     * @param analyses summaries of the saved analyses
     */
    void prepareListView(List<SavedAnalysisSummary> analyses);

    /**
     * Shows an opened analysis in the same way as a new analysis.
     *
     * @param title      the title of the opened analysis
     * @param outputData the data points and summary statistics
     */
    void prepareOpenView(String title, AnalyzeOutputData outputData);

    /**
     * Prepares the view shown when saved analyses cannot be listed or opened.
     *
     * @param errorMessage a message explaining what went wrong
     */
    void prepareFailView(String errorMessage);
}
