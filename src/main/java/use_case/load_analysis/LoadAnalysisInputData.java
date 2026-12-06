package use_case.load_analysis;

/**
 * The input for opening a saved analysis: its title.
 */
public class LoadAnalysisInputData {
    private final String title;

    public LoadAnalysisInputData(String title) {
        this.title = title;
    }

    public String getTitle() {
        return title;
    }
}
