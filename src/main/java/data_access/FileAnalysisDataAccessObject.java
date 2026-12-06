package data_access;

import entity.Analysis;
import entity.Country;
import entity.DataPoint;
import entity.Indicator;
import entity.IndicatorCatalog;
import entity.TimeSeries;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import use_case.DataAccessException;
import use_case.load_analysis.LoadAnalysisDataAccessInterface;
import use_case.save_analysis.SaveAnalysisDataAccessInterface;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

/**
 * Stores saved analyses in a JSON file. Each analysis is stored with its title, the time it
 * was saved, the country, the indicator code and its data points.
 */
public class FileAnalysisDataAccessObject
        implements SaveAnalysisDataAccessInterface, LoadAnalysisDataAccessInterface {

    private final Path file;

    /**
     * Creates a data access object that uses the given file. The file is created when the
     * first analysis is saved.
     *
     * @param file the JSON file to read and write
     */
    public FileAnalysisDataAccessObject(Path file) {
        this.file = file;
    }

    @Override
    public boolean existsByTitle(String title) throws DataAccessException {
        return get(title) != null;
    }

    @Override
    public void save(Analysis analysis) throws DataAccessException {
        List<Analysis> analyses = new ArrayList<>();
        for (Analysis existing : getAll()) {
            if (!existing.getTitle().equals(analysis.getTitle())) {
                analyses.add(existing);
            }
        }
        analyses.add(analysis);

        JSONArray array = new JSONArray();
        for (Analysis each : analyses) {
            array.put(toJson(each));
        }
        try {
            Path parent = file.toAbsolutePath().getParent();
            if (parent != null) {
                Files.createDirectories(parent);
            }
            Files.writeString(file, array.toString(2), StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new DataAccessException("the file " + file + " could not be written", e);
        }
    }

    @Override
    public List<Analysis> getAll() throws DataAccessException {
        if (!Files.exists(file)) {
            return new ArrayList<>();
        }
        try {
            String text = Files.readString(file, StandardCharsets.UTF_8);
            if (text.isBlank()) {
                return new ArrayList<>();
            }
            JSONArray array = new JSONArray(text);
            List<Analysis> analyses = new ArrayList<>();
            for (int i = 0; i < array.length(); i++) {
                analyses.add(fromJson(array.getJSONObject(i)));
            }
            return analyses;
        } catch (IOException e) {
            throw new DataAccessException("the file " + file + " could not be read", e);
        } catch (JSONException | DateTimeParseException | IllegalArgumentException e) {
            throw new DataAccessException("the file " + file + " is not a valid saved-analyses file", e);
        }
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

    private static JSONObject toJson(Analysis analysis) {
        TimeSeries series = analysis.getSeries();
        JSONArray points = new JSONArray();
        for (DataPoint point : series.getPoints()) {
            points.put(new JSONObject().put("year", point.getYear()).put("value", point.getValue()));
        }
        return new JSONObject()
                .put("title", analysis.getTitle())
                .put("savedAt", analysis.getSavedAt().toString())
                .put("countryCode", series.getCountry().getCode())
                .put("countryName", series.getCountry().getName())
                .put("indicatorCode", series.getIndicator().getCode())
                .put("points", points);
    }

    private static Analysis fromJson(JSONObject json) {
        String indicatorCode = json.getString("indicatorCode");
        Indicator indicator = IndicatorCatalog.findByCode(indicatorCode)
                .orElse(new Indicator(indicatorCode, indicatorCode, ""));
        Country country = new Country(json.getString("countryCode"), json.getString("countryName"));

        List<DataPoint> points = new ArrayList<>();
        JSONArray array = json.getJSONArray("points");
        for (int i = 0; i < array.length(); i++) {
            JSONObject point = array.getJSONObject(i);
            points.add(new DataPoint(point.getInt("year"), point.getDouble("value")));
        }
        return new Analysis(json.getString("title"),
                new TimeSeries(country, indicator, points),
                LocalDateTime.parse(json.getString("savedAt")));
    }
}
