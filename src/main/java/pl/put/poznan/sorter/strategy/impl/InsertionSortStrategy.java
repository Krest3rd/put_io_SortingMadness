package pl.put.poznan.sorter.strategy.impl;

import java.util.List;
import org.springframework.stereotype.Component;
import pl.put.poznan.sorter.dto.SortConfig;
import pl.put.poznan.sorter.dto.SortExecutionResult;
import pl.put.poznan.sorter.strategy.SortStrategy;

@Component
public class InsertionSortStrategy implements SortStrategy {

    @Override
    public String getName() {
        return "insertion";
    }

    @Override
    public SortExecutionResult sort(List<Object> items, SortConfig config) {
        List<Object> list = copyItems(items);
        SortConfig effectiveConfig = resolveConfig(config);

        long iterations = 0;
        boolean limitReached = false;
        String property = effectiveConfig.getProperty();
        SortConfig.SortOrder order = effectiveConfig.getOrder();

        for (int i = 1; i < list.size(); i++) {
            Object currentElement = list.get(i);
            Object currentKey = extractValue(currentElement, property);

            int j = i - 1;
            while (j >= 0) {
                if (effectiveConfig.hasIterationLimit() && iterations >= effectiveConfig.getMaxIterations()) {
                    limitReached = true;
                    break;
                }
                iterations++;

                Object leftKey = extractValue(list.get(j), property);
                if (!shouldSwap(leftKey, currentKey, order)) {
                    break;
                }

                list.set(j + 1, list.get(j));
                j--;
            }

            list.set(j + 1, currentElement);

            if (limitReached) {
                break;
            }
        }

        return new SortExecutionResult(list, iterations, limitReached);
    }
}
