package pl.put.poznan.sorter.dto;

import java.util.Collections;
import java.util.List;

/**
 * Wynik działania pojedynczego algorytmu sortowania.
 */
public final class SortExecutionResult {

    /** Lista po sortowaniu, tylko do odczytu. */
    private final List<Object> sortedItems;
    /** Liczba wykonanych iteracji. */
    private final long iterationsUsed;
    /** Czy sortowanie przerwano z powodu limitu iteracji. */
    private final boolean limitReached;

    /**
     * Tworzy wynik sortowania.
     *
     * @param sortedItems    lista po sortowaniu, null oznacza pustą listę
     * @param iterationsUsed liczba wykonanych iteracji
     * @param limitReached   true gdy sortowanie przerwano z powodu limitu
     */
    public SortExecutionResult(List<Object> sortedItems, long iterationsUsed, boolean limitReached) {
        this.sortedItems = sortedItems != null
                ? Collections.unmodifiableList(sortedItems)
                : Collections.emptyList();
        this.iterationsUsed = iterationsUsed;
        this.limitReached = limitReached;
    }

    public List<Object> getSortedItems() {
        return sortedItems;
    }

    public long getIterationsUsed() {
        return iterationsUsed;
    }

    public boolean isLimitReached() {
        return limitReached;
    }
}