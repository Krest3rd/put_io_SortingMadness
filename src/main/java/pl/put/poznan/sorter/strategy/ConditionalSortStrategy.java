package pl.put.poznan.sorter.strategy;

import java.util.List;
import pl.put.poznan.sorter.dto.SortConfig;

/**
 * Extension of {@link SortStrategy} for algorithms that only apply to
 * specific input data or configurations.
 */
public interface ConditionalSortStrategy extends SortStrategy {

    /**
     * Checks whether this strategy can sort the given items under the provided
     * configuration.
     *
     * @param items  input elements to evaluate
     * @param config effective sorting configuration
     * @return {@code true} if this strategy can sort the input, {@code false}
     *         otherwise
     */
    default boolean canSort(List<Object> items, SortConfig config) {
        return true;
    }

    /**
     * Returns the reason why this strategy was skipped when {@link #canSort}
     * returns {@code false}.
     *
     * @return human-readable skip reason
     */
    default String getReason() {
        return "Input data is not supported by this sorting algorithm";
    }
}