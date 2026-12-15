package pl.put.poznan.sorter.strategy.factory;

import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import pl.put.poznan.sorter.dto.SortConfig;
import pl.put.poznan.sorter.exception.InvalidSortRequestException;
import pl.put.poznan.sorter.strategy.SortStrategy;

/**
 * Automatycznie wybiera optymalną strategię sortowania na podstawie analizy danych wejściowych
 * (rozmiar, typ danych, wstępne posortowanie, udział duplikatów) oraz wyników benchmarków (#19).
 */
@Component
public class AlgorithmSelector {

    private static final int SMALL_DATASET_THRESHOLD = 32;
    private static final double NEARLY_SORTED_THRESHOLD = 0.98;
    private static final double HIGH_DUPLICATES_UNIQUE_RATIO = 0.15;
    private static final int DUPLICATE_SAMPLE_LIMIT = 500;

    private final SortFactory sortFactory;

    @Autowired
    public AlgorithmSelector(SortFactory sortFactory) {
        this.sortFactory = sortFactory;
    }

    public SortStrategy selectOptimalStrategy(List<Object> items, SortConfig config) {
        List<SortStrategy> available = sortFactory.getAllStrategies();
        if (available.isEmpty()) {
            throw new InvalidSortRequestException("No sorting strategies available");
        }

        if (items == null || items.size() <= SMALL_DATASET_THRESHOLD) {
            return resolveWithFallback("insertion", "quick", "merge", "heap");
        }

        SortStrategy helper = available.get(0);
        SortConfig effectiveConfig = helper.resolveConfig(config);

        DataType dataType = detectDataType(items);
        double sortedRatio = calculateSortedRatio(items, effectiveConfig, helper);
        double uniqueRatio = calculateUniqueRatio(items, effectiveConfig.getProperty(), helper);

        if (sortedRatio >= NEARLY_SORTED_THRESHOLD) {
            return resolveWithFallback("insertion", "merge", "quick", "heap");
        }

        if (uniqueRatio <= HIGH_DUPLICATES_UNIQUE_RATIO) {
            if (dataType == DataType.OBJECT || dataType == DataType.STRING) {
                return resolveWithFallback("merge", "heap", "insertion");
            }
            return resolveWithFallback("heap", "merge", "insertion");
        }

        switch (dataType) {
            case INTEGER:
                return resolveWithFallback("radix", "quick", "merge", "heap");
            case FLOATING_POINT:
                return resolveWithFallback("merge", "heap", "quick");
            case STRING:
                return resolveWithFallback("quick", "merge", "heap");
            case OBJECT:
                return resolveWithFallback("merge", "insertion", "heap");
            default:
                return resolveWithFallback("merge", "quick", "heap", "insertion");
        }
    }

    DataType detectDataType(List<Object> items) {
        boolean allIntegers = true;
        boolean allNumbers = true;
        boolean seenNonNull = false;

        for (Object item : items) {
            if (item == null) {
                continue;
            }
            seenNonNull = true;
            if (item instanceof Map<?, ?>) {
                return DataType.OBJECT;
            }
            if (item instanceof String) {
                return DataType.STRING;
            }
            if (item instanceof Byte || item instanceof Short
                    || item instanceof Integer || item instanceof Long) {
                continue;
            }
            if (item instanceof Number) {
                allIntegers = false;
            } else {
                allIntegers = false;
                allNumbers = false;
            }
        }

        if (!seenNonNull) {
            return DataType.OTHER;
        }
        if (allIntegers) {
            return DataType.INTEGER;
        }
        return allNumbers ? DataType.FLOATING_POINT : DataType.OTHER;
    }

    double calculateSortedRatio(List<Object> items, SortConfig config, SortStrategy helper) {
        if (items == null || items.size() < 2) {
            return 1.0;
        }

        String property = config.getProperty();
        SortConfig.SortOrder order = config.getOrder();
        int inOrderPairs = 0;
        int totalPairs = items.size() - 1;

        for (int i = 0; i < totalPairs; i++) {
            Object valA = helper.extractValue(items.get(i), property);
            Object valB = helper.extractValue(items.get(i + 1), property);
            if (!helper.shouldSwap(valA, valB, order)) {
                inOrderPairs++;
            }
        }
        return (double) inOrderPairs / totalPairs;
    }

    double calculateUniqueRatio(List<Object> items, String property, SortStrategy helper) {
        if (items == null || items.isEmpty()) {
            return 1.0;
        }

        int sampleSize = Math.min(items.size(), DUPLICATE_SAMPLE_LIMIT);
        Set<Object> uniqueValues = new HashSet<>();
        for (int i = 0; i < sampleSize; i++) {
            uniqueValues.add(helper.extractValue(items.get(i), property));
        }
        return (double) uniqueValues.size() / sampleSize;
    }

    private SortStrategy resolveWithFallback(String... preferredAlgorithms) {
        for (String name : preferredAlgorithms) {
            if (sortFactory.hasStrategy(name)) {
                return sortFactory.getStrategy(name);
            }
        }
        return sortFactory.getAllStrategies().get(0);
    }

    public enum DataType {
        INTEGER, FLOATING_POINT, STRING, OBJECT, OTHER
    }
}