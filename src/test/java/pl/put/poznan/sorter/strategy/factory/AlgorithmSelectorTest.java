package pl.put.poznan.sorter.strategy.factory;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import pl.put.poznan.sorter.dto.SortConfig;
import pl.put.poznan.sorter.dto.SortExecutionResult;
import pl.put.poznan.sorter.exception.InvalidSortRequestException;
import pl.put.poznan.sorter.strategy.SortStrategy;
import pl.put.poznan.sorter.strategy.impl.BubbleSortStrategy;
import pl.put.poznan.sorter.strategy.impl.HeapSortStrategy;
import pl.put.poznan.sorter.strategy.impl.InsertionSortStrategy;
import pl.put.poznan.sorter.strategy.impl.MergeSortStrategy;
import pl.put.poznan.sorter.strategy.impl.QuickSortStrategy;

@Tag("unit")
class AlgorithmSelectorTest {

    private AlgorithmSelector selector;

    @BeforeEach
    void setUp() {
        SortFactory factory = new SortFactory(List.of(
                new BubbleSortStrategy(),
                new InsertionSortStrategy(),
                new MergeSortStrategy(),
                new HeapSortStrategy(),
                new QuickSortStrategy()
        ));
        selector = new AlgorithmSelector(factory);
    }

    @Test
    @DisplayName("Powinien wybrać InsertionSort dla małego zbioru danych")
    void shouldSelectInsertionSortForSmallDataset() {
        List<Object> smallData = List.of(10, 3, 7, 1, 5, 2);

        SortStrategy selected = selector.selectOptimalStrategy(smallData, null);

        assertEquals("insertion", selected.getName());
    }

    @Test
    @DisplayName("Powinien wybrać InsertionSort dla pustego lub null zbioru danych")
    void shouldSelectInsertionSortForNullOrEmptyDataset() {
        assertEquals("insertion", selector.selectOptimalStrategy(null, null).getName());
        assertEquals("insertion", selector.selectOptimalStrategy(Collections.emptyList(), null).getName());
    }

    @Test
    @DisplayName("Powinien wybrać InsertionSort dla dużego, niemal posortowanego zbioru")
    void shouldSelectInsertionSortForNearlySortedLargeDataset() {
        List<Object> sortedInts = new ArrayList<>();
        for (int i = 0; i < 100; i++) {
            sortedInts.add(i);
        }

        SortStrategy selected = selector.selectOptimalStrategy(sortedInts, null);

        assertEquals("insertion", selected.getName());
    }

    @Test
    @DisplayName("Powinien wybrać HeapSort dla dużego zbioru liczb całkowitych z wieloma duplikatami")
    void shouldSelectHeapSortForLargeIntegerDatasetWithManyDuplicates() {
        List<Object> duplicates = new ArrayList<>();
        for (int i = 0; i < 100; i++) {
            duplicates.add(i % 3); // 3 unikalne wartości na 100 elementów (3% <= 15%)
        }

        SortStrategy selected = selector.selectOptimalStrategy(duplicates, null);

        assertEquals("heap", selected.getName());
    }

    @Test
    @DisplayName("Powinien wybrać MergeSort dla dużego zbioru napisów z wieloma duplikatami")
    void shouldSelectMergeSortForLargeStringDatasetWithManyDuplicates() {
        List<Object> duplicateStrings = new ArrayList<>();
        String[] values = {"zebra", "middle", "alpha"};
        for (int i = 0; i < 100; i++) {
            duplicateStrings.add(values[i % 3]);
        }

        SortStrategy selected = selector.selectOptimalStrategy(duplicateStrings, null);

        assertEquals("merge", selected.getName());
    }

    @Test
    @DisplayName("Powinien wybrać QuickSort dla dużego nieposortowanego zbioru liczb całkowitych bez RadixSort")
    void shouldSelectQuickSortForLargeUnsortedIntegersWhenRadixUnavailable() {
        List<Object> reversedInts = new ArrayList<>();
        for (int i = 100; i > 0; i--) {
            reversedInts.add(i);
        }

        SortStrategy selected = selector.selectOptimalStrategy(reversedInts, null);

        assertEquals("quick", selected.getName());
    }

    @Test
    @DisplayName("Powinien preferować RadixSort dla dużego zbioru liczb całkowitych gdy strategia jest dostępna")
    void shouldPreferRadixSortForLargeUnsortedIntegersWhenRadixIsAvailable() {
        SortStrategy radixStub = new SortStrategy() {
            @Override
            public String getName() {
                return "radix";
            }

            @Override
            public SortExecutionResult sort(List<Object> items, SortConfig config) {
                return new SortExecutionResult(items, 0L, false);
            }
        };

        SortFactory factoryWithRadix = new SortFactory(List.of(
                new InsertionSortStrategy(),
                new MergeSortStrategy(),
                new HeapSortStrategy(),
                new QuickSortStrategy(),
                radixStub
        ));
        AlgorithmSelector selectorWithRadix = new AlgorithmSelector(factoryWithRadix);

        List<Object> reversedInts = new ArrayList<>();
        for (int i = 100; i > 0; i--) {
            reversedInts.add(i);
        }

        SortStrategy selected = selectorWithRadix.selectOptimalStrategy(reversedInts, null);

        assertEquals("radix", selected.getName());
    }

    @Test
    @DisplayName("Powinien wybrać MergeSort dla dużego zbioru liczb zmiennoprzecinkowych")
    void shouldSelectMergeSortForLargeFloatingPointDataset() {
        List<Object> reversedDoubles = new ArrayList<>();
        for (int i = 100; i > 0; i--) {
            reversedDoubles.add(i + 0.5);
        }

        SortStrategy selected = selector.selectOptimalStrategy(reversedDoubles, null);

        assertEquals("merge", selected.getName());
    }

    @Test
    @DisplayName("Powinien wybrać QuickSort dla dużego nieposortowanego zbioru napisów")
    void shouldSelectQuickSortForLargeStringDataset() {
        List<Object> reversedStrings = new ArrayList<>();
        for (int i = 100; i > 0; i--) {
            reversedStrings.add(String.format("item_%03d", i));
        }

        SortStrategy selected = selector.selectOptimalStrategy(reversedStrings, null);

        assertEquals("quick", selected.getName());
    }

    @Test
    @DisplayName("Powinien wybrać MergeSort dla dużego zbioru obiektów JSON (Map)")
    void shouldSelectMergeSortForLargeObjectDataset() {
        List<Object> objects = new ArrayList<>();
        for (int i = 100; i > 0; i--) {
            objects.add(Map.of("age", i, "name", "User" + i));
        }

        SortConfig config = new SortConfig(SortConfig.SortOrder.ASC, "age", null);

        SortStrategy selected = selector.selectOptimalStrategy(objects, config);

        assertEquals("merge", selected.getName());
    }

    @Test
    @DisplayName("Powinien rzucić wyjątek gdy fabryka nie zawiera żadnych strategii")
    void shouldThrowWhenNoStrategiesAreAvailable() {
        SortFactory emptyFactory = new SortFactory(Collections.emptyList());
        AlgorithmSelector emptySelector = new AlgorithmSelector(emptyFactory);

        assertThrows(
                InvalidSortRequestException.class,
                () -> emptySelector.selectOptimalStrategy(List.of(1, 2, 3), null)
        );
    }
}