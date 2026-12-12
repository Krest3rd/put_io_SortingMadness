package pl.put.poznan.sorter.strategy.impl;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import org.springframework.stereotype.Component;
import pl.put.poznan.sorter.dto.SortConfig;
import pl.put.poznan.sorter.dto.SortExecutionResult;
import pl.put.poznan.sorter.strategy.SortStrategy;

@Component
public class RadixSortStrategy implements SortStrategy {

    @Override
    public String getName() {
        return "radix";
    }

    @Override
    public SortExecutionResult sort(List<Object> items, SortConfig config) {
        List<Object> list = copyItems(items);
        SortConfig effectiveConfig = resolveConfig(config);

        long iterations = 0;
        boolean limitReached = false;

        if (list.size() <= 1) {
            return new SortExecutionResult(list, iterations, limitReached);
        }

        String property = effectiveConfig.getProperty();

        List<Object> negatives = new ArrayList<>();
        List<Object> nonNegatives = new ArrayList<>();

        for (Object element : list) {
            if (effectiveConfig.hasIterationLimit() && iterations >= effectiveConfig.getMaxIterations()) {
                limitReached = true;
                break;
            }
            iterations++;

            long key = toLongKey(extractValue(element, property));
            if (key < 0) {
                negatives.add(element);
            } else {
                nonNegatives.add(element);
            }
        }

        if (!limitReached) {
            RadixPassResult posResult = radixSortByDigit(nonNegatives, property, effectiveConfig, iterations);
            nonNegatives = posResult.items;
            iterations = posResult.iterations;
            limitReached = posResult.limitReached;
        }

        if (!limitReached) {
            RadixPassResult negResult = radixSortByDigit(negatives, property, effectiveConfig, iterations);
            negatives = negResult.items;
            iterations = negResult.iterations;
            limitReached = negResult.limitReached;
        }

        List<Object> merged = new ArrayList<>(list.size());
        if (!limitReached) {
            // Dla liczb ujemnych np. -100 < -5, ale w wartościach bezwzględnych 100 > 5,
            // więc po sortowaniu po |wartości| rosnąco należy je odwrócić.
            Collections.reverse(negatives);
            merged.addAll(negatives);
            merged.addAll(nonNegatives);

            if (effectiveConfig.getOrder() == SortConfig.SortOrder.DESC) {
                Collections.reverse(merged);
            }
        } else {
            // W razie przerwania z powodu limitu iteracji zachowujemy bieżący stan
            merged.addAll(negatives);
            merged.addAll(nonNegatives);
        }

        return new SortExecutionResult(merged, iterations, limitReached);
    }

    private RadixPassResult radixSortByDigit(
            List<Object> bucketItems,
            String property,
            SortConfig config,
            long currentIterations)
    {

        List<Object> current = new ArrayList<>(bucketItems);
        long iterations = currentIterations;

        if (current.size() <= 1) {
            return new RadixPassResult(current, iterations, false);
        }

        long maxAbs = 0;
        for (Object element : current) {
            long val = toLongKey(extractValue(element, property));
            long absVal = (val == Long.MIN_VALUE) ? Long.MAX_VALUE : Math.abs(val);
            if (absVal > maxAbs) {
                maxAbs = absVal;
            }
        }

        for (long exp = 1; maxAbs / exp > 0; exp *= 10) {
            List<List<Object>> buckets = new ArrayList<>(10);
            for (int b = 0; b < 10; b++) {
                buckets.add(new ArrayList<>());
            }

            for (Object element : current) {
                if (config.hasIterationLimit() && iterations >= config.getMaxIterations()) {
                    return new RadixPassResult(current, iterations, true);
                }
                iterations++;

                long val = toLongKey(extractValue(element, property));
                long absVal = (val == Long.MIN_VALUE) ? Long.MAX_VALUE : Math.abs(val);
                int digit = (int) ((absVal / exp) % 10);
                buckets.get(digit).add(element);
            }

            current = new ArrayList<>(current.size());
            for (List<Object> bucket : buckets) {
                current.addAll(bucket);
            }
        }

        return new RadixPassResult(current, iterations, false);
    }

    private long toLongKey(Object value) {
        if (value instanceof Number) {
            return ((Number) value).longValue();
        }
        throw new IllegalArgumentException(
                "Radix sort requires numeric (integer) values, got: "
                        + (value != null ? value.getClass().getSimpleName() : "null"));
    }

    private static final class RadixPassResult {
        private final List<Object> items;
        private final long iterations;
        private final boolean limitReached;

        private RadixPassResult(List<Object> items, long iterations, boolean limitReached) {
            this.items = items;
            this.iterations = iterations;
            this.limitReached = limitReached;
        }
    }
}
