package view;

import interface_adapter.analyze.AnalyzeController;
import interface_adapter.analyze.AnalyzePresenter;
import interface_adapter.analyze.AnalyzeState;
import interface_adapter.analyze.AnalyzeViewModel;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.SwingWorker;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.time.Year;
import java.util.List;
import java.util.Map;

/**
 * The view where the user chooses a country, an indicator and a range of years, and sees
 * the data points and summary statistics (Use Case 1: Analyze Indicator).
 */
public class AnalyzeView extends JPanel implements PropertyChangeListener {
    private final AnalyzeViewModel viewModel;
    private AnalyzeController controller;

    private final JComboBox<String> countryBox = new JComboBox<>();
    private final JComboBox<String> indicatorBox = new JComboBox<>();
    private final JTextField startYearField = new JTextField("2000", 5);
    private final JTextField endYearField = new JTextField(String.valueOf(Year.now().getValue() - 1), 5);
    private final JButton analyzeButton = new JButton("Analyze");

    private final JLabel titleLabel = new JLabel("Choose a country and an indicator, then click Analyze.");
    private final DefaultTableModel tableModel = new DefaultTableModel(new Object[]{"Year", "Value"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JLabel meanLabel = new JLabel("-");
    private final JLabel medianLabel = new JLabel("-");
    private final JLabel minLabel = new JLabel("-");
    private final JLabel maxLabel = new JLabel("-");
    private final JLabel growthLabel = new JLabel("-");

    /** Buttons for actions on the current result (for example "Save Analysis") go here. */
    private final JPanel actionsPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));

    public AnalyzeView(AnalyzeViewModel viewModel) {
        this.viewModel = viewModel;
        viewModel.addPropertyChangeListener(this);

        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        for (String name : viewModel.getCountryOptions().keySet()) {
            countryBox.addItem(name);
        }
        for (String name : viewModel.getIndicatorOptions().keySet()) {
            indicatorBox.addItem(name);
        }

        JPanel form = new JPanel(new FlowLayout(FlowLayout.LEFT));
        form.add(new JLabel("Country:"));
        form.add(countryBox);
        form.add(new JLabel("Indicator:"));
        form.add(indicatorBox);
        form.add(new JLabel("From:"));
        form.add(startYearField);
        form.add(new JLabel("To:"));
        form.add(endYearField);
        form.add(analyzeButton);

        JPanel top = new JPanel(new BorderLayout());
        top.add(form, BorderLayout.NORTH);
        titleLabel.setFont(titleLabel.getFont().deriveFont(Font.BOLD, 14f));
        top.add(titleLabel, BorderLayout.SOUTH);

        JTable table = new JTable(tableModel);
        JScrollPane tableScroll = new JScrollPane(table);

        JPanel stats = new JPanel(new GridLayout(5, 2, 10, 4));
        stats.setBorder(BorderFactory.createTitledBorder("Summary statistics"));
        stats.add(new JLabel("Mean:"));
        stats.add(meanLabel);
        stats.add(new JLabel("Median:"));
        stats.add(medianLabel);
        stats.add(new JLabel("Minimum:"));
        stats.add(minLabel);
        stats.add(new JLabel("Maximum:"));
        stats.add(maxLabel);
        stats.add(new JLabel("Average annual growth:"));
        stats.add(growthLabel);

        JPanel bottom = new JPanel(new BorderLayout());
        bottom.add(stats, BorderLayout.CENTER);
        bottom.add(actionsPanel, BorderLayout.SOUTH);

        add(top, BorderLayout.NORTH);
        add(tableScroll, BorderLayout.CENTER);
        add(bottom, BorderLayout.SOUTH);

        analyzeButton.addActionListener(event -> analyze());
    }

    public String getViewName() {
        return viewModel.getViewName();
    }

    public void setAnalyzeController(AnalyzeController controller) {
        this.controller = controller;
    }

    /**
     * Adds a button to the area below the statistics, for actions on the current result.
     *
     * @param button the button to add
     */
    public void addActionButton(JButton button) {
        actionsPanel.add(button);
    }

    private void analyze() {
        Map<String, String> countries = viewModel.getCountryOptions();
        Map<String, String> indicators = viewModel.getIndicatorOptions();
        String countryCode = countries.get((String) countryBox.getSelectedItem());
        String indicatorCode = indicators.get((String) indicatorBox.getSelectedItem());
        String startYear = startYearField.getText();
        String endYear = endYearField.getText();

        analyzeButton.setEnabled(false);
        analyzeButton.setText("Loading...");
        // The API call can take a few seconds, so it runs off the Swing event thread.
        new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() {
                controller.execute(countryCode, indicatorCode, startYear, endYear);
                return null;
            }

            @Override
            protected void done() {
                analyzeButton.setEnabled(true);
                analyzeButton.setText("Analyze");
            }
        }.execute();
    }

    @Override
    public void propertyChange(PropertyChangeEvent evt) {
        AnalyzeState state = (AnalyzeState) evt.getNewValue();
        boolean isError = "error".equals(evt.getPropertyName());
        SwingUtilities.invokeLater(() -> {
            if (isError) {
                JOptionPane.showMessageDialog(this, state.getErrorMessage(),
                        "Cannot analyze", JOptionPane.ERROR_MESSAGE);
            } else {
                showResult(state);
            }
        });
    }

    private void showResult(AnalyzeState state) {
        titleLabel.setText(state.getIndicatorName() + " — " + state.getCountryName()
                + " (" + state.getUnit() + ")");
        tableModel.setRowCount(0);
        List<Integer> years = state.getYears();
        List<Double> values = state.getValues();
        for (int i = 0; i < years.size(); i++) {
            tableModel.addRow(new Object[]{years.get(i), AnalyzePresenter.format(values.get(i))});
        }
        meanLabel.setText(state.getMeanText());
        medianLabel.setText(state.getMedianText());
        minLabel.setText(state.getMinText());
        maxLabel.setText(state.getMaxText());
        growthLabel.setText(state.getGrowthText());
    }
}
