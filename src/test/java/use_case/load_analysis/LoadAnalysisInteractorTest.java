package use_case.load_analysis;

import entity.Analysis;
import entity.Country;
import entity.DataPoint;
import entity.IndicatorCatalog;
import entity.TimeSeries;
import org.junit.jupiter.api.Test;
import use_case.DataAccessException;
import use_case.analyze.AnalyzeOutputData;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class LoadAnalysisInteractorTest {

    private static Analysis analysis(String title, LocalDateTime savedAt, DataPoint... points) {
        TimeSeries series = new TimeSeries(new Country("CAN", "Canada"),
                IndicatorCatalog.INFANT_MORTALITY, List.of(points));
        return new Analysis(title, series, savedAt);
    }

    private static final Analysis OLDER = analysis("Older", LocalDateTime.of(2026, 12, 1, 10, 0),
            new DataPoint(2000, 6.0), new DataPoint(2010, 5.0));
    private static final Analysis NEWER = analysis("Newer", LocalDateTime.of(2026, 12, 2, 10, 0),
            new DataPoint(2000, 4.0));
    private static final Analysis EMPTY = analysis("Empty", LocalDateTime.of(2026, 12, 3, 10, 0));

    /** Returns fixed analyses instead of reading a file. */
    private static class FakeDataAccess implements LoadAnalysisDataAccessInterface {
        final List<Analysis> analyses = new ArrayList<>();
        boolean fail;

        @Override
        public List<Analysis> getAll() throws DataAccessException {
            if (fail) {
                throw new DataAccessException("file is corrupt");
            }
            return List.copyOf(analyses);
        }

        @Override
        public Analysis get(String title) throws DataAccessException {
            for (Analysis analysis : getAll()) {
                if (analysis.getTitle().equals(title)) {
                    return analysis;
                }
            }
            return null;
        }
    }

    /** Records what the interactor sent to the presenter. */
    private static class RecordingPresenter implements LoadAnalysisOutputBoundary {
        List<SavedAnalysisSummary> list;
        String openedTitle;
        AnalyzeOutputData opened;
        String error;

        @Override
        public void prepareListView(List<SavedAnalysisSummary> analyses) {
            list = analyses;
        }

        @Override
        public void prepareOpenView(String title, AnalyzeOutputData outputData) {
            openedTitle = title;
            opened = outputData;
        }

        @Override
        public void prepareFailView(String errorMessage) {
            error = errorMessage;
        }
    }

    private static FakeDataAccess dataAccessWith(Analysis... analyses) {
        FakeDataAccess dataAccess = new FakeDataAccess();
        dataAccess.analyses.addAll(List.of(analyses));
        return dataAccess;
    }

    @Test
    void listsNewestFirst() {
        RecordingPresenter presenter = new RecordingPresenter();
        new LoadAnalysisInteractor(dataAccessWith(OLDER, NEWER), presenter).listSaved();

        assertEquals(2, presenter.list.size());
        SavedAnalysisSummary first = presenter.list.get(0);
        assertEquals("Newer", first.getTitle());
        assertEquals("Canada", first.getCountryName());
        assertEquals("Infant mortality rate", first.getIndicatorName());
        assertEquals(LocalDateTime.of(2026, 12, 2, 10, 0), first.getSavedAt());
        assertEquals("Older", presenter.list.get(1).getTitle());
    }

    @Test
    void listsNothingWhenNothingIsSaved() {
        RecordingPresenter presenter = new RecordingPresenter();
        new LoadAnalysisInteractor(dataAccessWith(), presenter).listSaved();
        assertTrue(presenter.list.isEmpty());
        assertNull(presenter.error);
    }

    @Test
    void listFailsWhenStorageFails() {
        FakeDataAccess dataAccess = dataAccessWith(OLDER);
        dataAccess.fail = true;
        RecordingPresenter presenter = new RecordingPresenter();
        new LoadAnalysisInteractor(dataAccess, presenter).listSaved();
        assertEquals("Could not read saved analyses: file is corrupt", presenter.error);
    }

    @Test
    void opensAnalysisWithStatistics() {
        RecordingPresenter presenter = new RecordingPresenter();
        new LoadAnalysisInteractor(dataAccessWith(OLDER, NEWER), presenter)
                .open(new LoadAnalysisInputData("Older"));

        assertEquals("Older", presenter.openedTitle);
        assertEquals(List.of(2000, 2010), presenter.opened.getYears());
        assertEquals(5.5, presenter.opened.getMean(), 1e-9);
        assertEquals("per 1,000 live births", presenter.opened.getUnit());
        assertNotNull(presenter.opened.getGrowthRate());
    }

    @Test
    void openFailsWithoutSelection() {
        LoadAnalysisInteractor interactor;
        RecordingPresenter presenter = new RecordingPresenter();
        interactor = new LoadAnalysisInteractor(dataAccessWith(OLDER), presenter);
        interactor.open(new LoadAnalysisInputData(null));
        assertEquals("Please select an analysis.", presenter.error);
        presenter.error = null;
        interactor.open(new LoadAnalysisInputData(" "));
        assertEquals("Please select an analysis.", presenter.error);
    }

    @Test
    void openFailsWhenTitleIsUnknown() {
        RecordingPresenter presenter = new RecordingPresenter();
        new LoadAnalysisInteractor(dataAccessWith(OLDER), presenter).open(new LoadAnalysisInputData("Missing"));
        assertEquals("No saved analysis is called \"Missing\".", presenter.error);
    }

    @Test
    void openFailsWhenAnalysisHasNoData() {
        RecordingPresenter presenter = new RecordingPresenter();
        new LoadAnalysisInteractor(dataAccessWith(EMPTY), presenter).open(new LoadAnalysisInputData("Empty"));
        assertEquals("The saved analysis \"Empty\" has no data.", presenter.error);
    }

    @Test
    void openFailsWhenStorageFails() {
        FakeDataAccess dataAccess = dataAccessWith(OLDER);
        dataAccess.fail = true;
        RecordingPresenter presenter = new RecordingPresenter();
        new LoadAnalysisInteractor(dataAccess, presenter).open(new LoadAnalysisInputData("Older"));
        assertEquals("Could not open the analysis: file is corrupt", presenter.error);
    }

    @Test
    void inputDataKeepsTitle() {
        assertEquals("x", new LoadAnalysisInputData("x").getTitle());
    }
}
