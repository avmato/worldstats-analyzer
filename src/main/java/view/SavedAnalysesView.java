package view;

import interface_adapter.load_analysis.LoadAnalysisController;
import interface_adapter.load_analysis.SavedAnalysesState;
import interface_adapter.load_analysis.SavedAnalysesViewModel;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;

/**
 * The view listing saved analyses, where the user can open one (Use Case 2: Load).
 */
public class SavedAnalysesView extends JPanel implements PropertyChangeListener {
    private final SavedAnalysesViewModel viewModel;
    private LoadAnalysisController controller;
    private Runnable onBack = () -> { };

    private final DefaultTableModel tableModel =
            new DefaultTableModel(new Object[]{"Title", "Country", "Indicator", "Saved"}, 0) {
                @Override
                public boolean isCellEditable(int row, int column) {
                    return false;
                }
            };
    private final JTable table = new JTable(tableModel);
    private final JLabel emptyLabel = new JLabel("No saved analyses yet.");

    public SavedAnalysesView(SavedAnalysesViewModel viewModel) {
        this.viewModel = viewModel;
        viewModel.addPropertyChangeListener(this);

        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JLabel heading = new JLabel("Saved analyses");
        heading.setFont(heading.getFont().deriveFont(Font.BOLD, 16f));
        JPanel top = new JPanel(new BorderLayout());
        top.add(heading, BorderLayout.NORTH);
        top.add(emptyLabel, BorderLayout.SOUTH);

        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JButton backButton = new JButton("Back");
        JButton openButton = new JButton("Open");
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttons.add(backButton);
        buttons.add(openButton);

        add(top, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(buttons, BorderLayout.SOUTH);

        openButton.addActionListener(event -> openSelected());
        backButton.addActionListener(event -> onBack.run());
    }

    public String getViewName() {
        return viewModel.getViewName();
    }

    public void setLoadAnalysisController(LoadAnalysisController controller) {
        this.controller = controller;
    }

    /**
     * Sets what happens when the user clicks Back (normally: show the Analyze view).
     *
     * @param onBack the action to run
     */
    public void setOnBack(Runnable onBack) {
        this.onBack = onBack;
    }

    private void openSelected() {
        int row = table.getSelectedRow();
        String title = row < 0 ? null : (String) tableModel.getValueAt(row, 0);
        controller.open(title);
    }

    @Override
    public void propertyChange(PropertyChangeEvent evt) {
        SavedAnalysesState state = (SavedAnalysesState) evt.getNewValue();
        if ("error".equals(evt.getPropertyName())) {
            JOptionPane.showMessageDialog(this, state.getErrorMessage(), "Saved analyses",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }
        tableModel.setRowCount(0);
        for (SavedAnalysesState.Row row : state.getRows()) {
            tableModel.addRow(new Object[]{row.getTitle(), row.getCountry(), row.getIndicator(), row.getSavedAt()});
        }
        emptyLabel.setVisible(state.getRows().isEmpty());
    }
}
