package data_access;

import entity.Country;
import entity.DataPoint;
import entity.Indicator;
import entity.TimeSeries;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import use_case.DataAccessException;
import use_case.analyze.AnalyzeDataAccessInterface;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Gets data from the World Bank Indicators API (v2). No API key is needed.
 * Documentation: https://datahelpdesk.worldbank.org/knowledgebase/articles/889392
 */
public class WorldBankDataAccessObject implements AnalyzeDataAccessInterface {
    private static final String BASE_URL = "https://api.worldbank.org/v2";
    private static final String AGGREGATES = "Aggregates";

    private final HttpClient client;

    public WorldBankDataAccessObject() {
        this.client = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(10))
                .build();
    }

    @Override
    public TimeSeries getTimeSeries(String countryCode, Indicator indicator, int startYear, int endYear)
            throws DataAccessException {
        String url = BASE_URL + "/country/" + countryCode + "/indicator/" + indicator.getCode()
                + "?format=json&per_page=200&date=" + startYear + ":" + endYear;
        return parseTimeSeries(get(url), countryCode, indicator);
    }

    /**
     * Gets every country the World Bank publishes data for (regional aggregates such as
     * "World" are left out), sorted by name.
     *
     * @return the countries
     * @throws DataAccessException if the countries cannot be loaded
     */
    public List<Country> getCountries() throws DataAccessException {
        return parseCountries(get(BASE_URL + "/country?format=json&per_page=400"));
    }

    private String get(String url) throws DataAccessException {
        HttpRequest request = HttpRequest.newBuilder(URI.create(url))
                .timeout(Duration.ofSeconds(20))
                .GET()
                .build();
        try {
            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() != 200) {
                throw new DataAccessException("the World Bank API returned status " + response.statusCode());
            }
            return response.body();
        } catch (IOException e) {
            throw new DataAccessException("the World Bank API could not be reached", e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new DataAccessException("the request was interrupted", e);
        }
    }

    /**
     * Turns an indicator response from the World Bank API into a time series.
     * Years whose value is null are left out.
     *
     * @param json        the response body
     * @param countryCode the requested country code (used if the response has no data)
     * @param indicator   the requested indicator
     * @return the time series
     * @throws DataAccessException if the response is an error or cannot be read
     */
    static TimeSeries parseTimeSeries(String json, String countryCode, Indicator indicator)
            throws DataAccessException {
        JSONArray data = dataArray(json);
        Country country = new Country(countryCode, countryCode);
        List<DataPoint> points = new ArrayList<>();
        try {
            for (int i = 0; i < data.length(); i++) {
                JSONObject entry = data.getJSONObject(i);
                if (i == 0) {
                    String name = entry.getJSONObject("country").optString("value", countryCode);
                    String code = entry.optString("countryiso3code", countryCode);
                    country = new Country(code.isBlank() ? countryCode : code,
                            name.isBlank() ? countryCode : name);
                }
                if (!entry.isNull("value")) {
                    points.add(new DataPoint(Integer.parseInt(entry.getString("date")), entry.getDouble("value")));
                }
            }
        } catch (JSONException | NumberFormatException e) {
            throw new DataAccessException("the World Bank API response could not be read", e);
        }
        return new TimeSeries(country, indicator, points);
    }

    /**
     * Turns a country list response from the World Bank API into countries, leaving out
     * regional aggregates and sorting by name.
     *
     * @param json the response body
     * @return the countries
     * @throws DataAccessException if the response is an error or cannot be read
     */
    static List<Country> parseCountries(String json) throws DataAccessException {
        JSONArray data = dataArray(json);
        List<Country> countries = new ArrayList<>();
        try {
            for (int i = 0; i < data.length(); i++) {
                JSONObject entry = data.getJSONObject(i);
                String region = entry.getJSONObject("region").optString("value", "");
                if (!AGGREGATES.equals(region)) {
                    countries.add(new Country(entry.getString("id"), entry.getString("name").trim()));
                }
            }
        } catch (JSONException | IllegalArgumentException e) {
            throw new DataAccessException("the World Bank API response could not be read", e);
        }
        countries.sort(Comparator.comparing(Country::getName));
        return countries;
    }

    /**
     * Returns element [1] of a World Bank response, which holds the data. An empty array is
     * returned when there is no data, and an exception is thrown when the API reports an error.
     */
    private static JSONArray dataArray(String json) throws DataAccessException {
        try {
            JSONArray root = new JSONArray(json);
            JSONObject header = root.getJSONObject(0);
            if (header.has("message")) {
                String message = header.getJSONArray("message").getJSONObject(0).optString("value", "unknown error");
                throw new DataAccessException(message);
            }
            if (root.length() < 2 || root.isNull(1)) {
                return new JSONArray();
            }
            return root.getJSONArray(1);
        } catch (JSONException e) {
            throw new DataAccessException("the World Bank API response could not be read", e);
        }
    }
}
