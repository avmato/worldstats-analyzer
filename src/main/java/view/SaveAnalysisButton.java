package view;

import interface_adapter.analyze.AnalyzeState;
import interface_adapter.analyze.AnalyzeViewModel;
import interface_adapter.save_analysis.SaveAnalysisController;
import interface_adapter.save_analysis.SaveAnalysisState;
import interface_adapter.save_analysis.SaveAnalysisViewModel;

import javax.swing.JButton;
import javax.swing.JOptionPane;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;

/**
 * The "Save Analysis" button shown below the results in the Analyze view (Use Case 2: Save).
 * It asks for a title, runs the Save Analysis use case for the analysis currently shown,
 * and shows the result.
 */
public class SaveAnalysisButton extends JButton implements PropertyChangeListener {
    private final AnalyzeViewModel analyzeViewModel;
    private final SaveAnalysisController controller;
    private String lastTitle = "";

    public SaveAnalysisButton(AnalyzeViewModel analyzeViewModel, SaveAnalysisViewModel saveViewModel,
                              SaveAnalysisController controller) {
        super("Save Analysis");
        this.analyzeViewModel = analyzeViewModel;
        this.controller = controller;
        saveViewModel.addPropertyChangeListener(this);
        addActionListener(event -> askForTitleAndSave());
    }

    private void askForTitleAndSave() {
        AnalyzeState current = analyzeViewModel.getState();
        String suggestion = current.hasResult()
                ? current.getCountryName() + " - " + current.getIndicatorName()
                : "";
        String title = (String) JOptionPane.showInputDialog(this, "Title for this analysis:",
                "Save Analysis", JOptionPane.PLAIN_MESSAGE, null, null, suggestion);
        if (title != null) {
            save(title, false);
        }
    }

    private void save(String title, boolean overwrite) {
        lastTitle = title;
        AnalyzeState current = analyzeViewModel.getState();
        controller.execute(title, current.getCountryCode(), current.getCountryName(),
                current.getIndicatorCode(), current.getYears(), current.getValues(), overwrite);
    }

    @Override
    public void propertyChange(PropertyChangeEvent evt) {
        SaveAnalysisState state = (SaveAnalysisState) evt.getNewValue();
        switch (evt.getPropertyName()) {
            case SaveAnalysisViewModel.SAVED:
                JOptionPane.showMessageDialog(this, state.getMessage(), "Saved", JOptionPane.INFORMATION_MESSAGE);
                break;
            case SaveAnalysisViewModel.CONFIRM_OVERWRITE:
                int choice = JOptionPane.showConfirmDialog(this,
                        "An analysis called \"" + state.getTitleToConfirm() + "\" already exists. Replace it?",
                        "Replace analysis?", JOptionPane.YES_NO_OPTION);
                if (choice == JOptionPane.YES_OPTION) {
                    save(lastTitle, true);
                }
                break;
            case SaveAnalysisViewModel.ERROR:
                JOptionPane.showMessageDialog(this, state.getErrorMessage(), "Cannot save",
                        JOptionPane.ERROR_MESSAGE);
                break;
            default:
                break;
        }
    }
}
