package pl.put.poznan.sorter.strategy;

import org.junit.jupiter.api.Test;
import pl.put.poznan.sorter.dto.SortConfig;
import pl.put.poznan.sorter.dto.SortExecutionResult;
import pl.put.poznan.sorter.strategy.impl.BubbleSortStrategy;
import pl.put.poznan.sorter.strategy.impl.HeapSortStrategy;
import pl.put.poznan.sorter.strategy.impl.InsertionSortStrategy;
import pl.put.poznan.sorter.strategy.impl.MergeSortStrategy;
import pl.put.poznan.sorter.strategy.impl.QuickSortStrategy;

import java.util.HashSet;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class IterationLimitTest {

    private List<SortStrategy> allComparativeStrategies() {
        return List.of(
                new BubbleSortStrategy(),
                new HeapSortStrategy(),
                new InsertionSortStrategy(),
                new MergeSortStrategy(),
                new QuickSortStrategy()
        );
    }

    @Test
    void shouldStopAtMaxIterationsAndReturnPartialResult() {
        List<Object> input = List.of(9, 4, 7, 1, 8, 2, 6, 3, 5, 0);
        SortConfig config = new SortConfig(SortConfig.SortOrder.ASC, null, 3);

        for (SortStrategy strategy : allComparativeStrategies()) {
            SortExecutionResult result = strategy.sort(input, config);

            assertTrue(result.isLimitReached(),
                    strategy.getName() + ": nie ustawił limitReached=true po przekroczeniu limitu");
            assertEquals(3L, result.getIterationsUsed(),
                    strategy.getName() + ": zła liczba iteracji po zatrzymaniu");
            assertEquals(input.size(), result.getSortedItems().size(),
                    strategy.getName() + ": zgubił elementy przy częściowym wyniku");
            assertEquals(new HashSet<>(input), new HashSet<>(result.getSortedItems()),
                    strategy.getName() + ": częściowy wynik ma inne elementy niż wejście");
        }
    }

    @Test
    void shouldStopAfterSingleIterationWhenLimitIsOne() {
        List<Object> input = List.of(5, 3, 1, 4, 2);
        SortConfig config = new SortConfig(SortConfig.SortOrder.ASC, null, 1);

        for (SortStrategy strategy : allComparativeStrategies()) {
            SortExecutionResult result = strategy.sort(input, config);

            assertTrue(result.isLimitReached(),
                    strategy.getName() + ": przy limicie 1 powinien przerwać po pierwszym porównaniu");
            assertEquals(1L, result.getIterationsUsed(),
                    strategy.getName() + ": przy limicie 1 powinna być dokładnie 1 iteracja");
            assertEquals(input.size(), result.getSortedItems().size());
        }
    }

    @Test
    void shouldFinishSortingWhenLimitIsHighEnough() {
        List<Object> input = List.of(5, 2, 4, 1, 3);
        SortConfig config = new SortConfig(SortConfig.SortOrder.ASC, null, 1000);

        for (SortStrategy strategy : allComparativeStrategies()) {
            SortExecutionResult result = strategy.sort(input, config);

            assertFalse(result.isLimitReached(),
                    strategy.getName() + ": ustawił limitReached=true mimo że limit wystarczył");
            assertEquals(List.of(1, 2, 3, 4, 5), result.getSortedItems(),
                    strategy.getName() + ": nie posortował całej listy do końca");
        }
    }
}