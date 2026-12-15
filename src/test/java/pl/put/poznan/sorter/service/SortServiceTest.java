package pl.put.poznan.sorter.service;

import java.util.List;
import java.util.Map;
import java.util.stream.Stream;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import pl.put.poznan.sorter.dto.SortConfig;
import pl.put.poznan.sorter.dto.SortExecutionResult;
import pl.put.poznan.sorter.dto.SortRequest;
import pl.put.poznan.sorter.dto.SortResponse;
import pl.put.poznan.sorter.exception.InvalidSortRequestException;
import pl.put.poznan.sorter.strategy.SortStrategy;
import pl.put.poznan.sorter.strategy.factory.AlgorithmSelector;
import pl.put.poznan.sorter.strategy.factory.SortFactory;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@Tag("unit")
@ExtendWith(MockitoExtension.class)
class SortServiceTest {

    @Mock
    private SortFactory sortFactory;

    @Mock
    private AlgorithmSelector algorithmSelector;

    @InjectMocks
    private SortService sortService;

    static Stream<Arguments> differentDataTypesProvider() {
        return Stream.of(
                Arguments.of("Liczby całkowite (Integer)", "bubble", List.of(5, 1, 3, 2)),
                Arguments.of("Liczby zmiennoprzecinkowe (Double)", "merge", List.of(3.14, 1.41, 2.71)),
                Arguments.of("Napisy (String)", "insertion", List.of("zebra", "alfa", "beta")),
                Arguments.of("Obiekty JSON (Map)", "heap", List.of(
                        Map.of("id", 2, "name", "Jan"),
                        Map.of("id", 1, "name", "Anna"))));
    }

    @ParameterizedTest(name = "{0} -> algorytm: {1}")
    @MethodSource("differentDataTypesProvider")
    @DisplayName("Powinien wybrać i uruchomić wskazany algorytm dla różnych typów danych")
    void shouldSelectAndExecuteRequestedAlgorithmForDifferentDataTypes(
            String caseName,
            String algorithmName,
            List<Object> inputData) {
        SortRequest request = mock(SortRequest.class);
        SortConfig config = new SortConfig(null, null, null);
        SortStrategy strategy = mock(SortStrategy.class);
        SortExecutionResult executionResult = new SortExecutionResult(inputData, 4L, false);

        when(request.getSpecialMode()).thenReturn(null);
        when(request.getAlgorithms()).thenReturn(List.of(algorithmName));
        when(request.getData()).thenReturn(inputData);
        when(request.getOptions()).thenReturn(config);

        when(sortFactory.getStrategy(algorithmName)).thenReturn(strategy);
        when(strategy.getName()).thenReturn(algorithmName);
        when(strategy.sort(inputData, config)).thenReturn(executionResult);

        SortResponse response = sortService.sort(request);

        assertNotNull(response);
        assertEquals(1, response.getResults().size());
        verify(sortFactory, times(1)).getStrategy(algorithmName);
        verify(sortFactory, never()).getAllStrategies();
        verifyNoInteractions(algorithmSelector);
        verify(strategy, times(1)).sort(inputData, config);
    }

    @Test
    @DisplayName("Powinien uruchomić wiele algorytmów w kolejności z listy algorithms")
    void shouldExecuteMultipleAlgorithmsInOrder() {
        List<Object> data = List.of(4, 1, 3, 2);
        List<Object> sorted = List.of(1, 2, 3, 4);
        SortRequest request = mock(SortRequest.class);
        SortConfig config = new SortConfig(null, null, null);

        SortStrategy quickStrategy = mock(SortStrategy.class);
        SortStrategy heapStrategy = mock(SortStrategy.class);
        SortExecutionResult quickResult = new SortExecutionResult(sorted, 6L, false);
        SortExecutionResult heapResult = new SortExecutionResult(sorted, 8L, false);

        when(request.getSpecialMode()).thenReturn(null);
        when(request.getAlgorithms()).thenReturn(List.of("quick", "heap"));
        when(request.getData()).thenReturn(data);
        when(request.getOptions()).thenReturn(config);

        when(sortFactory.getStrategy("quick")).thenReturn(quickStrategy);
        when(sortFactory.getStrategy("heap")).thenReturn(heapStrategy);
        when(quickStrategy.getName()).thenReturn("quick");
        when(heapStrategy.getName()).thenReturn("heap");
        when(quickStrategy.sort(data, config)).thenReturn(quickResult);
        when(heapStrategy.sort(data, config)).thenReturn(heapResult);

        SortResponse response = sortService.sort(request);

        assertNotNull(response);
        assertEquals(2, response.getResults().size());
        assertEquals("quick", response.getResults().get(0).getAlgorithm());
        assertEquals("heap", response.getResults().get(1).getAlgorithm());
        verifyNoInteractions(algorithmSelector);
    }

    @ParameterizedTest(name = "specialMode = ''{0}''")
    @ValueSource(strings = { "AUTO", "auto", "Auto" })
    @DisplayName("Powinien użyć AlgorithmSelector gdy specialMode = 'AUTO' (case-insensitive)")
    void shouldUseAlgorithmSelectorWhenSpecialModeIsAuto(String specialMode) {
        List<Object> data = List.of(5, 1, 4, 2, 3);
        List<Object> sorted = List.of(1, 2, 3, 4, 5);
        SortRequest request = mock(SortRequest.class);
        SortConfig config = new SortConfig(null, null, null);
        SortStrategy selectedStrategy = mock(SortStrategy.class);
        SortExecutionResult executionResult = new SortExecutionResult(sorted, 9L, false);

        when(request.getSpecialMode()).thenReturn(specialMode);
        when(request.getAlgorithms()).thenReturn(null);
        when(request.getData()).thenReturn(data);
        when(request.getOptions()).thenReturn(config);

        when(algorithmSelector.selectOptimalStrategy(data, config)).thenReturn(selectedStrategy);
        when(selectedStrategy.getName()).thenReturn("insertion");
        when(selectedStrategy.sort(data, config)).thenReturn(executionResult);

        SortResponse response = sortService.sort(request);

        assertNotNull(response);
        assertEquals(1, response.getResults().size());
        verify(algorithmSelector, times(1)).selectOptimalStrategy(data, config);
        verify(selectedStrategy, times(1)).sort(data, config);
        verifyNoInteractions(sortFactory);
    }

    @Test
    @DisplayName("Powinien pobrać i uruchomić wszystkie strategie gdy specialMode = 'all'")
    void shouldExecuteAllStrategiesWhenSpecialModeIsAll() {
        List<Object> data = List.of(9, 2, 7, 1);
        List<Object> sorted = List.of(1, 2, 7, 9);
        SortRequest request = mock(SortRequest.class);
        SortConfig config = new SortConfig(null, null, null);

        SortStrategy strategy1 = mock(SortStrategy.class);
        SortStrategy strategy2 = mock(SortStrategy.class);
        SortExecutionResult result1 = new SortExecutionResult(sorted, 5L, false);
        SortExecutionResult result2 = new SortExecutionResult(sorted, 3L, false);

        when(request.getSpecialMode()).thenReturn("all");
        when(request.getAlgorithms()).thenReturn(null);
        when(request.getData()).thenReturn(data);
        when(request.getOptions()).thenReturn(config);

        when(sortFactory.getAllStrategies()).thenReturn(List.of(strategy1, strategy2));
        when(strategy1.getName()).thenReturn("bubble");
        when(strategy2.getName()).thenReturn("merge");
        when(strategy1.sort(data, config)).thenReturn(result1);
        when(strategy2.sort(data, config)).thenReturn(result2);

        SortResponse response = sortService.sort(request);

        assertNotNull(response);
        assertEquals(2, response.getResults().size());
        verify(sortFactory, times(1)).getAllStrategies();
        verify(sortFactory, never()).getStrategy(anyString());
        verifyNoInteractions(algorithmSelector);
        verify(strategy1, times(1)).sort(data, config);
        verify(strategy2, times(1)).sort(data, config);
    }

    @Test
    @DisplayName("Powinien przekazać wyjątek z fabryki przy niepoprawnej nazwie algorytmu")
    void shouldPropagateExceptionWhenAlgorithmNotFound() {
        SortRequest request = mock(SortRequest.class);
        when(request.getSpecialMode()).thenReturn(null);
        when(request.getAlgorithms()).thenReturn(List.of("invalid"));
        when(sortFactory.getStrategy("invalid"))
                .thenThrow(new InvalidSortRequestException("Unsupported sorting algorithm: invalid"));

        assertThrows(InvalidSortRequestException.class, () -> sortService.sort(request));
        verifyNoInteractions(algorithmSelector);
    }

    @Test
    @DisplayName("Powinien rzucić wyjątek gdy podano jednocześnie specialMode oraz algorithms")
    void shouldThrowExceptionWhenBothSpecialModeAndAlgorithmsProvided() {
        SortRequest request = mock(SortRequest.class);
        when(request.getSpecialMode()).thenReturn("auto");
        when(request.getAlgorithms()).thenReturn(List.of("quick"));

        assertThrows(InvalidSortRequestException.class, () -> sortService.sort(request));
        verifyNoInteractions(sortFactory, algorithmSelector);
    }

    @Test
    @DisplayName("Powinien rzucić wyjątek gdy nie podano ani specialMode ani algorithms")
    void shouldThrowExceptionWhenNeitherSpecialModeNorAlgorithmsProvided() {
        SortRequest request = mock(SortRequest.class);
        when(request.getSpecialMode()).thenReturn(null);
        when(request.getAlgorithms()).thenReturn(null);

        assertThrows(InvalidSortRequestException.class, () -> sortService.sort(request));
        verifyNoInteractions(sortFactory, algorithmSelector);
    }
}