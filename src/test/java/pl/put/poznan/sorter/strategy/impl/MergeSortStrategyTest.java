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

class MergeSortStrategyTest {

    private final MergeSortStrategy strategy = new MergeSortStrategy();

    private List<Object> sort(SortConfig config, Object... items) {
        return strategy.sort(Arrays.asList(items), config).getSortedItems();
    }

    @Test
    void hasNameUsedInApi() {
        assertEquals("merge", strategy.getName());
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
        assertEquals(Arrays.asList(-4, -1, 0, 2, 5, 5, 9), sort(null, 5, -1, 9, 5, 0, -4, 2));
    }

    @Test
    void keepsAlreadySortedData() {
        assertEquals(Arrays.asList(1, 2, 3, 4, 5), sort(null, 1, 2, 3, 4, 5));
    }

    @Test
    void sortsTextLexicographically() {
        assertEquals(Arrays.asList("ala", "kot", "pies"), sort(null, "pies", "ala", "kot"));
    }

    @Test
    void sortsDescending() {
        SortConfig config = new SortConfig(SortOrder.DESC, null, null);

        assertEquals(Arrays.asList(4, 3, 2, 1), sort(config, 2, 4, 1, 3));
    }

    @Test
    void sortsObjectsByPropertyAndKeepsOrderOfEqualOnes() {
        Object ala = Map.of("name", "Ala", "score", 3);
        Object ola = Map.of("name", "Ola", "score", 1);
        Object jan = Map.of("name", "Jan", "score", 3);
        SortConfig config = new SortConfig(SortOrder.ASC, "score", null);

        assertEquals(Arrays.asList(ola, ala, jan), sort(config, ala, ola, jan));
    }

    @Test
    void doesNotModifyInputList() {
        List<Object> input = new ArrayList<>(Arrays.asList(3, 1, 2));

        strategy.sort(input, null);

        assertEquals(Arrays.asList(3, 1, 2), input);
    }

    @Test
    void stopsAfterIterationLimitWithoutLosingElements() {
        SortConfig config = new SortConfig(SortOrder.ASC, null, 2);

        SortExecutionResult result = strategy.sort(Arrays.asList(5, 4, 3, 2, 1), config);

        // po dwóch porównaniach posortowane są tylko pary (4, 5) i (2, 3)
        assertEquals(Arrays.asList(4, 5, 2, 3, 1), result.getSortedItems());
        assertEquals(2, result.getIterationsUsed());
        assertTrue(result.isLimitReached());
    }

    @Test
    void keepsAllElementsWhenLimitIsReachedInTheMiddleOfMerging() {
        SortConfig config = new SortConfig(SortOrder.ASC, null, 3);

        SortExecutionResult result = strategy.sort(Arrays.asList(4, 3, 2, 1), config);

        // trzecie porównanie wybiera 1, reszta zostaje przepisana bez sortowania
        assertEquals(Arrays.asList(1, 3, 4, 2), result.getSortedItems());
        assertTrue(result.isLimitReached());
    }

    @Test
    void ignoresLimitHigherThanNeeded() {
        SortConfig config = new SortConfig(SortOrder.ASC, null, 1000);

        SortExecutionResult result = strategy.sort(Arrays.asList(3, 1, 2), config);

        assertEquals(Arrays.asList(1, 2, 3), result.getSortedItems());
        assertFalse(result.isLimitReached());
    }
}
