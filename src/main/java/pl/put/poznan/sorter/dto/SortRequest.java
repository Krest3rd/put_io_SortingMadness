package pl.put.poznan.sorter.dto;

import java.util.List;

public class SortRequest {

    private List<Object> data;
    private String algorithmName;
    private SortConfig options;

    public SortRequest() {
    }

    public SortRequest(List<Object> data, SortConfig options) {
        this.data = data;
        this.options = options;
    }

    public List<Object> getData() {
        return data;
    }

    public void setData(List<Object> data) {
        this.data = data;
    }

    public SortConfig getOptions() {
        return options;
    }

    public void setOptions(SortConfig options) {
        this.options = options;
    }

    public String getAlgorithmName() {
        return this.algorithmName;
    }

    public void setAlgorithmName(String algorithmName) {
        this.algorithmName = algorithmName;
    }

    @Override
    public String toString() {
        int dataSize = (data != null) ? data.size() : 0;
        return "SortRequest{" +
                "algorithm='" + algorithmName + '\'' +
                "dataSize=" + dataSize +
                ", options=" + options +
                '}';
    }
}