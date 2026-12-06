package use_case.save_analysis;

import java.util.List;

/**
 * The input for the Save Analysis use case: a title and the analysis currently shown.
 */
public class SaveAnalysisInputData {
    private final String title;
    private final String countryCode;
    private final String countryName;
    private final String indicatorCode;
    private final List<Integer> years;
    private final List<Double> values;
    private final boolean overwrite;

    /**
     * Creates the input data.
     *
     * @param overwrite true if an existing analysis with the same title may be replaced
     */
    public SaveAnalysisInputData(String title, String countryCode, String countryName, String indicatorCode,
                                 List<Integer> years, List<Double> values, boolean overwrite) {
        this.title = title;
        this.countryCode = countryCode;
        this.countryName = countryName;
        this.indicatorCode = indicatorCode;
        this.years = years == null ? List.of() : List.copyOf(years);
        this.values = values == null ? List.of() : List.copyOf(values);
        this.overwrite = overwrite;
    }

    public String getTitle() {
        return title;
    }

    public String getCountryCode() {
        return countryCode;
    }

    public String getCountryName() {
        return countryName;
    }

    public String getIndicatorCode() {
        return indicatorCode;
    }

    public List<Integer> getYears() {
        return years;
    }

    public List<Double> getValues() {
        return values;
    }

    public boolean isOverwrite() {
        return overwrite;
    }
}
