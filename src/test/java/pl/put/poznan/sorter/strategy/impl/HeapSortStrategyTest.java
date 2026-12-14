package pl.put.poznan.sorter.strategy.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import pl.put.poznan.sorter.dto.SortConfig;
import pl.put.poznan.sorter.dto.SortConfig.SortOrder;
import pl.put.poznan.sorter.dto.SortExecutionResult;

class HeapSortStrategyTest {

    private final HeapSortStrategy strategy = new HeapSortStrategy();

    private List<Object> sort(SortConfig config, Object... items) {
        return strategy.sort(Arrays.asList(items), config).getSortedItems();
    }

    @Test
    void hasNameUsedInApi() {
        assertEquals("heap", strategy.getName());
    }

    @Test
    void returnsEmptyListForEmptyInput() {
        assertEquals(Collections.emptyList(), sort(null));
    }

    @Test
    void returnsSingleElementUnchanged() {
        assertEquals(Arrays.asList(7), sort(null, 7));
    }

    @Test
    void sortsNumbersWithDuplicatesAndNegatives() {
        assertEquals(Arrays.asList(-7, -2, 0, 3, 3, 8, 10), sort(null, 3, 10, -2, 0, 3, -7, 8));
    }

    @Test
    void keepsAlreadySortedData() {
        assertEquals(Arrays.asList(1, 2, 3, 4, 5, 6), sort(null, 1, 2, 3, 4, 5, 6));
    }

    @Test
    void sortsTextLexicographically() {
        assertEquals(Arrays.asList("banan", "gruszka", "malina"), sort(null, "malina", "banan", "gruszka"));
    }

    @Test
    void sortsDescending() {
        SortConfig config = new SortConfig(SortOrder.DESC, null, null);

        assertEquals(Arrays.asList(5, 4, 3, 2, 1), sort(config, 3, 1, 5, 2, 4));
    }

    @Test
    void sortsObjectsByProperty() {
        Object bob = Map.of("name", "Bob", "age", 31);
        Object eve = Map.of("name", "Eve", "age", 19);
        Object tom = Map.of("name", "Tom", "age", 24);
        SortConfig config = new SortConfig(SortOrder.ASC, "age", null);

        assertEquals(Arrays.asList(eve, tom, bob), sort(config, bob, eve, tom));
    }

    @Test
    void doesNotModifyInputList() {
        List<Object> input = new ArrayList<>(Arrays.asList(3, 1, 2));

        strategy.sort(input, null);

        assertEquals(Arrays.asList(3, 1, 2), input);
    }

    @Test
    void stopsAfterIterationLimit() {
        SortConfig config = new SortConfig(SortOrder.ASC, null, 4);

        SortExecutionResult result = strategy.sort(Arrays.asList(1, 2, 3, 4, 5), config);

        // po czterech porównaniach kopiec nie jest jeszcze gotowy, ale 5 jest już na szczycie
        assertEquals(Arrays.asList(5, 1, 3, 4, 2), result.getSortedItems());
        assertEquals(4, result.getIterationsUsed());
        assertTrue(result.isLimitReached());
    }

    @Test
    void doesNotLoseElementsForAnyLimit() {
        for (int limit = 1; limit <= 20; limit++) {
            SortConfig config = new SortConfig(SortOrder.ASC, null, limit);

            List<Object> result = sort(config, 6, 2, 5, 1, 4, 3);

            assertEquals(6, result.size(), "limit " + limit);
            assertTrue(result.containsAll(Arrays.asList(1, 2, 3, 4, 5, 6)), "limit " + limit);
        }
    }

    @Test
    void ignoresLimitHigherThanNeeded() {
        SortConfig config = new SortConfig(SortOrder.ASC, null, 1000);

        SortExecutionResult result = strategy.sort(Arrays.asList(3, 1, 2), config);

        assertEquals(Arrays.asList(1, 2, 3), result.getSortedItems());
        assertFalse(result.isLimitReached());
    }
}
