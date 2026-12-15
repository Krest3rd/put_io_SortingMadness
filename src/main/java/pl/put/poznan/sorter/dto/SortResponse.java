package pl.put.poznan.sorter.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import java.util.List;
import java.util.Map;

@JsonInclude(JsonInclude.Include.NON_EMPTY)
public class SortResponse {

    private List<AlgorithmResult> results;
    private Map<String, String> skippedAlgorithms;

    public SortResponse() {
    }

    public SortResponse(List<AlgorithmResult> results, Map<String, String> skippedAlgorithms) {
        this.results = results;
        this.skippedAlgorithms = skippedAlgorithms;
    }

    public List<AlgorithmResult> getResults() {
        return results;
    }

    public void setResults(List<AlgorithmResult> results) {
        this.results = results;
    }

    public Map<String, String> getSkippedAlgorithms() {
        return skippedAlgorithms;
    }

    public void setSkippedAlgorithms(Map<String, String> skippedAlgorithms) {
        this.skippedAlgorithms = skippedAlgorithms;
    }
}