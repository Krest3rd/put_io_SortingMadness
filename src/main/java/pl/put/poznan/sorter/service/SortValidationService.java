package pl.put.poznan.sorter.service;

import java.util.List;
import java.util.Map;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import pl.put.poznan.sorter.dto.SortConfig;
import pl.put.poznan.sorter.dto.SortRequest;
import pl.put.poznan.sorter.strategy.factory.SortFactory;

@Service
public class SortValidationService {

    private final SortFactory sortFactory;

    @Autowired
    public SortValidationService(SortFactory sortFactory) {
        this.sortFactory = sortFactory;
    }

    public void validate(SortRequest request) {
        if (request == null) {
            throw new IllegalArgumentException("Sort request must not be null.");
        }

        List<Object> data = request.getData();
        if (data == null || data.isEmpty()) {
            throw new IllegalArgumentException("Data list must not be null or empty.");
        }

        validateAlgorithm(request.getAlgorithmName());

        SortConfig options = request.getOptions();
        if (options != null) {
            validateMaxIterations(options.getMaxIterations());
            validateDataConsistency(data, options.getProperty());
        }
    }

    private void validateMaxIterations(Integer maxIterations) {
        if (maxIterations != null && maxIterations <= 0) {
            throw new IllegalArgumentException("maxIterations must be greater than 0.");
        }
    }

    private void validateAlgorithm(String algorithm) {
        if (algorithm == null || algorithm.isBlank()) {
            return;
        }
        if ("all".equalsIgnoreCase(algorithm) || "auto".equalsIgnoreCase(algorithm)) {
            return;
        }

        sortFactory.getStrategy(algorithm);
    }

    private void validateDataConsistency(List<Object> data, String property) {
        Object first = data.get(0);
        if (first == null) {
            throw new IllegalArgumentException("Data elements must not be null.");
        }

        if (property != null && !property.isBlank()) {
            Class<?> expectedPropertyType = null;

            for (Object item : data) {
                if (!(item instanceof Map)) {
                    throw new IllegalArgumentException(
                            "When 'property' is specified, data elements must be JSON objects/maps.");
                }

                Map<?, ?> map = (Map<?, ?>) item;
                if (!map.containsKey(property)) {
                    throw new IllegalArgumentException(
                            "Missing property '" + property + "' in one of the elements.");
                }

                Object value = map.get(property);
                if (!isScalar(value)) {
                    throw new IllegalArgumentException(
                            "Property '" + property + "' must have a scalar value (String, Number, or Boolean).");
                }

                if (expectedPropertyType == null) {
                    expectedPropertyType = value.getClass();
                } else if (!areCompatibleTypes(expectedPropertyType, value.getClass())) {
                    throw new IllegalArgumentException(
                            "Inconsistent types for property '" + property + "': expected "
                                    + expectedPropertyType.getSimpleName() + ", got "
                                    + value.getClass().getSimpleName());
                }
            }
            return;
        }

        Class<?> expectedType = first.getClass();
        if (!isScalar(first)) {
            throw new IllegalArgumentException("Data elements must be scalar values when 'property' is not specified.");
        }

        for (Object item : data) {
            if (item == null || !areCompatibleTypes(expectedType, item.getClass())) {
                throw new IllegalArgumentException(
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
        // Pozwól na porównywanie różnych typów liczbowych (np. Integer i Double)
        return Number.class.isAssignableFrom(expected) && Number.class.isAssignableFrom(actual);
    }
}
