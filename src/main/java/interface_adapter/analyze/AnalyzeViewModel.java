package interface_adapter.analyze;

import interface_adapter.ViewModel;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * The view model for the Analyze view. Besides the state, it holds the choices shown in the
 * country and indicator drop-downs, as display name to code.
 */
public class AnalyzeViewModel extends ViewModel<AnalyzeState> {
    public static final String VIEW_NAME = "analyze";

    private Map<String, String> countryOptions = new LinkedHashMap<>();
    private Map<String, String> indicatorOptions = new LinkedHashMap<>();

    public AnalyzeViewModel() {
        super(VIEW_NAME);
        setState(new AnalyzeState());
    }

    public Map<String, String> getCountryOptions() {
        return countryOptions;
    }

    public void setCountryOptions(Map<String, String> countryOptions) {
        this.countryOptions = new LinkedHashMap<>(countryOptions);
    }

    public Map<String, String> getIndicatorOptions() {
        return indicatorOptions;
    }

    public void setIndicatorOptions(Map<String, String> indicatorOptions) {
        this.indicatorOptions = new LinkedHashMap<>(indicatorOptions);
    }
}
