package pl.put.poznan.sorter.strategy.impl;

import java.util.List;
import org.springframework.stereotype.Component;
import pl.put.poznan.sorter.dto.SortConfig;
import pl.put.poznan.sorter.dto.SortExecutionResult;
import pl.put.poznan.sorter.strategy.SortStrategy;

@Component
public class QuickSortStrategy implements SortStrategy {

    @Override
    public String getName() {
        return "quick";
    }

    @Override
    public SortExecutionResult sort(List<Object> items, SortConfig config) {
        List<Object> list = copyItems(items);
        SortConfig effectiveConfig = resolveConfig(config);

        SortContext context = new SortContext(
                effectiveConfig.getProperty(),
                effectiveConfig.getOrder(),
                effectiveConfig.hasIterationLimit() ? effectiveConfig.getMaxIterations() : Long.MAX_VALUE);

        if (list.size() > 1 && context.hasBudget()) {
            quickSort(list, 0, list.size() - 1, context);
        }

        return new SortExecutionResult(list, context.iterations, context.limitReached);
    }

    private void quickSort(List<Object> list, int low, int high, SortContext context) {
        if (low >= high || !context.hasBudget()) {
            return;
        }

        int pivotIndex = partition(list, low, high, context);
        if (context.limitReached) {
            return;
        }

        if (pivotIndex - 1 > low && context.hasBudget()) {
            quickSort(list, low, pivotIndex - 1, context);
        }
        if (pivotIndex + 1 < high && context.hasBudget()) {
            quickSort(list, pivotIndex + 1, high, context);
        }
    }

    private int partition(List<Object> list, int low, int high, SortContext context) {
        int mid = low + (high - low) / 2;
        Object pivotElement = list.get(mid);
        Object pivotKey = extractValue(pivotElement, context.property);

        // Move chosen pivot to the end during partitioning
        swap(list, mid, high);

        int storeIndex = low;
        for (int i = low; i < high; i++) {
            if (!context.hasBudget()) {
                context.limitReached = true;
                break;
            }
            context.iterations++;

            Object currentKey = extractValue(list.get(i), context.property);
            if (compareValues(currentKey, pivotKey, context.order) < 0) {
                swap(list, storeIndex, i);
                storeIndex++;
            }
        }

        swap(list, storeIndex, high);
        return storeIndex;
    }

    private void swap(List<Object> list, int i, int j) {
        if (i == j) {
            return;
        }
        Object temp = list.get(i);
        list.set(i, list.get(j));
        list.set(j, temp);
    }

    private static final class SortContext {
        private final String property;
        private final SortConfig.SortOrder order;
        private final long maxIterations;
        private long iterations = 0;
        private boolean limitReached = false;

        private SortContext(String property, SortConfig.SortOrder order, long maxIterations) {
            this.property = property;
            this.order = order;
            this.maxIterations = maxIterations;
        }

        private boolean hasBudget() {
            if (iterations >= maxIterations) {
                limitReached = true;
                return false;
            }
            return true;
        }
    }
}