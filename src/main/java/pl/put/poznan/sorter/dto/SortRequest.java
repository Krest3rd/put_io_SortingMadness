package pl.put.poznan.sorter.dto;

import java.util.List;

/**
 * Request payload for sorting data using either a {@code specialMode}
 * ({@code "all"} or {@code "auto"})
 * or an explicit list of {@code algorithms}, but not both.
 */
public class SortRequest {

    private String specialMode;
    private List<String> algorithms;
    private List<Object> data;
    private SortConfig options;

    /**
     * Creates an empty {@code SortRequest}.
     */
    public SortRequest() {
    }

    /**
     * Creates a {@code SortRequest} with data and options.
     *
     * @param data    input elements to sort
     * @param options sorting configuration options
     */
    public SortRequest(List<Object> data, SortConfig options) {
        this.data = data;
        this.options = options;
    }

    /**
     * Returns the special mode ({@code "all"} or {@code "auto"}).
     *
     * @return special mode name, or {@code null} if using {@code algorithms}
     */
    public String getSpecialMode() {
        return specialMode;
    }

    /**
     * Sets the special mode ({@code "all"} or {@code "auto"}).
     *
     * @param specialMode special mode name
     */
    public void setSpecialMode(String specialMode) {
        this.specialMode = specialMode;
    }

    /**
     * Returns the list of algorithm names to run.
     *
     * @return list of algorithm names, or {@code null} if using {@code specialMode}
     */
    public List<String> getAlgorithms() {
        return algorithms;
    }

    /**
     * Sets the list of algorithm names to run.
     *
     * @param algorithms list of algorithm names
     */
    public void setAlgorithms(List<String> algorithms) {
        this.algorithms = algorithms;
    }

    /**
     * Returns the input data to sort.
     *
     * @return list of items to sort
     */
    public List<Object> getData() {
        return data;
    }

    /**
     * Sets the input data to sort.
     *
     * @param data list of items to sort
     */
    public void setData(List<Object> data) {
        this.data = data;
    }

    /**
     * Returns the sorting configuration options.
     *
     * @return sort configuration
     */
    public SortConfig getOptions() {
        return options;
    }

    /**
     * Sets the sorting configuration options.
     *
     * @param options sort configuration
     */
    public void setOptions(SortConfig options) {
        this.options = options;
    }
}