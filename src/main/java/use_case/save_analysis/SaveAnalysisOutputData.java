package use_case.save_analysis;

import java.time.LocalDateTime;

/**
 * The output of the Save Analysis use case.
 */
public class SaveAnalysisOutputData {
    private final String title;
    private final LocalDateTime savedAt;

    public SaveAnalysisOutputData(String title, LocalDateTime savedAt) {
        this.title = title;
        this.savedAt = savedAt;
    }

    public String getTitle() {
        return title;
    }

    public LocalDateTime getSavedAt() {
        return savedAt;
    }
}
