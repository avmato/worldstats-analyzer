package interface_adapter.load_analysis;

import java.util.ArrayList;
import java.util.List;

/**
 * The state of the Saved Analyses view: one row per saved analysis, and an error message.
 */
public class SavedAnalysesState {

    /**
     * One row of the saved analyses table.
     */
    public static class Row {
        private final String title;
        private final String country;
        private final String indicator;
        private final String savedAt;

        public Row(String title, String country, String indicator, String savedAt) {
            this.title = title;
            this.country = country;
            this.indicator = indicator;
            this.savedAt = savedAt;
        }

        public String getTitle() {
            return title;
        }

        public String getCountry() {
            return country;
        }

        public String getIndicator() {
            return indicator;
        }

        public String getSavedAt() {
            return savedAt;
        }
    }

    private List<Row> rows = new ArrayList<>();
    private String errorMessage = "";

    public List<Row> getRows() {
        return rows;
    }

    public void setRows(List<Row> rows) {
        this.rows = new ArrayList<>(rows);
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public void setErrorMessage(String errorMessage) {
        this.errorMessage = errorMessage;
    }
}
