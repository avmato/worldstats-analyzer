package interface_adapter.save_analysis;

import interface_adapter.ViewModel;

/**
 * The view model for the Save Analysis feature. It fires one of three property names:
 * {@link #SAVED}, {@link #CONFIRM_OVERWRITE} or {@link #ERROR}.
 */
public class SaveAnalysisViewModel extends ViewModel<SaveAnalysisState> {
    public static final String SAVED = "saved";
    public static final String CONFIRM_OVERWRITE = "confirm overwrite";
    public static final String ERROR = "error";

    public SaveAnalysisViewModel() {
        super("save analysis");
        setState(new SaveAnalysisState());
    }
}
