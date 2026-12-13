package pl.put.poznan.sorter.strategy.impl;

import java.util.List;
import org.springframework.stereotype.Component;
import pl.put.poznan.sorter.dto.SortConfig;
import pl.put.poznan.sorter.dto.SortExecutionResult;
import pl.put.poznan.sorter.strategy.SortStrategy;

/**
 * Sortowanie bąbelkowe. Porównuje sąsiednie elementy i zamienia je, gdy są w złej kolejności.
 * Kończy się wcześniej, jeśli w całym przejściu nie było żadnej zamiany.
 */
@Component
public class BubbleSortStrategy implements SortStrategy {

    /**
     * Nazwa algorytmu używana w API.
     *
     * @return "bubble"
     */
    @Override
    public String getName() {
        return "bubble";
    }

    /**
     * Sortuje kopię listy, oryginał pozostaje bez zmian.
     * Jedna iteracja to jedno porównanie dwóch sąsiednich elementów.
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
        int n = list.size();

        for (int i = 0; i < n - 1; i++) {
            boolean swapped = false;

            for (int j = 0; j < n - 1 - i; j++) {
                if (effectiveConfig.hasIterationLimit() && iterations >= effectiveConfig.getMaxIterations()) {
                    limitReached = true;
                    break;
                }
                iterations++;

                Object leftVal = extractValue(list.get(j), effectiveConfig.getProperty());
                Object rightVal = extractValue(list.get(j + 1), effectiveConfig.getProperty());

                if (shouldSwap(leftVal, rightVal, effectiveConfig.getOrder())) {
                    Object temp = list.get(j);
                    list.set(j, list.get(j + 1));
                    list.set(j + 1, temp);
                    swapped = true;
                }
            }

            if (limitReached) {
                break;
            }
            if (!swapped) {
                break;
            }
        }

        return new SortExecutionResult(list, iterations, limitReached);
    }
}