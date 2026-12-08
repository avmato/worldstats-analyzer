# WorldStats Analyzer

## Team Information

### Team Members
- Mehmet Burak Gonul
- Elif Cakici

TUT0401 – Group 29 (BA2220)

---

## Project Description

### Domain

**Data Analysis — Health & Wellbeing**

*Guiding question: as countries get richer, do people live healthier lives?*

WorldStats Analyzer is a Java Swing desktop application for exploring public health and
wellbeing data published by the World Bank. A user picks a country, an indicator (life
expectancy, GDP per capita, health expenditure per capita, infant mortality or unemployment) and
a range of years. The application downloads the
matching data from the World Bank Indicators API, shows it in a table, and computes summary
statistics such as the mean, median, minimum, maximum and average annual growth rate. Users can
save an analysis to their computer and reopen it later without downloading the data again.

**Specification (for noun–verb analysis).**
A *user* chooses a *country* and an *indicator* and enters a *start year* and an *end year*. The
system *fetches* the indicator's yearly *data points* for that country and builds a *time series*.
The system *computes* *summary statistics* for the time series and *displays* them together with
the data points. The user can *save* the result as an *analysis* with a *title*. The system *stores*
saved analyses in a local file. The user can *view* a list of saved analyses and *open* one to see
its data and statistics again.

---

## User Stories

### User Story 1 — Analyze an indicator (Mehmet)
As a user, I want to choose a country, an indicator and a range of years so that I can see the
yearly values in a table together with summary statistics (mean, median, minimum, maximum and
average annual growth).

### User Story 2 — Save and reopen analyses (Elif)
As a user, I want to save an analysis I have made and later open it from a list of saved analyses
so that I can come back to my results without searching for the data again.

### Future User Stories (not part of the MVP)
- As a user, I want to compare two countries on the same indicator in a line chart so that I can
  see how they differ over time.
- As a user, I want to export an analysis to a CSV file so that I can use it in other tools.
- As a user, I want to delete a saved analysis so that my list stays organized.

---

## Use Cases

### Use Case 1: Analyze Indicator
**Lead:** Mehmet Burak Gonul

**Main Flow:**
1. The user selects a country and an indicator from drop-down lists.
2. The user enters a start year and an end year and clicks **Analyze**.
3. The system requests the indicator's data for that country and range of years from the World
   Bank API.
4. The system builds a time series from the returned data points (years with no value are skipped).
5. The system computes the mean, median, minimum, maximum and average annual growth rate.
6. The system shows the data points in a table and the summary statistics below the table.

**Alternative Flows:**
- 2a. The start year is after the end year, or a year is not a number: the system shows an error
  message and nothing is fetched.
- 3a. The API cannot be reached: the system shows a "could not load data" error message.
- 4a. The API returns no values for the chosen range: the system shows a "no data available"
  message.

### Use Case 2: Save and Load Analysis
**Lead:** Elif Cakici

**Main Flow (save):**
1. After an analysis is shown (Use Case 1), the user clicks **Save Analysis**.
2. The system asks for a title for the analysis.
3. The user enters a title and confirms.
4. The system stores the analysis (title, country, indicator, data points, date saved) in a local
   JSON file.
5. The system shows a confirmation message.

**Main Flow (load):**
1. The user opens the **Saved Analyses** view.
2. The system shows a list of saved analyses (title, country, indicator, date saved).
3. The user selects an analysis and clicks **Open**.
4. The system loads the analysis from the file and shows its data points and summary statistics
   in the same way as Use Case 1, without calling the API.

**Alternative Flows:**
- Save 3a. The title is empty: the system shows an error message and asks again.
- Save 3b. An analysis with the same title exists: the system asks whether to overwrite it.
- Load 2a. No analyses have been saved yet: the system shows "No saved analyses".
- Load 4a. The file cannot be read: the system shows an error message.

---

## Minimal Viable Product (MVP)

| Team Member        | MVP Use Case                          |
|--------------------|---------------------------------------|
| Mehmet Burak Gonul | Use Case 1: Analyze Indicator         |
| Elif Cakici        | Use Case 2: Save and Load Analysis    |

"Taking the lead" means writing most of the use case's interactor and its input/output boundary
and data objects, its controller, presenter and view model, the part of the UI that triggers it,
and its unit tests.

---

## Entities

### Country
- **Instance variables:** `code: String` (ISO3, e.g. "CAN"), `name: String`
- **Methods:** getters, `equals`/`hashCode` (by code)

### Indicator
- **Instance variables:** `code: String` (e.g. "SP.DYN.LE00.IN"), `name: String`, `unit: String`
- **Methods:** getters

### DataPoint
- **Instance variables:** `year: int`, `value: double`
- **Methods:** getters

### TimeSeries
- **Instance variables:** `country: Country`, `indicator: Indicator`, `points: List<DataPoint>`
  (sorted by year)
- **Methods:** `getPoints()`, `size()`, `isEmpty()`, `mean()`, `median()`, `min()`, `max()`,
  `hasGrowthRate()`, `averageAnnualGrowthRate()` (compound rate between the first and last year)

### Analysis
- **Instance variables:** `title: String`, `series: TimeSeries`, `savedAt: LocalDateTime`
- **Methods:** getters

### IndicatorCatalog
The health and wellbeing indicators the application supports (`all()`, `findByCode(code)`):

| Name                          | Code                | Unit                   |
|-------------------------------|---------------------|------------------------|
| Life expectancy at birth      | `SP.DYN.LE00.IN`    | years                  |
| GDP per capita                | `NY.GDP.PCAP.CD`    | current US$            |
| Health expenditure per capita | `SH.XPD.CHEX.PC.CD` | current US$            |
| Infant mortality rate         | `SP.DYN.IMRT.IN`    | per 1,000 live births  |
| Unemployment rate             | `SL.UEM.TOTL.ZS`    | % of labour force      |

---

## API Usage

**API Name:** World Bank Indicators API (v2). Free, no API key needed.

**Documentation:** <https://datahelpdesk.worldbank.org/knowledgebase/articles/889392-about-the-indicators-api-documentation>

**How it is used in the program:**
- Getting the list of countries for the drop-down:
  `https://api.worldbank.org/v2/country?format=json&per_page=400`
  (entries whose `region.value` is `"Aggregates"`, such as "World", are filtered out).
- Getting the yearly values of an indicator for a country (Use Case 1):
  `https://api.worldbank.org/v2/country/{countryCode}/indicator/{indicatorCode}?format=json&date={start}:{end}&per_page=200`
- The JSON response is an array: element `[0]` holds paging information and element `[1]` holds
  the data points, each with `date` (the year) and `value` (may be `null`).
- All API calls are made by a data access class in the data-access layer, behind an interface
  that the Use Case 1 interactor depends on. This keeps the interactor testable with a fake data
  source.

**Called successfully:** ☑ Countries endpoint ☑ Indicator endpoint (implemented in
`WorldBankDataAccessObject`)

**Data persistence:** saved analyses are written to `saved_analyses.json` in the project folder by
a file data access class in the data-access layer (Use Case 2).

---

## Progress

| Part                                   | Status          |
|----------------------------------------|-----------------|
| Entities + tests                       | ✅ Done         |
| World Bank API data access + tests     | ✅ Done         |
| Use Case 1: Analyze Indicator + tests  | ✅ Done         |
| Use Case 2: Save and Load Analysis     | ✅ Done         |
| File data access (JSON) + tests        | ✅ Done         |

---

## Design Diagrams

The UML class diagram and one sequence diagram per MVP use case are in
[`docs/diagrams.md`](docs/diagrams.md) (Mermaid, rendered by GitHub).

---

## How to Run
1. Install JDK 17 or later and open the project in IntelliJ IDEA as a Maven project.
2. Run `app.Main`.
3. An internet connection is needed for **Analyze**; saved analyses can be opened offline.

To run the tests with a coverage report: `mvn test`, then open `target/site/jacoco/index.html`.

---

## Code Quality

- **Checkstyle:** our style rules are in [`checkstyle.xml`](checkstyle.xml) (imports, naming, braces,
  whitespace, line length, Javadoc on public types, and common bugs such as `equals` without
  `hashCode`). Run it locally with `mvn checkstyle:check`.
- **Continuous integration:** [`.github/workflows/ci.yml`](.github/workflows/ci.yml) runs on every pull
  request and on `main`: it builds the project, runs all unit tests with a JaCoCo coverage report,
  and runs Checkstyle. A pull request is only merged when this check is green.
- **Pull requests and reviews:** all work after the initial setup goes through a pull request that
  the other team member reviews before merging (see the Pull requests tab).
- **Tests:** unit tests cover every interactor, the entities and both data access classes
  (goal: 100% line coverage of the entity and use case layers).

---

## Notes

### Package structure (Clean Architecture)
```
src/main/java/
  entity/            Country, Indicator, IndicatorCatalog, DataPoint, TimeSeries, Analysis
  use_case/
    DataAccessException
    analyze/         Use Case 1 (Mehmet): interactor, input/output boundaries, data objects,
                     data access interface
    save_analysis/   Use Case 2 (Elif): save interactor, boundaries, data objects, data access interface
    load_analysis/   Use Case 2 (Elif): list/open interactor, boundaries, data objects,
                     data access interface
  interface_adapter/ ViewModel, ViewManagerModel
    analyze/         AnalyzeController, AnalyzePresenter, AnalyzeState, AnalyzeViewModel
    save_analysis/   SaveAnalysisController, SaveAnalysisPresenter, SaveAnalysisState, SaveAnalysisViewModel
    load_analysis/   LoadAnalysisController, LoadAnalysisPresenter, SavedAnalysesState,
                     SavedAnalysesViewModel
  data_access/       WorldBankDataAccessObject (API), FileAnalysisDataAccessObject (JSON file)
  view/              ViewManager, AnalyzeView, SaveAnalysisButton, SavedAnalysesView
  app/               Main, AppBuilder
src/test/java/       unit tests (goal: 100% line coverage of entity and use_case)
```

### Workflow
- Every change goes through a pull request that the other team member reviews before merging.
- Update this README in the same pull request when a change affects it.
