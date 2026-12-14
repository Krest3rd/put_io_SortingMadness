package pl.put.poznan.sorter.strategy;

import org.junit.jupiter.api.Test;
import pl.put.poznan.sorter.dto.SortConfig;
import pl.put.poznan.sorter.dto.SortExecutionResult;

import java.util.Arrays;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class SortStrategyContractTest {
    
    private final SortStrategy dummyStrategy = new SortStrategy() {
        @Override
        public String getName() {
            return "dummy";
        }

        @Override
        public SortExecutionResult sort(List<Object> items, SortConfig config) {
            List<Object> copy = copyItems(items);
            return new SortExecutionResult(copy, 0, false);
        }
    };

    @Test
    void copyItemsShouldCreateIndependentCopyAndHandleNull() {
        List<Object> original = Arrays.asList(3, 1, 2);
        List<Object> copy = dummyStrategy.copyItems(original);

        assertEquals(original, copy);
        assertNotSame(original, copy, "copyItems powinno zwracać nową instancję listy");

        List<Object> emptyFromNull = dummyStrategy.copyItems(null);
        assertNotNull(emptyFromNull);
        assertTrue(emptyFromNull.isEmpty());
    }

    @Test
    void resolveConfigShouldReturnDefaultWhenNullPassed() {
        SortConfig resolved = dummyStrategy.resolveConfig(null);

        assertNotNull(resolved);
        assertEquals(SortConfig.SortOrder.ASC, resolved.getOrder());
        assertNull(resolved.getProperty());
        assertEquals(Integer.MAX_VALUE, resolved.getMaxIterations());
    }

    @Test
    void extractValueShouldHandlePrimitivesAndMaps() {
        assertEquals(42, dummyStrategy.extractValue(42, null));
        assertEquals(42, dummyStrategy.extractValue(42, "   "));

        Map<String, Object> person = Map.of("name", "Jan", "age", 25);
        assertEquals("Jan", dummyStrategy.extractValue(person, "name"));
        assertEquals(25, dummyStrategy.extractValue(person, "age"));

        assertThrows(IllegalArgumentException.class,
                () -> dummyStrategy.extractValue(42, "age"),
                "Wyciąganie właściwości z typu prostego powinno rzucić IllegalArgumentException");
    }

    @Test
    void compareValuesAndShouldSwapShouldRespectOrderAndNulls() {
        //Liczby
        assertTrue(dummyStrategy.compareValues(10, 2, SortConfig.SortOrder.ASC) > 0);
        assertTrue(dummyStrategy.compareValues(10, 2, SortConfig.SortOrder.DESC) < 0);
        assertTrue(dummyStrategy.shouldSwap(10, 2, SortConfig.SortOrder.ASC));
        assertFalse(dummyStrategy.shouldSwap(10, 2, SortConfig.SortOrder.DESC));

        //Teksty
        assertTrue(dummyStrategy.compareValues("ala", "kot", SortConfig.SortOrder.ASC) < 0);
        assertTrue(dummyStrategy.compareValues("ala", "kot", SortConfig.SortOrder.DESC) > 0);

        //Wartości null w sortowaniu
        assertTrue(dummyStrategy.compareValues(null, 5, SortConfig.SortOrder.ASC) > 0);
        assertTrue(dummyStrategy.compareValues(null, 5, SortConfig.SortOrder.DESC) < 0);
        assertEquals(0, dummyStrategy.compareValues(null, null, SortConfig.SortOrder.ASC));
    }
}