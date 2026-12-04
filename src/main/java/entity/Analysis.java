package entity;

import java.time.LocalDateTime;

/**
 * A time series that a user has saved under a title.
 */
public class Analysis {
    private final String title;
    private final TimeSeries series;
    private final LocalDateTime savedAt;

    /**
     * Creates an analysis.
     *
     * @param title   the title the user gave the analysis
     * @param series  the analyzed time series
     * @param savedAt when the analysis was saved
     * @throws IllegalArgumentException if the title is null or blank, or any other argument is null
     */
    public Analysis(String title, TimeSeries series, LocalDateTime savedAt) {
        if (title == null || title.isBlank()) {
            throw new IllegalArgumentException("Title must not be empty.");
        }
        if (series == null || savedAt == null) {
            throw new IllegalArgumentException("Series and saved time must not be null.");
        }
        this.title = title;
        this.series = series;
        this.savedAt = savedAt;
    }

    public String getTitle() {
        return title;
    }

    public TimeSeries getSeries() {
        return series;
    }

    public LocalDateTime getSavedAt() {
        return savedAt;
    }
}
