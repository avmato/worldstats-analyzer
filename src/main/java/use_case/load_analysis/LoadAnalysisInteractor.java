package use_case.load_analysis;

import entity.Analysis;
import use_case.DataAccessException;
import use_case.analyze.AnalyzeOutputData;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * The interactor for the Load Analysis use case: listing saved analyses and opening one.
 */
public class LoadAnalysisInteractor implements LoadAnalysisInputBoundary {
    private final LoadAnalysisDataAccessInterface dataAccess;
    private final LoadAnalysisOutputBoundary presenter;

    public LoadAnalysisInteractor(LoadAnalysisDataAccessInterface dataAccess, LoadAnalysisOutputBoundary presenter) {
        this.dataAccess = dataAccess;
        this.presenter = presenter;
    }

    @Override
    public void listSaved() {
        List<Analysis> analyses;
        try {
            analyses = new ArrayList<>(dataAccess.getAll());
        } catch (DataAccessException e) {
            presenter.prepareFailView("Could not read saved analyses: " + e.getMessage());
            return;
        }
        analyses.sort(Comparator.comparing(Analysis::getSavedAt).reversed());

        List<SavedAnalysisSummary> summaries = new ArrayList<>();
        for (Analysis analysis : analyses) {
            summaries.add(new SavedAnalysisSummary(
                    analysis.getTitle(),
                    analysis.getSeries().getCountry().getName(),
                    analysis.getSeries().getIndicator().getName(),
                    analysis.getSavedAt()));
        }
        presenter.prepareListView(summaries);
    }

    @Override
    public void open(LoadAnalysisInputData inputData) {
        String title = inputData.getTitle();
        if (title == null || title.isBlank()) {
            presenter.prepareFailView("Please select an analysis.");
            return;
        }

        Analysis analysis;
        try {
            analysis = dataAccess.get(title);
        } catch (DataAccessException e) {
            presenter.prepareFailView("Could not open the analysis: " + e.getMessage());
            return;
        }
        if (analysis == null) {
            presenter.prepareFailView("No saved analysis is called \"" + title + "\".");
            return;
        }
        if (analysis.getSeries().isEmpty()) {
            presenter.prepareFailView("The saved analysis \"" + title + "\" has no data.");
            return;
        }
        presenter.prepareOpenView(analysis.getTitle(), AnalyzeOutputData.from(analysis.getSeries()));
    }
}
