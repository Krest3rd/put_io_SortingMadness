package pl.put.poznan.sorter.strategy;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import pl.put.poznan.sorter.dto.SortConfig;
import pl.put.poznan.sorter.dto.SortExecutionResult;

/**
 * Wspólny interfejs algorytmów sortujących (wzorzec Strategia).
 * Każdy algorytm to osobna klasa implementująca {@link #getName()} i {@link #sort(List, SortConfig)}.
 * Pozostałe metody to gotowe funkcje pomocnicze do wykorzystania w algorytmach.
 */
public interface SortStrategy {

    /**
     * Unikalny identyfikator strategii używany w API, np. "bubble", "quick", "merge".
     *
     * @return nazwa algorytmu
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
     * @param items lista do skopiowania, może być null
     * @return nowa lista z tymi samymi elementami, dla null pusta lista
     */
    default List<Object> copyItems(List<Object> items) {
        return (items != null) ? new ArrayList<>(items) : new ArrayList<>();
    }

    /**
     * Sprawdź czy config jest jeśli nie stwórz nowy domyślny
     *
     * @param config konfiguracja z zapytania, może być null
     * @return przekazana konfiguracja albo domyślna (rosnąco, bez własności i bez limitu iteracji)
     */
    default SortConfig resolveConfig(SortConfig config) {
        return (config != null) ? config : new SortConfig(null, null, null);
    }

    /**
     * Zwraca wartość, po której porównywany jest element.
     *
     * @param element  element sortowanej listy
     * @param property nazwa własności obiektu, null lub pusta dla wartości prostych
     * @return wartość własności, a gdy jej nie podano - sam element
     * @throws IllegalArgumentException gdy podano własność, a element nie jest obiektem
     */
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

    /**
     * Porównuje dwie wartości z uwzględnieniem kierunku sortowania.
     * Liczby porównywane są według wartości, teksty leksykograficznie,
     * a wartości różnych typów po zamianie na tekst. Null jest większy od każdej innej wartości.
     *
     * @param a     pierwsza wartość
     * @param b     druga wartość
     * @param order kierunek sortowania
     * @return liczba ujemna gdy a ma być przed b, dodatnia gdy po b, 0 gdy są równe
     */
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

    /**
     * Sprawdza, czy dwie wartości stoją w złej kolejności.
     *
     * @param a     wartość stojąca wcześniej
     * @param b     wartość stojąca później
     * @param order kierunek sortowania
     * @return true gdy wartości trzeba zamienić miejscami, dla równych false
     */
    default boolean shouldSwap(Object a, Object b, SortConfig.SortOrder order) {
        return compareValues(a, b, order) > 0;
    }
}