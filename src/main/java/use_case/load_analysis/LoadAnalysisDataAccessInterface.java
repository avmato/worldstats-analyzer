package use_case.load_analysis;

import entity.Analysis;
import use_case.DataAccessException;

import java.util.List;

/**
 * The data the Load Analysis use case needs. Implemented in the data access layer.
 */
public interface LoadAnalysisDataAccessInterface {

    /**
     * Returns every saved analysis.
     *
     * @return the saved analyses, in no particular order
     * @throws DataAccessException if the saved analyses cannot be read
     */
    List<Analysis> getAll() throws DataAccessException;

    /**
     * Returns the saved analysis with this title.
     *
     * @param title the title
     * @return the analysis, or null if there is none with this title
     * @throws DataAccessException if the saved analyses cannot be read
     */
    Analysis get(String title) throws DataAccessException;
}
