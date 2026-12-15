package pl.put.poznan.sorter.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import java.util.List;
import java.util.Map;

/**
 * Response payload returned by the sorting API containing execution results
 * and optional information about algorithms skipped in {@code all} mode.
 */
@JsonInclude(JsonInclude.Include.NON_EMPTY)
public class SortResponse {

    private List<AlgorithmResult> results;
    private Map<String, String> skippedAlgorithms;

    /**
     * Creates an empty {@code SortResponse}.
     */
    public SortResponse() {
    }

    /**
     * Creates a {@code SortResponse} with algorithm results.
     *
     * @param results list of sorting execution results
     */
    public SortResponse(List<AlgorithmResult> results) {
        this.results = results;
    }

    /**
     * Creates a {@code SortResponse} with algorithm results and skipped algorithms.
     *
     * @param results           list of sorting execution results
     * @param skippedAlgorithms map of skipped algorithm names to skip reasons
     */
    public SortResponse(List<AlgorithmResult> results, Map<String, String> skippedAlgorithms) {
        this.results = results;
        this.skippedAlgorithms = skippedAlgorithms;
    }

    /**
     * Returns the sorting results.
     *
     * @return list of algorithm results
     */
    public List<AlgorithmResult> getResults() {
        return results;
    }

    /**
     * Sets the sorting results.
     *
     * @param results list of algorithm results
     */
    public void setResults(List<AlgorithmResult> results) {
        this.results = results;
    }

    /**
     * Returns skipped algorithms and their skip reasons.
     *
     * @return map of algorithm name to skip reason, or {@code null} if none
     */
    public Map<String, String> getSkippedAlgorithms() {
        return skippedAlgorithms;
    }

    /**
     * Sets skipped algorithms and their skip reasons.
     *
     * @param skippedAlgorithms map of algorithm name to skip reason
     */
    public void setSkippedAlgorithms(Map<String, String> skippedAlgorithms) {
        this.skippedAlgorithms = skippedAlgorithms;
    }
}