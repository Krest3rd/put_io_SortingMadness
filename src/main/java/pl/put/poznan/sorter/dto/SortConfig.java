package pl.put.poznan.sorter.dto;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

public final class SortConfig {

    public enum SortOrder {
        ASC, DESC
    }

    private final SortOrder order;
    private final String property;
    private final Integer maxIterations;

    public SortConfig() {
        this.order = SortOrder.ASC;
        this.maxIterations = Integer.MAX_VALUE;
        this.property = null;
    }

    @JsonCreator
    public SortConfig(
            @JsonProperty("order") SortOrder order,
            @JsonProperty("property") String property,
            @JsonProperty("maxIterations") Integer maxIterations) {
        this.order = order != null ? order : SortOrder.ASC;
        this.property = property;
        this.maxIterations = (maxIterations != null && maxIterations > 0)
                ? maxIterations
                : Integer.MAX_VALUE;
    }

    public SortOrder getOrder() {
        return order;
    }

    public String getProperty() {
        return property;
    }

    public Integer getMaxIterations() {
        return maxIterations;
    }

    public boolean hasIterationLimit() {
        return maxIterations != null && maxIterations >= 0;
    }

    @Override
    public String toString() {
        return "SortOptions{" +
                ", property='" + property + '\'' +
                ", order='" + order + '\'' +
                ", maxIterations=" + maxIterations +
                '}';
    }
}