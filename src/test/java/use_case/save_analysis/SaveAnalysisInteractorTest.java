package use_case.save_analysis;

import entity.Analysis;
import entity.IndicatorCatalog;
import org.junit.jupiter.api.Test;
import use_case.DataAccessException;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class SaveAnalysisInteractorTest {
    private static final String LIFE = IndicatorCatalog.LIFE_EXPECTANCY.getCode();
    private static final LocalDateTime NOW = LocalDateTime.of(2026, 12, 3, 21, 0);
    private static final List<Integer> YEARS = List.of(2000, 2001);
    private static final List<Double> VALUES = List.of(79.2, 79.5);

    /** Keeps saved analyses in memory instead of a file. */
    private static class FakeDataAccess implements SaveAnalysisDataAccessInterface {
        final List<Analysis> saved = new ArrayList<>();
        boolean failOnExists;
        boolean failOnSave;

        @Override
        public boolean existsByTitle(String title) throws DataAccessException {
            if (failOnExists) {
                throw new DataAccessException("disk unavailable");
            }
            return saved.stream().anyMatch(a -> a.getTitle().equals(title));
        }

        @Override
        public void save(Analysis analysis) throws DataAccessException {
            if (failOnSave) {
                throw new DataAccessException("disk full");
            }
            saved.removeIf(a -> a.getTitle().equals(analysis.getTitle()));
            saved.add(analysis);
        }
    }

    /** Records what the interactor sent to the presenter. */
    private static class RecordingPresenter implements SaveAnalysisOutputBoundary {
        SaveAnalysisOutputData output;
        String confirmTitle;
        String error;

        @Override
        public void prepareSuccessView(SaveAnalysisOutputData outputData) {
            output = outputData;
        }

        @Override
        public void prepareConfirmOverwriteView(String title) {
            confirmTitle = title;
        }

        @Override
        public void prepareFailView(String errorMessage) {
            error = errorMessage;
        }
    }

    private static SaveAnalysisInputData input(String title, boolean overwrite) {
        return new SaveAnalysisInputData(title, "CAN", "Canada", LIFE, YEARS, VALUES, overwrite);
    }

    private static RecordingPresenter run(FakeDataAccess dataAccess, SaveAnalysisInputData input) {
        RecordingPresenter presenter = new RecordingPresenter();
        new SaveAnalysisInteractor(dataAccess, presenter, () -> NOW).execute(input);
        return presenter;
    }

    @Test
    void savesAnalysisWithTrimmedTitle() {
        FakeDataAccess dataAccess = new FakeDataAccess();
        RecordingPresenter presenter = run(dataAccess, input("  Canada life  ", false));

        assertNull(presenter.error);
        assertEquals("Canada life", presenter.output.getTitle());
        assertEquals(NOW, presenter.output.getSavedAt());
        Analysis saved = dataAccess.saved.get(0);
        assertEquals("Canada life", saved.getTitle());
        assertEquals("Canada", saved.getSeries().getCountry().getName());
        assertEquals(IndicatorCatalog.LIFE_EXPECTANCY, saved.getSeries().getIndicator());
        assertEquals(2, saved.getSeries().size());
        assertEquals(79.5, saved.getSeries().getPoints().get(1).getValue());
        assertEquals(NOW, saved.getSavedAt());
    }

    @Test
    void asksBeforeReplacingAnExistingTitle() {
        FakeDataAccess dataAccess = new FakeDataAccess();
        run(dataAccess, input("Canada", false));

        RecordingPresenter presenter = run(dataAccess, input("Canada", false));

        assertEquals("Canada", presenter.confirmTitle);
        assertNull(presenter.output);
        assertEquals(1, dataAccess.saved.size());
    }

    @Test
    void replacesWhenOverwriteIsConfirmed() {
        FakeDataAccess dataAccess = new FakeDataAccess();
        run(dataAccess, input("Canada", false));

        RecordingPresenter presenter = run(dataAccess,
                new SaveAnalysisInputData("Canada", "TUR", "Turkiye", LIFE, YEARS, VALUES, true));

        assertNotNull(presenter.output);
        assertEquals(1, dataAccess.saved.size());
        assertEquals("Turkiye", dataAccess.saved.get(0).getSeries().getCountry().getName());
    }

    @Test
    void usesCountryCodeWhenNameIsMissing() {
        FakeDataAccess dataAccess = new FakeDataAccess();
        run(dataAccess, new SaveAnalysisInputData("t", "CAN", null, LIFE, YEARS, VALUES, false));
        run(dataAccess, new SaveAnalysisInputData("u", "CAN", " ", LIFE, YEARS, VALUES, false));
        assertEquals("CAN", dataAccess.saved.get(0).getSeries().getCountry().getName());
        assertEquals("CAN", dataAccess.saved.get(1).getSeries().getCountry().getName());
    }

    @Test
    void failsWithoutTitle() {
        assertEquals("Please enter a title.", run(new FakeDataAccess(), input(null, false)).error);
        assertEquals("Please enter a title.", run(new FakeDataAccess(), input("   ", false)).error);
    }

    @Test
    void failsWithoutAnalysis() {
        String expected = "There is no analysis to save. Run an analysis first.";
        assertEquals(expected, run(new FakeDataAccess(),
                new SaveAnalysisInputData("t", "CAN", "Canada", LIFE, null, null, false)).error);
        assertEquals(expected, run(new FakeDataAccess(),
                new SaveAnalysisInputData("t", "CAN", "Canada", LIFE, YEARS, List.of(1.0), false)).error);
        assertEquals(expected, run(new FakeDataAccess(),
                new SaveAnalysisInputData("t", null, "Canada", LIFE, YEARS, VALUES, false)).error);
        assertEquals(expected, run(new FakeDataAccess(),
                new SaveAnalysisInputData("t", "", "Canada", LIFE, YEARS, VALUES, false)).error);
    }

    @Test
    void failsWithUnknownIndicator() {
        RecordingPresenter presenter = run(new FakeDataAccess(),
                new SaveAnalysisInputData("t", "CAN", "Canada", "NOPE", YEARS, VALUES, false));
        assertEquals("The analysis has an unknown indicator.", presenter.error);
    }

    @Test
    void failsWhenStorageFails() {
        FakeDataAccess readFails = new FakeDataAccess();
        readFails.failOnExists = true;
        assertEquals("Could not save the analysis: disk unavailable", run(readFails, input("t", false)).error);

        FakeDataAccess writeFails = new FakeDataAccess();
        writeFails.failOnSave = true;
        assertEquals("Could not save the analysis: disk full", run(writeFails, input("t", false)).error);
    }

    @Test
    void defaultConstructorUsesCurrentTime() {
        FakeDataAccess dataAccess = new FakeDataAccess();
        RecordingPresenter presenter = new RecordingPresenter();
        new SaveAnalysisInteractor(dataAccess, presenter).execute(input("t", false));
        assertNotNull(presenter.output.getSavedAt());
    }

    @Test
    void inputDataKeepsValues() {
        SaveAnalysisInputData data = input("t", true);
        assertEquals("t", data.getTitle());
        assertEquals("CAN", data.getCountryCode());
        assertEquals("Canada", data.getCountryName());
        assertEquals(LIFE, data.getIndicatorCode());
        assertEquals(YEARS, data.getYears());
        assertEquals(VALUES, data.getValues());
        assertTrue(data.isOverwrite());
    }
}
