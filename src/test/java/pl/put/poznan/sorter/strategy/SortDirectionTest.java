package pl.put.poznan.sorter.strategy;

import org.junit.jupiter.api.Test;
import pl.put.poznan.sorter.dto.SortConfig;
import pl.put.poznan.sorter.dto.SortExecutionResult;
import pl.put.poznan.sorter.strategy.impl.BubbleSortStrategy;
import pl.put.poznan.sorter.strategy.impl.HeapSortStrategy;
import pl.put.poznan.sorter.strategy.impl.InsertionSortStrategy;
import pl.put.poznan.sorter.strategy.impl.MergeSortStrategy;
import pl.put.poznan.sorter.strategy.impl.QuickSortStrategy;

import java.util.Arrays;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

class SortDirectionTest {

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
    void shouldSortNumbersAscending() {
        List<Object> input = List.of(5, -2, 10, 0, 3, 5);
        SortConfig config = new SortConfig(SortConfig.SortOrder.ASC, null, null);

        for (SortStrategy strategy : allComparativeStrategies()) {
            SortExecutionResult result = strategy.sort(input, config);
            assertEquals(List.of(-2, 0, 3, 5, 5, 10), result.getSortedItems(),
                    "Algorytm " + strategy.getName() + " powinien sortować liczby rosnąco (ASC)");
        }
    }

    @Test
    void shouldSortNumbersDescending() {
        List<Object> input = List.of(5, -2, 10, 0, 3, 5);
        SortConfig config = new SortConfig(SortConfig.SortOrder.DESC, null, null);

        for (SortStrategy strategy : allComparativeStrategies()) {
            SortExecutionResult result = strategy.sort(input, config);
            assertEquals(List.of(10, 5, 5, 3, 0, -2), result.getSortedItems(),
                    "Algorytm " + strategy.getName() + " powinien sortować liczby malejąco (DESC)");
        }
    }

    @Test
    void shouldSortStringsAscendingAndDescending() {
        List<Object> input = List.of("zebra", "alfa", "kot", "burak");

        for (SortStrategy strategy : allComparativeStrategies()) {
            SortExecutionResult ascResult = strategy.sort(
                    input, new SortConfig(SortConfig.SortOrder.ASC, null, null));
            SortExecutionResult descResult = strategy.sort(
                    input, new SortConfig(SortConfig.SortOrder.DESC, null, null));

            assertEquals(List.of("alfa", "burak", "kot", "zebra"), ascResult.getSortedItems(),
                    "Algorytm " + strategy.getName() + " powinien sortować teksty leksykograficznie ASC");
            assertEquals(List.of("zebra", "kot", "burak", "alfa"), descResult.getSortedItems(),
                    "Algorytm " + strategy.getName() + " powinien sortować teksty leksykograficznie DESC");
        }
    }

    @Test
    void shouldSortObjectsByPropertyDescending() {
        Map<String, Object> a = Map.of("name", "A", "score", 10);
        Map<String, Object> b = Map.of("name", "B", "score", 30);
        Map<String, Object> c = Map.of("name", "C", "score", 20);
        List<Object> input = List.of(a, b, c);
        SortConfig config = new SortConfig(SortConfig.SortOrder.DESC, "score", null);

        for (SortStrategy strategy : allComparativeStrategies()) {
            SortExecutionResult result = strategy.sort(input, config);
            assertEquals(List.of(b, c, a), result.getSortedItems(),
                    "Algorytm " + strategy.getName() + " powinien sortować obiekty po polu malejąco (DESC)");
        }
    }

    @Test
    void shouldPlaceNullsConsistentlyInAscAndDesc() {
        List<Object> input = Arrays.asList(3, null, 1, 2);

        for (SortStrategy strategy : allComparativeStrategies()) {
            SortExecutionResult ascResult = strategy.sort(
                    input, new SortConfig(SortConfig.SortOrder.ASC, null, null));
            SortExecutionResult descResult = strategy.sort(
                    input, new SortConfig(SortConfig.SortOrder.DESC, null, null));

            assertEquals(Arrays.asList(1, 2, 3, null), ascResult.getSortedItems(),
                    "Null powinien być na końcu dla ASC w " + strategy.getName());
            assertEquals(Arrays.asList(null, 3, 2, 1), descResult.getSortedItems(),
                    "Null powinien być na początku dla DESC w " + strategy.getName());
        }
    }
}