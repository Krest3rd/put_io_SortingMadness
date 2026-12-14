package pl.put.poznan.sorter.strategy.impl;

import java.util.Collections;
import java.util.List;
import org.springframework.stereotype.Component;
import pl.put.poznan.sorter.dto.SortConfig;
import pl.put.poznan.sorter.dto.SortExecutionResult;
import pl.put.poznan.sorter.strategy.SortStrategy;

/**
 * Sortowanie przez kopcowanie. Najpierw układa listę w kopiec, w którym największy element jest na początku,
 * a potem przenosi go na koniec i naprawia kopiec z pozostałych elementów.
 */
@Component
public class HeapSortStrategy implements SortStrategy {

    /**
     * Nazwa algorytmu używana w API.
     *
     * @return "heap"
     */
    @Override
    public String getName() {
        return "heap";
    }

    /**
     * Sortuje kopię listy, oryginał pozostaje bez zmian.
     * Jedna iteracja to jedno porównanie dwóch elementów kopca.
     *
     * @param items  lista elementów do posortowania
     * @param config kierunek, własność obiektu i limit iteracji, może być null
     * @return posortowana lista, a po przekroczeniu limitu lista posortowana częściowo
     */
    @Override
    public SortExecutionResult sort(List<Object> items, SortConfig config) {
        List<Object> list = copyItems(items);
        SortConfig effectiveConfig = resolveConfig(config);

        long iterations = 0;
        boolean limitReached = false;
        String property = effectiveConfig.getProperty();
        SortConfig.SortOrder order = effectiveConfig.getOrder();

        int heapSize = list.size();
        int root = heapSize / 2;

        while (heapSize > 1 && !limitReached) {
            if (root > 0) {
                // Budowa kopca, od ostatniego elementu, który ma dzieci
                root--;
            } else {
                // Kopiec gotowy, największy element trafia na koniec
                heapSize--;
                Collections.swap(list, 0, heapSize);
            }

            // Przesuwamy element w dół, dopóki któreś z dzieci jest od niego większe
            int parent = root;
            while (true) {
                int largest = parent;

                for (int child = 2 * parent + 1; child <= 2 * parent + 2 && child < heapSize; child++) {
                    if (effectiveConfig.hasIterationLimit() && iterations >= effectiveConfig.getMaxIterations()) {
                        limitReached = true;
                        break;
                    }
                    iterations++;

                    Object childVal = extractValue(list.get(child), property);
                    Object largestVal = extractValue(list.get(largest), property);

                    if (shouldSwap(childVal, largestVal, order)) {
                        largest = child;
                    }
                }

                if (limitReached || largest == parent) {
                    break;
                }
                Collections.swap(list, parent, largest);
                parent = largest;
            }
        }

        return new SortExecutionResult(list, iterations, limitReached);
    }
}
