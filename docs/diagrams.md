# Design Diagrams

All diagrams are written in [Mermaid](https://mermaid.js.org/), which GitHub renders directly.

## 1. Entities

```mermaid
classDiagram
    class Country {
        -String code
        -String name
        +getCode() String
        +getName() String
    }
    class Indicator {
        -String code
        -String name
        -String unit
        +getCode() String
        +getName() String
        +getUnit() String
    }
    class IndicatorCatalog {
        +Indicator LIFE_EXPECTANCY$
        +Indicator GDP_PER_CAPITA$
        +Indicator HEALTH_EXPENDITURE_PER_CAPITA$
        +Indicator INFANT_MORTALITY$
        +Indicator UNEMPLOYMENT$
        +all()$ List~Indicator~
        +findByCode(String)$ Optional~Indicator~
    }
    class DataPoint {
        -int year
        -double value
        +getYear() int
        +getValue() double
    }
    class TimeSeries {
        -Country country
        -Indicator indicator
        -List~DataPoint~ points
        +getPoints() List~DataPoint~
        +size() int
        +isEmpty() boolean
        +mean() double
        +median() double
        +min() DataPoint
        +max() DataPoint
        +hasGrowthRate() boolean
        +averageAnnualGrowthRate() double
    }
    class Analysis {
        -String title
        -TimeSeries series
        -LocalDateTime savedAt
        +getTitle() String
        +getSeries() TimeSeries
        +getSavedAt() LocalDateTime
    }
    TimeSeries --> Country
    TimeSeries --> Indicator
    TimeSeries "1" *-- "*" DataPoint
    Analysis --> TimeSeries
    IndicatorCatalog ..> Indicator
```

## 2. Use Case 1: Analyze Indicator (Clean Architecture layers)

Arrows point in the direction of the dependency. Every dependency crosses a layer boundary
inward, towards the use case and entities; the interactor only knows interfaces.

```mermaid
classDiagram
    direction LR
    class AnalyzeView {
        <<view>>
    }
    class AnalyzeController {
        <<interface adapter>>
        +execute(countryCode, indicatorCode, startYear, endYear)
    }
    class AnalyzePresenter {
        <<interface adapter>>
    }
    class AnalyzeViewModel {
        <<interface adapter>>
    }
    class AnalyzeInputBoundary {
        <<interface>>
        +execute(AnalyzeInputData)
    }
    class AnalyzeOutputBoundary {
        <<interface>>
        +prepareSuccessView(AnalyzeOutputData)
        +prepareFailView(String)
    }
    class AnalyzeDataAccessInterface {
        <<interface>>
        +getTimeSeries(countryCode, Indicator, startYear, endYear) TimeSeries
    }
    class AnalyzeInteractor {
        <<use case>>
    }
    class WorldBankDataAccessObject {
        <<data access>>
        +getCountries() List~Country~
    }
    AnalyzeView --> AnalyzeController
    AnalyzeView --> AnalyzeViewModel
    AnalyzeController --> AnalyzeInputBoundary
    AnalyzeInteractor ..|> AnalyzeInputBoundary
    AnalyzeInteractor --> AnalyzeOutputBoundary
    AnalyzeInteractor --> AnalyzeDataAccessInterface
    AnalyzePresenter ..|> AnalyzeOutputBoundary
    AnalyzePresenter --> AnalyzeViewModel
    WorldBankDataAccessObject ..|> AnalyzeDataAccessInterface
```

## 3. Use Case 2: Save and Load Analysis (Clean Architecture layers)

```mermaid
classDiagram
    direction LR
    class SaveAnalysisButton {
        <<view>>
    }
    class SavedAnalysesView {
        <<view>>
    }
    class SaveAnalysisController {
        <<interface adapter>>
    }
    class SaveAnalysisPresenter {
        <<interface adapter>>
    }
    class LoadAnalysisController {
        <<interface adapter>>
        +listSaved()
        +open(title)
    }
    class LoadAnalysisPresenter {
        <<interface adapter>>
    }
    class SaveAnalysisInteractor {
        <<use case>>
    }
    class LoadAnalysisInteractor {
        <<use case>>
    }
    class SaveAnalysisDataAccessInterface {
        <<interface>>
        +existsByTitle(String) boolean
        +save(Analysis)
    }
    class LoadAnalysisDataAccessInterface {
        <<interface>>
        +getAll() List~Analysis~
        +get(String) Analysis
    }
    class AnalyzeOutputBoundary {
        <<interface>>
    }
    class FileAnalysisDataAccessObject {
        <<data access>>
    }
    SaveAnalysisButton --> SaveAnalysisController
    SavedAnalysesView --> LoadAnalysisController
    SaveAnalysisController --> SaveAnalysisInteractor : via SaveAnalysisInputBoundary
    LoadAnalysisController --> LoadAnalysisInteractor : via LoadAnalysisInputBoundary
    SaveAnalysisInteractor --> SaveAnalysisDataAccessInterface
    SaveAnalysisInteractor --> SaveAnalysisPresenter : via SaveAnalysisOutputBoundary
    LoadAnalysisInteractor --> LoadAnalysisDataAccessInterface
    LoadAnalysisInteractor --> LoadAnalysisPresenter : via LoadAnalysisOutputBoundary
    LoadAnalysisPresenter --> AnalyzeOutputBoundary : reuses Analyze presenter
    FileAnalysisDataAccessObject ..|> SaveAnalysisDataAccessInterface
    FileAnalysisDataAccessObject ..|> LoadAnalysisDataAccessInterface
```

## 4. Sequence: Analyze Indicator

```mermaid
sequenceDiagram
    actor User
    participant View as AnalyzeView
    participant Controller as AnalyzeController
    participant Interactor as AnalyzeInteractor
    participant DAO as WorldBankDataAccessObject
    participant API as World Bank API
    participant Presenter as AnalyzePresenter
    participant VM as AnalyzeViewModel

    User->>View: choose country, indicator, years and click Analyze
    View->>Controller: execute(countryCode, indicatorCode, start, end)
    Controller->>Interactor: execute(AnalyzeInputData)
    Interactor->>Interactor: validate country, indicator and years
    alt input is invalid
        Interactor->>Presenter: prepareFailView(message)
    else input is valid
        Interactor->>DAO: getTimeSeries(country, indicator, start, end)
        DAO->>API: GET /country/{code}/indicator/{code}?date=start:end
        API-->>DAO: JSON
        DAO-->>Interactor: TimeSeries
        alt series is empty or the API failed
            Interactor->>Presenter: prepareFailView(message)
        else
            Interactor->>Interactor: AnalyzeOutputData.from(series)
            Interactor->>Presenter: prepareSuccessView(outputData)
        end
    end
    Presenter->>VM: update state, firePropertyChanged()
    VM-->>View: propertyChange
    View-->>User: table + summary statistics (or error dialog)
```

## 5. Sequence: Save Analysis

```mermaid
sequenceDiagram
    actor User
    participant Button as SaveAnalysisButton
    participant Controller as SaveAnalysisController
    participant Interactor as SaveAnalysisInteractor
    participant DAO as FileAnalysisDataAccessObject
    participant Presenter as SaveAnalysisPresenter
    participant VM as SaveAnalysisViewModel

    User->>Button: click Save Analysis, enter title
    Button->>Controller: execute(title, current analysis, overwrite=false)
    Controller->>Interactor: execute(SaveAnalysisInputData)
    alt no title or no analysis shown
        Interactor->>Presenter: prepareFailView(message)
    else title already used
        Interactor->>DAO: existsByTitle(title)
        DAO-->>Interactor: true
        Interactor->>Presenter: prepareConfirmOverwriteView(title)
        Presenter->>VM: fire "confirm overwrite"
        VM-->>Button: propertyChange
        Button->>User: Replace existing analysis?
        User->>Button: Yes
        Button->>Controller: execute(title, current analysis, overwrite=true)
        Controller->>Interactor: execute(SaveAnalysisInputData)
        Interactor->>DAO: save(Analysis)
        Interactor->>Presenter: prepareSuccessView(outputData)
    else new title
        Interactor->>DAO: existsByTitle(title)
        DAO-->>Interactor: false
        Interactor->>DAO: save(Analysis)
        DAO->>DAO: write saved_analyses.json
        Interactor->>Presenter: prepareSuccessView(outputData)
    end
    Presenter->>VM: fire "saved" / "error"
    VM-->>Button: propertyChange
    Button-->>User: confirmation or error dialog
```

## 6. Sequence: Load (list and open) Analysis

```mermaid
sequenceDiagram
    actor User
    participant AView as AnalyzeView
    participant SView as SavedAnalysesView
    participant Controller as LoadAnalysisController
    participant Interactor as LoadAnalysisInteractor
    participant DAO as FileAnalysisDataAccessObject
    participant Presenter as LoadAnalysisPresenter
    participant AP as AnalyzePresenter
    participant VMM as ViewManagerModel

    User->>AView: click Saved Analyses
    AView->>Controller: listSaved()
    Controller->>Interactor: listSaved()
    Interactor->>DAO: getAll()
    DAO-->>Interactor: List of Analysis
    Interactor->>Interactor: sort newest first, build summaries
    Interactor->>Presenter: prepareListView(summaries)
    Presenter->>VMM: show "saved analyses"
    VMM-->>SView: shown with the list

    User->>SView: select an analysis, click Open
    SView->>Controller: open(title)
    Controller->>Interactor: open(LoadAnalysisInputData)
    Interactor->>DAO: get(title)
    DAO-->>Interactor: Analysis
    Interactor->>Interactor: AnalyzeOutputData.from(series)
    Interactor->>Presenter: prepareOpenView(title, outputData)
    Presenter->>AP: prepareSuccessView(outputData)
    Presenter->>VMM: show "analyze"
    VMM-->>AView: shown with the saved data and statistics
```
