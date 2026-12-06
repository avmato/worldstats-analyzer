package interface_adapter.load_analysis;

import interface_adapter.ViewManagerModel;
import use_case.analyze.AnalyzeOutputBoundary;
import use_case.analyze.AnalyzeOutputData;
import use_case.load_analysis.LoadAnalysisOutputBoundary;
import use_case.load_analysis.SavedAnalysisSummary;

import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * The presenter for the Load Analysis use case. The list of saved analyses is shown in the
 * Saved Analyses view; an opened analysis is shown in the Analyze view, by handing it to the
 * Analyze Indicator presenter so that both use cases display results in exactly the same way.
 */
public class LoadAnalysisPresenter implements LoadAnalysisOutputBoundary {
    private static final DateTimeFormatter SAVED_AT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private final SavedAnalysesViewModel savedAnalysesViewModel;
    private final AnalyzeOutputBoundary analyzePresenter;
    private final ViewManagerModel viewManagerModel;
    private final String analyzeViewName;

    /**
     * Creates the presenter.
     *
     * @param savedAnalysesViewModel the view model of the Saved Analyses view
     * @param analyzePresenter       the presenter that shows results in the Analyze view
     * @param viewManagerModel       used to switch between views
     * @param analyzeViewName        the name of the Analyze view
     */
    public LoadAnalysisPresenter(SavedAnalysesViewModel savedAnalysesViewModel,
                                 AnalyzeOutputBoundary analyzePresenter,
                                 ViewManagerModel viewManagerModel,
                                 String analyzeViewName) {
        this.savedAnalysesViewModel = savedAnalysesViewModel;
        this.analyzePresenter = analyzePresenter;
        this.viewManagerModel = viewManagerModel;
        this.analyzeViewName = analyzeViewName;
    }

    @Override
    public void prepareListView(List<SavedAnalysisSummary> analyses) {
        List<SavedAnalysesState.Row> rows = new ArrayList<>();
        for (SavedAnalysisSummary summary : analyses) {
            rows.add(new SavedAnalysesState.Row(
                    summary.getTitle(),
                    summary.getCountryName(),
                    summary.getIndicatorName(),
                    summary.getSavedAt().format(SAVED_AT)));
        }
        SavedAnalysesState state = savedAnalysesViewModel.getState();
        state.setRows(rows);
        state.setErrorMessage("");
        savedAnalysesViewModel.firePropertyChanged();

        switchTo(savedAnalysesViewModel.getViewName());
    }

    @Override
    public void prepareOpenView(String title, AnalyzeOutputData outputData) {
        analyzePresenter.prepareSuccessView(outputData);
        switchTo(analyzeViewName);
    }

    @Override
    public void prepareFailView(String errorMessage) {
        SavedAnalysesState state = savedAnalysesViewModel.getState();
        state.setErrorMessage(errorMessage);
        savedAnalysesViewModel.firePropertyChanged("error");
    }

    private void switchTo(String viewName) {
        viewManagerModel.setState(viewName);
        viewManagerModel.firePropertyChanged();
    }
}
