package pl.put.poznan.sorter.strategy;

import java.util.List;
import pl.put.poznan.sorter.dto.SortConfig;

public interface ConditionalSortStrategy extends SortStrategy {

    /**
     * Określa, czy strategia może zostać uruchomiona dla podanych danych i
     * konfiguracji.
     * Domyślnie zwraca {@code true}.
     */
    default boolean canSort(List<Object> items, SortConfig config) {
        return true;
    }

    /**
     * Zwracap powód pominięcia algorytmu sortowania
     * 
     */
    default String getReason() {
        return "";
    }
}