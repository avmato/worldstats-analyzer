package use_case.analyze;

/**
 * The input for the Analyze Indicator use case. The years are kept as the text the
 * user typed so that the interactor can validate them.
 */
public class AnalyzeInputData {
    private final String countryCode;
    private final String indicatorCode;
    private final String startYear;
    private final String endYear;

    public AnalyzeInputData(String countryCode, String indicatorCode, String startYear, String endYear) {
        this.countryCode = countryCode;
        this.indicatorCode = indicatorCode;
        this.startYear = startYear;
        this.endYear = endYear;
    }

    public String getCountryCode() {
        return countryCode;
    }

    public String getIndicatorCode() {
        return indicatorCode;
    }

    public String getStartYear() {
        return startYear;
    }

    public String getEndYear() {
        return endYear;
    }
}
