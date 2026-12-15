package pl.put.poznan.sorter.strategy;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import pl.put.poznan.sorter.app.SortingMadnessApplication;
import pl.put.poznan.sorter.dto.SortConfig;
import pl.put.poznan.sorter.dto.SortExecutionResult;
import pl.put.poznan.sorter.strategy.factory.SortFactory;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest(classes = SortingMadnessApplication.class)
class IterationLimitTest {

    @Autowired
    private SortFactory factory;

    @Test
    void shouldStopAtMaxIterationsAndReturnPartialResult() {
        List<Object> input = List.of(9, 4, 7, 1, 4, 2, 6, 3, 5, 0);
        SortConfig config = new SortConfig(SortConfig.SortOrder.ASC, null, 3);

        List<Object> expectedSortedElements = new ArrayList<>(input);
        expectedSortedElements.sort(Comparator.comparingInt(o -> (Integer) o));

        for (SortStrategy strategy : factory.getAllStrategies()) {
            SortExecutionResult result = strategy.sort(input, config);

            assertTrue(result.isLimitReached(),
                    strategy.getName() + ": nie ustawił limitReached=true po przekroczeniu limitu");
            assertEquals(3L, result.getIterationsUsed(),
                    strategy.getName() + ": zła liczba iteracji po zatrzymaniu");
            assertEquals(input.size(), result.getSortedItems().size(),
                    strategy.getName() + ": zgubił elementy przy częściowym wyniku");

            List<Object> actualSortedElements = new ArrayList<>(result.getSortedItems());
            actualSortedElements.sort(Comparator.comparingInt(o -> (Integer) o));

            assertEquals(expectedSortedElements, actualSortedElements,
                    strategy.getName() + ": częściowy wynik ma inne elementy niż wejście");
        }
    }

    @Test
    void shouldStopAfterSingleIterationWhenLimitIsOne() {
        List<Object> input = List.of(5, 3, 1, 4, 2);
        SortConfig config = new SortConfig(SortConfig.SortOrder.ASC, null, 1);

        for (SortStrategy strategy : factory.getAllStrategies()) {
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

        for (SortStrategy strategy : factory.getAllStrategies()) {
            int sufficientLimit = "bogo".equalsIgnoreCase(strategy.getName()) ? 100_000 : 1000;
            SortConfig config = new SortConfig(SortConfig.SortOrder.ASC, null, sufficientLimit);

            SortExecutionResult result = strategy.sort(input, config);

            assertFalse(result.isLimitReached(),
                    strategy.getName() + ": ustawił limitReached=true mimo że limit wystarczył");
            assertEquals(List.of(1, 2, 3, 4, 5), result.getSortedItems(),
                    strategy.getName() + ": nie posortował całej listy do końca");
        }
    }
}