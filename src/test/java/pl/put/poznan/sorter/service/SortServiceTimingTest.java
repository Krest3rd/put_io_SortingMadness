package pl.put.poznan.sorter.service;

import org.junit.jupiter.api.Test;
import pl.put.poznan.sorter.dto.*;
import pl.put.poznan.sorter.strategy.SortStrategy;
import pl.put.poznan.sorter.strategy.factory.AlgorithmSelector;
import pl.put.poznan.sorter.strategy.factory.SortFactory;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class SortServiceTimingTest {

    @Test
    void shouldMeasurePositiveExecutionTimeInMilliseconds() {
        SortStrategy slowStrategy = new SortStrategy() {
            @Override
            public String getName() {
                return "slow-test";
            }

            @Override
            public SortExecutionResult sort(List<Object> items, SortConfig config) {
                try {
                    Thread.sleep(15);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
                return new SortExecutionResult(items, 5L, false);
            }
        };

        SortFactory factory = new SortFactory(List.of(slowStrategy));
        AlgorithmSelector selector = new AlgorithmSelector(factory);
        SortService sortService = new SortService(factory, selector);

        SortRequest request = new SortRequest();
        request.setAlgorithms(List.of("slow-test"));
        request.setData(List.of(3, 1, 2));
        request.setOptions(new SortConfig(SortConfig.SortOrder.ASC, null, null));

        SortResponse response = sortService.sort(request);

        assertNotNull(response);
        assertEquals(1, response.getResults().size());

        AlgorithmResult result = response.getResults().get(0);
        assertEquals("slow-test", result.getAlgorithm());
        assertEquals(List.of(3, 1, 2), result.getSortedData());
        assertEquals(5L, result.getIterationsUsed());
        assertFalse(result.isLimitReached());
        assertTrue(result.getExecutionTimeMs() >= 10.0,
                "Czas wykonania powinien zostać poprawnie zmierzony w milisekundach (>= 10 ms)");
    }
}