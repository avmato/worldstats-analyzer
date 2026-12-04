package app;

import data_access.WorldBankDataAccessObject;
import entity.Country;
import entity.Indicator;
import entity.IndicatorCatalog;
import interface_adapter.ViewManagerModel;
import interface_adapter.analyze.AnalyzeController;
import interface_adapter.analyze.AnalyzePresenter;
import interface_adapter.analyze.AnalyzeViewModel;
import use_case.DataAccessException;
import use_case.analyze.AnalyzeInputBoundary;
import use_case.analyze.AnalyzeInteractor;
import use_case.analyze.AnalyzeOutputBoundary;
import view.AnalyzeView;
import view.ViewManager;

import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.WindowConstants;
import java.awt.CardLayout;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Builds the application: creates the views, view models, use cases and data access objects
 * and connects them. Each use case is added with its own add... method.
 */
public class AppBuilder {
    /** Used for the country drop-down if the World Bank API cannot be reached at start-up. */
    private static final List<Country> FALLBACK_COUNTRIES = List.of(
            new Country("BRA", "Brazil"),
            new Country("CAN", "Canada"),
            new Country("CHN", "China"),
            new Country("DEU", "Germany"),
            new Country("IND", "India"),
            new Country("JPN", "Japan"),
            new Country("NGA", "Nigeria"),
            new Country("TUR", "Turkiye"),
            new Country("GBR", "United Kingdom"),
            new Country("USA", "United States"));

    private final JPanel cardPanel = new JPanel();
    private final CardLayout cardLayout = new CardLayout();
    private final ViewManagerModel viewManagerModel = new ViewManagerModel();

    private final WorldBankDataAccessObject worldBankDataAccess = new WorldBankDataAccessObject();

    private AnalyzeViewModel analyzeViewModel;
    private AnalyzeView analyzeView;

    public AppBuilder() {
        cardPanel.setLayout(cardLayout);
        new ViewManager(cardPanel, cardLayout, viewManagerModel);
    }

    /**
     * Adds the Analyze view, filling its drop-downs with countries and indicators.
     */
    public AppBuilder addAnalyzeView() {
        analyzeViewModel = new AnalyzeViewModel();
        analyzeViewModel.setCountryOptions(countryOptions());
        Map<String, String> indicators = new LinkedHashMap<>();
        for (Indicator indicator : IndicatorCatalog.all()) {
            indicators.put(indicator.getName(), indicator.getCode());
        }
        analyzeViewModel.setIndicatorOptions(indicators);

        analyzeView = new AnalyzeView(analyzeViewModel);
        cardPanel.add(analyzeView, analyzeView.getViewName());
        return this;
    }

    /**
     * Adds Use Case 1: Analyze Indicator. Call after {@link #addAnalyzeView()}.
     */
    public AppBuilder addAnalyzeUseCase() {
        AnalyzeOutputBoundary presenter = new AnalyzePresenter(analyzeViewModel);
        AnalyzeInputBoundary interactor = new AnalyzeInteractor(worldBankDataAccess, presenter);
        analyzeView.setAnalyzeController(new AnalyzeController(interactor));
        return this;
    }

    /**
     * Creates the application window, showing the Analyze view first.
     */
    public JFrame build() {
        JFrame frame = new JFrame("WorldStats Analyzer — Health & Wellbeing");
        frame.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        frame.add(cardPanel);

        viewManagerModel.setState(analyzeView.getViewName());
        viewManagerModel.firePropertyChanged();

        frame.setSize(900, 650);
        frame.setLocationRelativeTo(null);
        return frame;
    }

    private Map<String, String> countryOptions() {
        List<Country> countries;
        try {
            countries = worldBankDataAccess.getCountries();
        } catch (DataAccessException e) {
            countries = FALLBACK_COUNTRIES;
        }
        Map<String, String> options = new LinkedHashMap<>();
        for (Country country : countries) {
            options.put(country.getName(), country.getCode());
        }
        return options;
    }
}
