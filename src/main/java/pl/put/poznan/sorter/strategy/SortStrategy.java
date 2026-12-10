package pl.put.poznan.sorter.strategy;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import pl.put.poznan.sorter.dto.SortConfig;
import pl.put.poznan.sorter.dto.SortExecutionResult;

public interface SortStrategy {

    /**
     * Unikalny identyfikator strategii używany w API, np. "bubble", "quick", "merge".
     */
    String getName();

    /**
     * Sortuje przekazaną listę zgodnie z podaną konfiguracją.
     *
     * @param items  lista elementów (wartości prostych lub map/obiektów zdeserializowanych z JSON-a)
     * @param config konfiguracja sortowania (kierunek, własność obiektu, limit iteracji)
     * @return wynik zawierający aktualny stan listy, liczbę wykonanych iteracji
     *         oraz informację, czy sortowanie przerwano z powodu limitu
     */
    SortExecutionResult sort(List<Object> items, SortConfig config);

    /**
     * Tworzy kopię listy (w Javie listy są przekazywane jako wskaźniki więc nie wykonanie tej funkcji powoduje zmianę parametru)
     * 
     * @param items
     * @return
     */
    default List<Object> copyItems(List<Object> items) {
        return (items != null) ? new ArrayList<>(items) : new ArrayList<>();
    }

    /**
     * Sprawdź czy config jest jeśli nie stwórz nowy domyślny
     * 
     * @param config
     * @return
     */
    default SortConfig resolveConfig(SortConfig config) {
        return (config != null) ? config : new SortConfig(null, null, null);
    }

    default Object extractValue(Object element, String property) {
        if (element == null || property == null || property.trim().isEmpty()) {
            return element;
        }
        if (element instanceof Map<?, ?>) {
            return ((Map<?, ?>) element).get(property);
        }
        throw new IllegalArgumentException(
                "Cannot extract property '" + property + "' from element of type " + element.getClass().getName());
    }

    @SuppressWarnings("unchecked")
    default int compareValues(Object a, Object b, SortConfig.SortOrder order) {
        int cmp;
        if (a == null && b == null) {
            cmp = 0;
        } else if (a == null) {
            cmp = 1; // nulls last in ASC
        } else if (b == null) {
            cmp = -1;
        } else if (a instanceof Number && b instanceof Number) {
            double da = ((Number) a).doubleValue();
            double db = ((Number) b).doubleValue();
            cmp = Double.compare(da, db);
        } else if (a instanceof Comparable<?> && a.getClass().isInstance(b)) {
            cmp = ((Comparable<Object>) a).compareTo(b);
        } else {
            cmp = a.toString().compareTo(b.toString());
        }

        return (order == SortConfig.SortOrder.DESC) ? -cmp : cmp;
    }

    default boolean shouldSwap(Object a, Object b, SortConfig.SortOrder order) {
        return compareValues(a, b, order) > 0;
    }
}