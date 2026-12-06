package interface_adapter.save_analysis;

/**
 * The state of the Save Analysis feature: the last message to show and, when the user must
 * confirm replacing an existing analysis, the title that is already used.
 */
public class SaveAnalysisState {
    private String message = "";
    private String errorMessage = "";
    private String titleToConfirm = "";

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public void setErrorMessage(String errorMessage) {
        this.errorMessage = errorMessage;
    }

    public String getTitleToConfirm() {
        return titleToConfirm;
    }

    public void setTitleToConfirm(String titleToConfirm) {
        this.titleToConfirm = titleToConfirm;
    }
}
