package pl.put.poznan.sorter.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;

public class AlgorithmResult {

    private String algorithm;

    @JsonProperty("sorted_data")
    private List<Object> sortedData;

    @JsonProperty("execution_time_ms")
    private double executionTimeMs;

    @JsonProperty("iterations_used")
    private long iterationsUsed;

    @JsonProperty("limit_reached")
    private boolean limitReached;

    public AlgorithmResult() {
    }

    public AlgorithmResult(String algorithm, List<Object> sortedData,
            double executionTimeMs, long iterationsUsed, boolean limitReached) {
        this.algorithm = algorithm;
        this.sortedData = sortedData;
        this.executionTimeMs = executionTimeMs;
        this.iterationsUsed = iterationsUsed;
        this.limitReached = limitReached;
    }

    public String getAlgorithm() {
        return algorithm;
    }

    public void setAlgorithm(String algorithm) {
        this.algorithm = algorithm;
    }

    public List<Object> getSortedData() {
        return sortedData;
    }

    public void setSortedData(List<Object> sortedData) {
        this.sortedData = sortedData;
    }

    public double getExecutionTimeMs() {
        return executionTimeMs;
    }

    public void setExecutionTimeMs(double executionTimeMs) {
        this.executionTimeMs = executionTimeMs;
    }

    public long getIterationsUsed() {
        return iterationsUsed;
    }

    public void setIterationsUsed(long iterationsUsed) {
        this.iterationsUsed = iterationsUsed;
    }

    public boolean isLimitReached() {
        return limitReached;
    }

    public void setLimitReached(boolean limitReached) {
        this.limitReached = limitReached;
    }
}