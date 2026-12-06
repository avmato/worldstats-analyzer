package interface_adapter.load_analysis;

import interface_adapter.ViewModel;

/**
 * The view model for the Saved Analyses view.
 */
public class SavedAnalysesViewModel extends ViewModel<SavedAnalysesState> {
    public static final String VIEW_NAME = "saved analyses";

    public SavedAnalysesViewModel() {
        super(VIEW_NAME);
        setState(new SavedAnalysesState());
    }
}
