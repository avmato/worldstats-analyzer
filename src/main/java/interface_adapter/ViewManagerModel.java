package interface_adapter;

/**
 * Keeps track of which view is currently shown. Its state is the name of the active view.
 */
public class ViewManagerModel extends ViewModel<String> {

    public ViewManagerModel() {
        super("view manager");
        setState("");
    }
}
