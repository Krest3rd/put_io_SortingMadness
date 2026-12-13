package pl.put.poznan.sorter.dto;

import java.util.List;

public class SortResponse {

    private List<AlgorithmResult> results;

    public SortResponse() {
    }

    public SortResponse(List<AlgorithmResult> results) {
        this.results = results;
    }

    public List<AlgorithmResult> getResults() {
        return results;
    }

    public void setResults(List<AlgorithmResult> results) {
        this.results = results;
    }
}