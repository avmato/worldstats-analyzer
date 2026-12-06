package use_case.load_analysis;

import java.time.LocalDateTime;

/**
 * A short description of a saved analysis, shown in the list of saved analyses.
 */
public class SavedAnalysisSummary {
    private final String title;
    private final String countryName;
    private final String indicatorName;
    private final LocalDateTime savedAt;

    public SavedAnalysisSummary(String title, String countryName, String indicatorName, LocalDateTime savedAt) {
        this.title = title;
        this.countryName = countryName;
        this.indicatorName = indicatorName;
        this.savedAt = savedAt;
    }

    public String getTitle() {
        return title;
    }

    public String getCountryName() {
        return countryName;
    }

    public String getIndicatorName() {
        return indicatorName;
    }

    public LocalDateTime getSavedAt() {
        return savedAt;
    }
}
