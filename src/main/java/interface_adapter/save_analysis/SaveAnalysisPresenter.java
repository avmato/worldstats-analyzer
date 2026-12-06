package interface_adapter.save_analysis;

import use_case.save_analysis.SaveAnalysisOutputBoundary;
import use_case.save_analysis.SaveAnalysisOutputData;

/**
 * The presenter for the Save Analysis use case.
 */
public class SaveAnalysisPresenter implements SaveAnalysisOutputBoundary {
    private final SaveAnalysisViewModel viewModel;

    public SaveAnalysisPresenter(SaveAnalysisViewModel viewModel) {
        this.viewModel = viewModel;
    }

    @Override
    public void prepareSuccessView(SaveAnalysisOutputData outputData) {
        SaveAnalysisState state = viewModel.getState();
        state.setMessage("Saved \"" + outputData.getTitle() + "\".");
        state.setErrorMessage("");
        state.setTitleToConfirm("");
        viewModel.firePropertyChanged(SaveAnalysisViewModel.SAVED);
    }

    @Override
    public void prepareConfirmOverwriteView(String title) {
        SaveAnalysisState state = viewModel.getState();
        state.setTitleToConfirm(title);
        viewModel.firePropertyChanged(SaveAnalysisViewModel.CONFIRM_OVERWRITE);
    }

    @Override
    public void prepareFailView(String errorMessage) {
        SaveAnalysisState state = viewModel.getState();
        state.setErrorMessage(errorMessage);
        viewModel.firePropertyChanged(SaveAnalysisViewModel.ERROR);
    }
}
