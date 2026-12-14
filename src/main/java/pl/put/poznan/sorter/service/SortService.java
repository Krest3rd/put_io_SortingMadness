package pl.put.poznan.sorter.service;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import pl.put.poznan.sorter.dto.*;
import pl.put.poznan.sorter.strategy.ConditionalSortStrategy;
import pl.put.poznan.sorter.strategy.SortStrategy;
import pl.put.poznan.sorter.strategy.factory.SortFactory;

@Service
public class SortService {

    private final SortFactory sortFactory;

    @Autowired
    public SortService(SortFactory sortFactory) {
        this.sortFactory = sortFactory;
    }

    public SortResponse sort(SortRequest request) {
        List<SortStrategy> strategies = new ArrayList<SortStrategy>();
        if (request.getAlgorithmName().equals("all")) {
            strategies = sortFactory.getAllStrategies();
        } else {
            SortStrategy strategy = this.getStrategy(request.getAlgorithmName());
            strategies.add(strategy);
        }

        List<AlgorithmResult> results = new ArrayList<AlgorithmResult>();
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

    private SortStrategy getStrategy(String algorithmName) {
        return this.sortFactory.getStrategy(algorithmName);
    }

    private AlgorithmResult getAlgorithmResult(
        SortExecutionResult sortExecutionResult,
        String algorithmName,
        long executionTimeNs
    ) {
        return new AlgorithmResult(
            /* algorithmName */ algorithmName,
            /* sortedData */sortExecutionResult.getSortedItems(),
            /* executionTimeMs */executionTimeNs/1_000_000.0,
            /* iterationsUsed */sortExecutionResult.getIterationsUsed(),
            /* limitReached */sortExecutionResult.isLimitReached()
        );
    }
}
