package data_access;

import entity.Analysis;
import entity.Country;
import entity.DataPoint;
import entity.IndicatorCatalog;
import entity.TimeSeries;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import use_case.DataAccessException;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class FileAnalysisDataAccessObjectTest {
    private Path folder;
    private Path file;

    @BeforeEach
    void setUp() throws IOException {
        folder = Files.createTempDirectory("worldstats-test");
        file = folder.resolve("saved.json");
    }

    @AfterEach
    void tearDown() throws IOException {
        Files.deleteIfExists(file);
        Files.deleteIfExists(folder);
    }

    private static Analysis analysis(String title, String countryName) {
        TimeSeries series = new TimeSeries(new Country("CAN", countryName), IndicatorCatalog.GDP_PER_CAPITA,
                List.of(new DataPoint(2000, 24271.0), new DataPoint(2001, 23822.5)));
        return new Analysis(title, series, LocalDateTime.of(2026, 12, 3, 21, 15, 30));
    }

    @Test
    void missingFileMeansNothingIsSaved() throws DataAccessException {
        FileAnalysisDataAccessObject dataAccess = new FileAnalysisDataAccessObject(file);
        assertTrue(dataAccess.getAll().isEmpty());
        assertNull(dataAccess.get("anything"));
        assertFalse(dataAccess.existsByTitle("anything"));
    }

    @Test
    void savedAnalysisCanBeReadBack() throws DataAccessException {
        new FileAnalysisDataAccessObject(file).save(analysis("Canada GDP", "Canada"));

        // A new object reads only from the file, so this checks what was written to disk.
        FileAnalysisDataAccessObject reader = new FileAnalysisDataAccessObject(file);
        Analysis loaded = reader.get("Canada GDP");

        assertTrue(reader.existsByTitle("Canada GDP"));
        assertEquals("Canada GDP", loaded.getTitle());
        assertEquals(LocalDateTime.of(2026, 12, 3, 21, 15, 30), loaded.getSavedAt());
        assertEquals("CAN", loaded.getSeries().getCountry().getCode());
        assertEquals("Canada", loaded.getSeries().getCountry().getName());
        assertEquals(IndicatorCatalog.GDP_PER_CAPITA, loaded.getSeries().getIndicator());
        assertEquals(2, loaded.getSeries().size());
        assertEquals(2001, loaded.getSeries().getPoints().get(1).getYear());
        assertEquals(23822.5, loaded.getSeries().getPoints().get(1).getValue(), 1e-9);
    }

    @Test
    void savingSameTitleReplacesIt() throws DataAccessException {
        FileAnalysisDataAccessObject dataAccess = new FileAnalysisDataAccessObject(file);
        dataAccess.save(analysis("A", "Canada"));
        dataAccess.save(analysis("B", "Canada"));
        dataAccess.save(analysis("A", "Kanada"));

        List<Analysis> all = dataAccess.getAll();
        assertEquals(2, all.size());
        assertEquals("Kanada", dataAccess.get("A").getSeries().getCountry().getName());
    }

    @Test
    void emptyFileMeansNothingIsSaved() throws IOException, DataAccessException {
        Files.writeString(file, "  ");
        assertTrue(new FileAnalysisDataAccessObject(file).getAll().isEmpty());
    }

    @Test
    void unknownIndicatorIsKeptByCode() throws IOException, DataAccessException {
        Files.writeString(file, "[{\"title\":\"x\",\"savedAt\":\"2026-12-03T21:00\",\"countryCode\":\"CAN\","
                + "\"countryName\":\"Canada\",\"indicatorCode\":\"OLD.CODE\",\"points\":[{\"year\":2000,\"value\":1.5}]}]");
        Analysis loaded = new FileAnalysisDataAccessObject(file).get("x");
        assertEquals("OLD.CODE", loaded.getSeries().getIndicator().getCode());
        assertEquals("OLD.CODE", loaded.getSeries().getIndicator().getName());
    }

    @Test
    void corruptFileThrows() throws IOException {
        Files.writeString(file, "{not valid");
        assertThrows(DataAccessException.class, () -> new FileAnalysisDataAccessObject(file).getAll());
    }

    @Test
    void unwritableLocationThrows() throws IOException {
        Path blocker = folder.resolve("blocker");
        Files.writeString(blocker, "a file, not a folder");
        try {
            FileAnalysisDataAccessObject dataAccess =
                    new FileAnalysisDataAccessObject(blocker.resolve("saved.json"));
            assertThrows(DataAccessException.class, () -> dataAccess.save(analysis("A", "Canada")));
        } finally {
            Files.deleteIfExists(blocker);
        }
    }
}
