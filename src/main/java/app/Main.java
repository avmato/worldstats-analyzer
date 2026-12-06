package app;

import javax.swing.JFrame;
import javax.swing.SwingUtilities;

/**
 * Starts WorldStats Analyzer.
 */
public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame frame = new AppBuilder()
                    .addAnalyzeView()
                    .addSavedAnalysesView()
                    .addAnalyzeUseCase()
                    .addSaveAnalysisUseCase()
                    .addLoadAnalysisUseCase()
                    .build();
            frame.setVisible(true);
        });
    }
}
