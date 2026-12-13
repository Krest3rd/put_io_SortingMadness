package pl.put.poznan.sorter.strategy.factory;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import pl.put.poznan.sorter.exception.InvalidSortRequestException;
import pl.put.poznan.sorter.strategy.SortStrategy;

/**
 * Przechowuje wszystkie dostępne algorytmy sortowania i wyszukuje je po nazwie.
 * Nowy algorytm z adnotacją {@code @Component} jest dodawany automatycznie przez Springa.
 */
@Component
public class SortFactory {

    /** Algorytmy według nazwy (bez spacji na końcach, małymi literami). */
    private final Map<String, SortStrategy> strategiesByName;

    /**
     * Tworzy fabrykę z podanych strategii. Strategie bez nazwy są pomijane.
     *
     * @param strategies wszystkie strategie znalezione przez Springa
     */
    @Autowired
    public SortFactory(List<SortStrategy> strategies) {
        Map<String, SortStrategy> map = new LinkedHashMap<>();
        if (strategies != null) {
            for (SortStrategy strategy : strategies) {
                if (strategy != null && strategy.getName() != null) {
                    map.put(normalize(strategy.getName()), strategy);
                }
            }
        }
        this.strategiesByName = Collections.unmodifiableMap(map);
    }

    /**
     * Zwraca algorytm o podanej nazwie. Wielkość liter nie ma znaczenia.
     *
     * @param algorithmName nazwa algorytmu, np. "bubble"
     * @return strategia sortowania
     * @throws IllegalArgumentException gdy nazwa jest pusta lub nie ma takiego algorytmu
     */
    public SortStrategy getStrategy(String algorithmName) {
        if (algorithmName == null || algorithmName.trim().isEmpty()) {
            throw new InvalidSortRequestException("Algorithm name must not be blank");
        }
        String key = normalize(algorithmName);
        SortStrategy strategy = strategiesByName.get(key);
        if (strategy == null) {
            throw new InvalidSortRequestException("Unsupported sorting algorithm: " + algorithmName);
        }
        return strategy;
    }

    /**
     * Zwraca wszystkie dostępne algorytmy.
     *
     * @return nowa lista strategii
     */
    public List<SortStrategy> getAllStrategies() {
        return new ArrayList<>(strategiesByName.values());
    }

    /**
     * Sprawdza, czy istnieje algorytm o podanej nazwie.
     *
     * @param algorithmName nazwa algorytmu, może być null
     * @return true gdy algorytm jest dostępny
     */
    public boolean hasStrategy(String algorithmName) {
        if (algorithmName == null) {
            return false;
        }
        return strategiesByName.containsKey(normalize(algorithmName));
    }

    /**
     * Ujednolica nazwę algorytmu, żeby wielkość liter i spacje nie miały znaczenia.
     *
     * @param name nazwa algorytmu
     * @return nazwa bez spacji na końcach, małymi literami
     */
    private String normalize(String name) {
        return name.trim().toLowerCase(Locale.ROOT);
    }
}