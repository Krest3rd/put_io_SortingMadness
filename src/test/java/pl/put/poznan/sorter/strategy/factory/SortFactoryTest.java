package pl.put.poznan.sorter.strategy.factory;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;
import pl.put.poznan.sorter.exception.InvalidSortRequestException;
import pl.put.poznan.sorter.strategy.SortStrategy;
import pl.put.poznan.sorter.strategy.impl.BubbleSortStrategy;
import pl.put.poznan.sorter.strategy.impl.HeapSortStrategy;
import pl.put.poznan.sorter.strategy.impl.InsertionSortStrategy;
import pl.put.poznan.sorter.strategy.impl.MergeSortStrategy;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@Tag("unit")
class SortFactoryTest {

    private SortStrategy bubbleStrategy;
    private SortStrategy insertionStrategy;
    private SortStrategy mergeStrategy;
    private SortStrategy heapStrategy;
    private SortFactory sortFactory;
    private List<SortStrategy> registeredStrategies;

    @BeforeEach
    void setUp() {
        bubbleStrategy = new BubbleSortStrategy();
        insertionStrategy = new InsertionSortStrategy();
        mergeStrategy = new MergeSortStrategy();
        heapStrategy = new HeapSortStrategy();

        registeredStrategies = List.of(
                bubbleStrategy,
                insertionStrategy,
                mergeStrategy,
                heapStrategy
        );
        sortFactory = new SortFactory(registeredStrategies);
    }

    @Test
    @DisplayName("Powinien zwrócić właściwą strategię dla każdego zarejestrowanego algorytmu")
    void shouldReturnRegisteredStrategiesByName() {
        assertSame(bubbleStrategy, sortFactory.getStrategy(bubbleStrategy.getName()));
        assertSame(insertionStrategy, sortFactory.getStrategy(insertionStrategy.getName()));
        assertSame(mergeStrategy, sortFactory.getStrategy(mergeStrategy.getName()));
        assertSame(heapStrategy, sortFactory.getStrategy(heapStrategy.getName()));
    }

    @Test
    @DisplayName("Powinien ignorować wielkość liter i spacje na końcach nazwy algorytmu")
    void shouldNormalizeAlgorithmName() {
        String rawName = "  " + mergeStrategy.getName().toUpperCase() + "   ";

        SortStrategy selected = sortFactory.getStrategy(rawName);

        assertSame(mergeStrategy, selected);
        assertTrue(sortFactory.hasStrategy(rawName));
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   ", "\t\n"})
    @DisplayName("Powinien rzucić InvalidSortRequestException dla pustej lub null nazwy algorytmu")
    void shouldThrowWhenAlgorithmNameIsBlankOrNull(String invalidName) {
        assertThrows(InvalidSortRequestException.class, () -> sortFactory.getStrategy(invalidName));
    }

    @Test
    @DisplayName("Powinien rzucić InvalidSortRequestException dla nieistniejącego algorytmu")
    void shouldThrowWhenAlgorithmIsUnsupported() {
        InvalidSortRequestException ex = assertThrows(
                InvalidSortRequestException.class,
                () -> sortFactory.getStrategy("unknown_algo")
        );

        assertTrue(ex.getMessage().contains("unknown_algo"));
    }

    @Test
    @DisplayName("hasStrategy powinien poprawnie rozpoznawać dostępne i niedostępne algorytmy")
    void shouldCheckIfStrategyExists() {
        assertTrue(sortFactory.hasStrategy(bubbleStrategy.getName()));
        assertFalse(sortFactory.hasStrategy("nonexistent"));
        assertFalse(sortFactory.hasStrategy(null));
    }

    @Test
    @DisplayName("getAllStrategies powinien zwracać wszystkie zarejestrowane strategie jako nową listę")
    void shouldReturnAllStrategiesAsNewList() {
        List<SortStrategy> firstCall = sortFactory.getAllStrategies();
        List<SortStrategy> secondCall = sortFactory.getAllStrategies();

        assertEquals(registeredStrategies.size(), firstCall.size());
        assertTrue(firstCall.containsAll(registeredStrategies));
        assertNotSame(firstCall, secondCall);
    }

    @Test
    @DisplayName("Konstruktor powinien bezpiecznie pominąć listę null, elementy null oraz strategie bez nazwy")
    void shouldIgnoreNullsAndUnnamedStrategiesInConstructor() {
        SortStrategy unnamedStrategy = mock(SortStrategy.class);
        when(unnamedStrategy.getName()).thenReturn(null);

        SortFactory factoryWithNulls = new SortFactory(Arrays.asList(null, unnamedStrategy, bubbleStrategy));
        SortFactory emptyFactory = new SortFactory(null);
        SortFactory emptyListFactory = new SortFactory(Collections.emptyList());

        assertEquals(1, factoryWithNulls.getAllStrategies().size());
        assertSame(bubbleStrategy, factoryWithNulls.getStrategy(bubbleStrategy.getName()));
        assertTrue(emptyFactory.getAllStrategies().isEmpty());
        assertTrue(emptyListFactory.getAllStrategies().isEmpty());
    }
}