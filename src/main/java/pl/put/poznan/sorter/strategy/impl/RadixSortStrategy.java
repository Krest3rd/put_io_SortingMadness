package pl.put.poznan.sorter.strategy.impl;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import org.springframework.stereotype.Component;
import pl.put.poznan.sorter.dto.SortConfig;
import pl.put.poznan.sorter.dto.SortExecutionResult;
import pl.put.poznan.sorter.exception.InvalidSortRequestException;
import pl.put.poznan.sorter.strategy.ConditionalSortStrategy;

@Component
public class RadixSortStrategy implements ConditionalSortStrategy {

    @Override
    public String getName() {
        return "radix";
    }

    /**
     * Sprawdza, czy dane wejściowe nadają się do Radix Sorta (tylko liczby całkowite).
     * Przydatne w trybie "all", aby pominąć radix zamiast zwracać 400 dla tekstów lub ułamków.
     */
    @Override
    public boolean canSort(List<Object> items, SortConfig config) {
        String property = resolveConfig(config).getProperty();
        if (items == null || items.isEmpty()) {
            return true;
        }
        for (Object item : items) {
            Object raw = extractValue(item, property);
            if (!isSupportedInteger(raw)) {
                return false;
            }
        }
        return true;
    }

    @Override
    public String getReason() {
        return "Algorithm only works on values that are whole numbers (ie. 1, 10, 11.0)";
    }

    @Override
    public SortExecutionResult sort(List<Object> items, SortConfig config) {
        List<Object> list = copyItems(items);
        SortConfig effectiveConfig = resolveConfig(config);

        long iterations = 0;
        boolean limitReached = false;

        if (list.size() <= 1) {
            // Nawet dla 1 elementu walidujemy typ, żeby nie przepuścić np. [1.5]
            if (list.size() == 1) {
                toLongKey(extractValue(list.get(0), effectiveConfig.getProperty()));
            }
            return new SortExecutionResult(list, iterations, limitReached);
        }

        String property = effectiveConfig.getProperty();
        List<Object> negatives = new ArrayList<>();
        List<Object> nonNegatives = new ArrayList<>();
        List<Object> remainingUnprocessed = new ArrayList<>();

        for (int idx = 0; idx < list.size(); idx++) {
            Object element = list.get(idx);
            if (effectiveConfig.hasIterationLimit() && iterations >= effectiveConfig.getMaxIterations()) {
                limitReached = true;
                remainingUnprocessed.addAll(list.subList(idx, list.size()));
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
            Collections.reverse(negatives);
            merged.addAll(negatives);
            merged.addAll(nonNegatives);

            if (effectiveConfig.getOrder() == SortConfig.SortOrder.DESC) {
                Collections.reverse(merged);
            }
        } else {
            // Doklejamy wszystko, co zostało przetworzone oraz nieprzetworzoną resztę
            merged.addAll(negatives);
            merged.addAll(nonNegatives);
            merged.addAll(remainingUnprocessed);
        }

        return new SortExecutionResult(merged, iterations, limitReached);
    }

    private RadixPassResult radixSortByDigit(
            List<Object> bucketItems,
            String property,
            SortConfig config,
            long currentIterations) {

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

            for (int i = 0; i < current.size(); i++) {
                Object element = current.get(i);
                if (config.hasIterationLimit() && iterations >= config.getMaxIterations()) {
                    // Łączymy już wrzucone do kubełków elementy + resztę bieżącego przebiegu
                    List<Object> partial = new ArrayList<>(current.size());
                    for (List<Object> bucket : buckets) {
                        partial.addAll(bucket);
                    }
                    partial.addAll(current.subList(i, current.size()));
                    return new RadixPassResult(partial, iterations, true);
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

    private boolean isSupportedInteger(Object value) {
        if (value == null) {
            return false;
        }
        if (value instanceof Byte
                || value instanceof Short
                || value instanceof Integer
                || value instanceof Long
                || value instanceof BigInteger) {
            return true;
        }
        if (value instanceof BigDecimal) {
            try {
                ((BigDecimal) value).longValueExact();
                return true;
            } catch (ArithmeticException ex) {
                return false;
            }
        }
        if (value instanceof Double || value instanceof Float) {
            double d = ((Number) value).doubleValue();
            if (!Double.isFinite(d)) {
                return false;
            }
            try {
                BigDecimal.valueOf(d).longValueExact();
                return true;
            } catch (ArithmeticException ex) {
                return false;
            }
        }
        return false;
    }

    private long toLongKey(Object value) {
        if (!isSupportedInteger(value)) {
            String typeName = (value != null) ? value.getClass().getSimpleName() : "null";
            throw new InvalidSortRequestException(
                    "Radix sort supports only integer values, got: " + typeName);
        }
        if (value instanceof BigDecimal) {
            return ((BigDecimal) value).longValueExact();
        }
        if (value instanceof BigInteger) {
            return ((BigInteger) value).longValueExact();
        }
        if (value instanceof Double || value instanceof Float) {
            return BigDecimal.valueOf(((Number) value).doubleValue()).longValueExact();
        }
        return ((Number) value).longValue();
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