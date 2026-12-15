package pl.put.poznan.sorter.service;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import pl.put.poznan.sorter.dto.AlgorithmResult;
import pl.put.poznan.sorter.dto.SortExecutionResult;
import pl.put.poznan.sorter.dto.SortRequest;
import pl.put.poznan.sorter.dto.SortResponse;
import pl.put.poznan.sorter.exception.InvalidSortRequestException;
import pl.put.poznan.sorter.strategy.ConditionalSortStrategy;
import pl.put.poznan.sorter.strategy.SortStrategy;
import pl.put.poznan.sorter.strategy.factory.AlgorithmSelector;
import pl.put.poznan.sorter.strategy.factory.SortFactory;

/**
 * Service coordinating sorting strategy selection, conditional skipping,
 * execution timing, and result aggregation.
 */
@Service
public class SortService {

    private final SortFactory sortFactory;
    private final AlgorithmSelector algorithmSelector;

    /**
     * Creates a {@code SortService} with the required strategy factory and
     * selector.
     *
     * @param sortFactory       factory resolving sorting strategies by name
     * @param algorithmSelector selector choosing an optimal strategy in
     *                          {@code auto} mode
     */
    @Autowired
    public SortService(SortFactory sortFactory, AlgorithmSelector algorithmSelector) {
        this.sortFactory = sortFactory;
        this.algorithmSelector = algorithmSelector;
    }

    /**
     * Executes requested sorting algorithms using either {@code specialMode} or
     * {@code algorithms}.
     *
     * @param request incoming sort request containing data, options, and selection
     *                mode
     * @return response with execution results and any skipped conditional
     *         algorithms
     */
    public SortResponse sort(SortRequest request) {
        List<SortStrategy> strategies = resolveStrategies(request);

        List<AlgorithmResult> results = new ArrayList<>();
        Map<String, String> skippedAlgorithms = new LinkedHashMap<>();

        for (SortStrategy strategy : strategies) {
            if (strategy instanceof ConditionalSortStrategy) {
                ConditionalSortStrategy conditional = (ConditionalSortStrategy) strategy;
                if (!conditional.canSort(request.getData(), request.getOptions())) {
                    skippedAlgorithms.put(conditional.getName(), conditional.getReason());
                    continue;
                }
            }
            long startTime = System.nanoTime();
            SortExecutionResult result = strategy.sort(request.getData(), request.getOptions());
            long executionTimeNs = System.nanoTime() - startTime;

            results.add(this.getAlgorithmResult(result, strategy.getName(), executionTimeNs));
        }

        return new SortResponse(results, skippedAlgorithms);
    }

    private List<SortStrategy> resolveStrategies(SortRequest request) {
        String specialMode = request.getSpecialMode();
        List<String> algorithms = request.getAlgorithms();

        boolean hasSpecialMode = specialMode != null && !specialMode.isBlank();
        boolean hasAlgorithms = algorithms != null && !algorithms.isEmpty();

        if (algorithms != null && algorithms.isEmpty()) {
            throw new InvalidSortRequestException("'algorithms' list must not be empty");
        }

        if (hasSpecialMode == hasAlgorithms) {
            throw new InvalidSortRequestException(
                    "Provide either 'specialMode' ('all' or 'auto') or 'algorithms', but not both");
        }

        List<SortStrategy> resolved = new ArrayList<>();

        if (hasSpecialMode) {
            if ("all".equalsIgnoreCase(specialMode)) {
                resolved.addAll(sortFactory.getAllStrategies());
            } else if ("auto".equalsIgnoreCase(specialMode)) {
                resolved.add(algorithmSelector.selectOptimalStrategy(request.getData(), request.getOptions()));
            } else {
                throw new InvalidSortRequestException(
                        "Unsupported specialMode: " + specialMode + " (expected 'all' or 'auto')");
            }
            return resolved;
        }

        for (String name : algorithms) {
            if (name == null || name.isBlank()) {
                throw new InvalidSortRequestException("Algorithm name in 'algorithms' must not be blank");
            }
            resolved.add(this.getStrategy(name));
        }
        return resolved;
    }

    private SortStrategy getStrategy(String algorithmName) {
        return this.sortFactory.getStrategy(algorithmName);
    }

    private AlgorithmResult getAlgorithmResult(
            SortExecutionResult sortExecutionResult,
            String algorithmName,
            long executionTimeNs) {
        return new AlgorithmResult(
                /* algorithmName */ algorithmName,
                /* sortedData */ sortExecutionResult.getSortedItems(),
                /* executionTimeMs */ executionTimeNs / 1_000_000.0,
                /* iterationsUsed */ sortExecutionResult.getIterationsUsed(),
                /* limitReached */ sortExecutionResult.isLimitReached());
    }
}