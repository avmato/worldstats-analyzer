package interface_adapter.analyze;

import use_case.analyze.AnalyzeOutputBoundary;
import use_case.analyze.AnalyzeOutputData;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Locale;

/**
 * The presenter for the Analyze Indicator use case. It formats the numbers for display
 * and updates the Analyze view model.
 */
public class AnalyzePresenter implements AnalyzeOutputBoundary {
    private static final DecimalFormatSymbols SYMBOLS = DecimalFormatSymbols.getInstance(Locale.CANADA);
    private static final DecimalFormat NUMBER = new DecimalFormat("#,##0.##", SYMBOLS);
    private static final DecimalFormat PERCENT = new DecimalFormat("+0.00%;-0.00%", SYMBOLS);

    private final AnalyzeViewModel viewModel;

    public AnalyzePresenter(AnalyzeViewModel viewModel) {
        this.viewModel = viewModel;
    }

    @Override
    public void prepareSuccessView(AnalyzeOutputData outputData) {
        AnalyzeState state = viewModel.getState();
        state.setErrorMessage("");
        state.setHasResult(true);
        state.setCountryCode(outputData.getCountryCode());
        state.setCountryName(outputData.getCountryName());
        state.setIndicatorCode(outputData.getIndicatorCode());
        state.setIndicatorName(outputData.getIndicatorName());
        state.setUnit(outputData.getUnit());
        state.setYears(outputData.getYears());
        state.setValues(outputData.getValues());

        String unit = " " + outputData.getUnit();
        state.setMeanText(format(outputData.getMean()) + unit);
        state.setMedianText(format(outputData.getMedian()) + unit);
        state.setMinText(format(outputData.getMinValue()) + unit + " (" + outputData.getMinYear() + ")");
        state.setMaxText(format(outputData.getMaxValue()) + unit + " (" + outputData.getMaxYear() + ")");
        Double growth = outputData.getGrowthRate();
        state.setGrowthText(growth == null ? "not available" : PERCENT.format(growth) + " per year");

        viewModel.firePropertyChanged();
    }

    @Override
    public void prepareFailView(String errorMessage) {
        AnalyzeState state = viewModel.getState();
        state.setErrorMessage(errorMessage);
        viewModel.firePropertyChanged("error");
    }

    /**
     * Formats a number with thousands separators and at most two decimals.
     *
     * @param value the number
     * @return the formatted number
     */
    public static String format(double value) {
        return NUMBER.format(value);
    }
}
