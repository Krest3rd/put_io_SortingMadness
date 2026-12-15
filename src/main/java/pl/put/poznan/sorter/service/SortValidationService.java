package pl.put.poznan.sorter.service;

import java.util.List;
import java.util.Map;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import pl.put.poznan.sorter.dto.SortConfig;
import pl.put.poznan.sorter.dto.SortRequest;
import pl.put.poznan.sorter.exception.InvalidSortRequestException;
import pl.put.poznan.sorter.strategy.factory.SortFactory;

/**
 * Validates incoming {@link SortRequest} payloads, enforcing XOR algorithm
 * selection,
 * valid algorithm names or special modes, non-empty data, and scalar/property
 * type consistency.
 */
@Service
public class SortValidationService {

    private final SortFactory sortFactory;

    /**
     * Creates a {@code SortValidationService} backed by the given
     * {@link SortFactory}.
     *
     * @param sortFactory factory used to verify that requested algorithm names
     *                    exist
     */
    @Autowired
    public SortValidationService(SortFactory sortFactory) {
        this.sortFactory = sortFactory;
    }

    /**
     * Validates a {@link SortRequest} before sorting execution.
     *
     * @param request sort request to validate
     */
    public void validate(SortRequest request) {
        if (request == null) {
            throw new InvalidSortRequestException("Sort request must not be null.");
        }

        List<Object> data = request.getData();
        if (data == null || data.isEmpty()) {
            throw new InvalidSortRequestException("Data list must not be null or empty.");
        }

        validateAlgorithmSelection(request);

        SortConfig options = request.getOptions();
        if (options != null) {
            validateDataConsistency(data, options.getProperty());
        }
    }

    private void validateAlgorithmSelection(SortRequest request) {
        String specialMode = request.getSpecialMode();
        List<String> algorithms = request.getAlgorithms();

        boolean hasSpecialMode = specialMode != null && !specialMode.isBlank();
        boolean hasAlgorithms = algorithms != null && !algorithms.isEmpty();

        if (algorithms != null && algorithms.isEmpty()) {
            throw new InvalidSortRequestException("'algorithms' list must not be empty.");
        }

        if (hasSpecialMode == hasAlgorithms) {
            throw new InvalidSortRequestException(
                    "Provide either 'specialMode' ('all' or 'auto') or 'algorithms', but not both.");
        }

        if (hasSpecialMode) {
            if (!"all".equalsIgnoreCase(specialMode) && !"auto".equalsIgnoreCase(specialMode)) {
                throw new InvalidSortRequestException(
                        "Unsupported specialMode '" + specialMode + "'. Expected 'all' or 'auto'.");
            }
            return;
        }

        for (String name : algorithms) {
            if (name == null || name.isBlank()) {
                throw new InvalidSortRequestException("Algorithm name in 'algorithms' must not be blank.");
            }
            sortFactory.getStrategy(name);
        }
    }

    private void validateDataConsistency(List<Object> data, String property) {
        Object first = data.get(0);
        if (first == null) {
            throw new InvalidSortRequestException("Data elements must not be null.");
        }

        if (property != null && !property.isBlank()) {
            Class<?> expectedPropertyType = null;

            for (Object item : data) {
                if (!(item instanceof Map)) {
                    throw new InvalidSortRequestException(
                            "When 'property' is specified, data elements must be JSON objects/maps.");
                }

                Map<?, ?> map = (Map<?, ?>) item;
                if (!map.containsKey(property)) {
                    throw new InvalidSortRequestException(
                            "Missing property '" + property + "' in one of the elements.");
                }

                Object value = map.get(property);
                if (!isScalar(value)) {
                    throw new InvalidSortRequestException(
                            "Property '" + property + "' must have a scalar value (String, Number, or Boolean).");
                }

                if (expectedPropertyType == null) {
                    expectedPropertyType = value.getClass();
                } else if (!areCompatibleTypes(expectedPropertyType, value.getClass())) {
                    throw new InvalidSortRequestException(
                            "Inconsistent types for property '" + property + "': expected "
                                    + expectedPropertyType.getSimpleName() + ", got "
                                    + value.getClass().getSimpleName());
                }
            }
            return;
        }

        Class<?> expectedType = first.getClass();
        if (!isScalar(first)) {
            throw new InvalidSortRequestException(
                    "Data elements must be scalar values when 'property' is not specified.");
        }

        for (Object item : data) {
            if (item == null || !areCompatibleTypes(expectedType, item.getClass())) {
                throw new InvalidSortRequestException(
                        "Inconsistent element types in data: expected " + expectedType.getSimpleName());
            }
        }
    }

    private boolean isScalar(Object value) {
        return value instanceof String
                || value instanceof Number
                || value instanceof Boolean;
    }

    private boolean areCompatibleTypes(Class<?> expected, Class<?> actual) {
        if (expected.equals(actual)) {
            return true;
        }
        // Allow comparing different numeric types (e.g., Integer and Double)
        return Number.class.isAssignableFrom(expected) && Number.class.isAssignableFrom(actual);
    }
}