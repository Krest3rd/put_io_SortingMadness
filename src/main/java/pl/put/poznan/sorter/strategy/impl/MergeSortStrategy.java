package pl.put.poznan.sorter.strategy.impl;

import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Component;
import pl.put.poznan.sorter.dto.SortConfig;
import pl.put.poznan.sorter.dto.SortExecutionResult;
import pl.put.poznan.sorter.strategy.SortStrategy;

/**
 * Sortowanie przez scalanie. Scala najpierw pojedyncze elementy w posortowane pary,
 * potem pary w czwórki i tak dalej, aż cała lista będzie jednym posortowanym fragmentem.
 */
@Component
public class MergeSortStrategy implements SortStrategy {

    /**
     * Nazwa algorytmu używana w API.
     *
     * @return "merge"
     */
    @Override
    public String getName() {
        return "merge";
    }

    /**
     * Sortuje kopię listy, oryginał pozostaje bez zmian.
     * Jedna iteracja to jedno porównanie dwóch elementów podczas scalania.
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
        String property = effectiveConfig.getProperty();
        SortConfig.SortOrder order = effectiveConfig.getOrder();

        // width - długość już posortowanych fragmentów, które scalamy parami
        for (int width = 1; width < n && !limitReached; width *= 2) {
            for (int start = 0; start + width < n && !limitReached; start += 2 * width) {
                int middle = start + width;
                int end = Math.min(middle + width, n);
                List<Object> left = new ArrayList<>(list.subList(start, middle));
                List<Object> right = new ArrayList<>(list.subList(middle, end));

                int i = 0;
                int j = 0;
                int k = start;

                while (i < left.size() && j < right.size()) {
                    if (effectiveConfig.hasIterationLimit() && iterations >= effectiveConfig.getMaxIterations()) {
                        limitReached = true;
                        break;
                    }
                    iterations++;

                    Object leftVal = extractValue(left.get(i), property);
                    Object rightVal = extractValue(right.get(j), property);

                    if (shouldSwap(leftVal, rightVal, order)) {
                        list.set(k++, right.get(j++));
                    } else {
                        list.set(k++, left.get(i++));
                    }
                }

                // Przepisujemy resztę, także po przerwaniu limitem, żeby nie zgubić elementów
                while (i < left.size()) {
                    list.set(k++, left.get(i++));
                }
                while (j < right.size()) {
                    list.set(k++, right.get(j++));
                }
            }
        }

        return new SortExecutionResult(list, iterations, limitReached);
    }
}
