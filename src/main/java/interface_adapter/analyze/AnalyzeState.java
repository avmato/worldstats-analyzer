package interface_adapter.analyze;

import java.util.ArrayList;
import java.util.List;

/**
 * The state shown by the Analyze view: the result of the last analysis or an error message.
 * The raw codes, years and values are kept so that other features (such as saving an
 * analysis) can reuse the current result.
 */
public class AnalyzeState {
    private String errorMessage = "";
    private boolean hasResult;

    private String countryCode = "";
    private String countryName = "";
    private String indicatorCode = "";
    private String indicatorName = "";
    private String unit = "";
    private List<Integer> years = new ArrayList<>();
    private List<Double> values = new ArrayList<>();

    private String meanText = "";
    private String medianText = "";
    private String minText = "";
    private String maxText = "";
    private String growthText = "";

    public String getErrorMessage() {
        return errorMessage;
    }

    public void setErrorMessage(String errorMessage) {
        this.errorMessage = errorMessage;
    }

    public boolean hasResult() {
        return hasResult;
    }

    public void setHasResult(boolean hasResult) {
        this.hasResult = hasResult;
    }

    public String getCountryCode() {
        return countryCode;
    }

    public void setCountryCode(String countryCode) {
        this.countryCode = countryCode;
    }

    public String getCountryName() {
        return countryName;
    }

    public void setCountryName(String countryName) {
        this.countryName = countryName;
    }

    public String getIndicatorCode() {
        return indicatorCode;
    }

    public void setIndicatorCode(String indicatorCode) {
        this.indicatorCode = indicatorCode;
    }

    public String getIndicatorName() {
        return indicatorName;
    }

    public void setIndicatorName(String indicatorName) {
        this.indicatorName = indicatorName;
    }

    public String getUnit() {
        return unit;
    }

    public void setUnit(String unit) {
        this.unit = unit;
    }

    public List<Integer> getYears() {
        return years;
    }

    public void setYears(List<Integer> years) {
        this.years = new ArrayList<>(years);
    }

    public List<Double> getValues() {
        return values;
    }

    public void setValues(List<Double> values) {
        this.values = new ArrayList<>(values);
    }

    public String getMeanText() {
        return meanText;
    }

    public void setMeanText(String meanText) {
        this.meanText = meanText;
    }

    public String getMedianText() {
        return medianText;
    }

    public void setMedianText(String medianText) {
        this.medianText = medianText;
    }

    public String getMinText() {
        return minText;
    }

    public void setMinText(String minText) {
        this.minText = minText;
    }

    public String getMaxText() {
        return maxText;
    }

    public void setMaxText(String maxText) {
        this.maxText = maxText;
    }

    public String getGrowthText() {
        return growthText;
    }

    public void setGrowthText(String growthText) {
        this.growthText = growthText;
    }
}
