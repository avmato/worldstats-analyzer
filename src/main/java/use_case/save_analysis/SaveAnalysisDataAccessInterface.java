package use_case.save_analysis;

import entity.Analysis;
import use_case.DataAccessException;

/**
 * The data the Save Analysis use case needs. Implemented in the data access layer
 * (for example by a class that writes a JSON file).
 */
public interface SaveAnalysisDataAccessInterface {

    /**
     * Returns whether an analysis with this title has been saved.
     *
     * @param title the title
     * @return true if the title is already used
     * @throws DataAccessException if the saved analyses cannot be read
     */
    boolean existsByTitle(String title) throws DataAccessException;

    /**
     * Saves an analysis, replacing any saved analysis with the same title.
     *
     * @param analysis the analysis to save
     * @throws DataAccessException if the analysis cannot be stored
     */
    void save(Analysis analysis) throws DataAccessException;
}
