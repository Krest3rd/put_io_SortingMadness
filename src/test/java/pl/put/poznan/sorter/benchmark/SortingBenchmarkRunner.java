package pl.put.poznan.sorter.benchmark;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Random;
import pl.put.poznan.sorter.dto.SortConfig;
import pl.put.poznan.sorter.exception.InvalidSortRequestException;
import pl.put.poznan.sorter.strategy.SortStrategy;
import pl.put.poznan.sorter.strategy.impl.BubbleSortStrategy;
import pl.put.poznan.sorter.strategy.impl.HeapSortStrategy;
import pl.put.poznan.sorter.strategy.impl.InsertionSortStrategy;
import pl.put.poznan.sorter.strategy.impl.MergeSortStrategy;
import pl.put.poznan.sorter.strategy.impl.QuickSortStrategy;
// import pl.put.poznan.sorter.strategy.impl.RadixSortStrategy; // TODO: odkomentuj po mergu #35

public class SortingBenchmarkRunner {

    private static final int WARMUP_RUNS = 3;
    private static final int MEASURED_RUNS = 7;

    public static void main(String[] args) {
        List<SortStrategy> strategies = List.of(
                new BubbleSortStrategy(),
                new InsertionSortStrategy(),
                new MergeSortStrategy(),
                new HeapSortStrategy(),
                new QuickSortStrategy()
                // , new RadixSortStrategy() // TODO: odkomentuj po mergu #35
        );

        Map<String, List<Object>> datasets = prepareDatasets();
        SortConfig ascConfig = new SortConfig(SortConfig.SortOrder.ASC, null, null);

        // Nagłówek tabeli Markdown
        StringBuilder header = new StringBuilder("| Zestaw danych |");
        StringBuilder sep = new StringBuilder("| :--- |");
        for (SortStrategy strategy : strategies) {
            header.append(" ").append(strategy.getName()).append(" (ms) |");
            sep.append(" ---: |");
        }
        header.append(" Najszybszy |");
        sep.append(" :--- |");

        System.out.println(header);
        System.out.println(sep);

        for (Map.Entry<String, List<Object>> entry : datasets.entrySet()) {
            String datasetName = entry.getKey();
            List<Object> data = entry.getValue();

            StringBuilder row = new StringBuilder("| " + datasetName + " |");
            String bestAlgo = "-";
            double bestTimeMs = Double.MAX_VALUE;

            for (SortStrategy strategy : strategies) {
                String cell;
                try {
                    double medianMs = measureMedianMs(strategy, data, ascConfig);
                    cell = String.format(Locale.US, "%.3f", medianMs);
                    if (medianMs < bestTimeMs) {
                        bestTimeMs = medianMs;
                        bestAlgo = strategy.getName();
                    }
                } catch (InvalidSortRequestException ex) {
                    cell = "N/A";
                } catch (StackOverflowError err) {
                    cell = "StackOverflow";
                }
                row.append(" ").append(cell).append(" |");
            }
            row.append(" **").append(bestAlgo).append("** |");
            System.out.println(row);
        }
    }

    private static double measureMedianMs(SortStrategy strategy, List<Object> data, SortConfig config) {
        // Rozgrzewka JIT
        for (int i = 0; i < WARMUP_RUNS; i++) {
            strategy.sort(data, config);
        }

        List<Long> timesNs = new ArrayList<>(MEASURED_RUNS);
        for (int i = 0; i < MEASURED_RUNS; i++) {
            long start = System.nanoTime();
            strategy.sort(data, config);
            timesNs.add(System.nanoTime() - start);
        }
        Collections.sort(timesNs);
        return timesNs.get(MEASURED_RUNS / 2) / 1_000_000.0;
    }

    private static Map<String, List<Object>> prepareDatasets() {
        Random rnd = new Random(42); // stały seed = powtarzalne wyniki
        Map<String, List<Object>> datasets = new LinkedHashMap<>();

        datasets.put("Mały losowy (n=25, int)", randomInts(25, 1000, rnd));
        datasets.put("Duży losowy (n=5000, int)", randomInts(5000, 100_000, rnd));
        datasets.put("Duży losowy (n=5000, double)", randomDoubles(5000, rnd));
        datasets.put("Duży losowy (n=5000, String)", randomStrings(5000, rnd));
        datasets.put("Prawie posortowany (n=5000, 2% zamian)", nearlySortedInts(5000, 0.02, rnd));
        datasets.put("Odwrócony (n=5000, int)", reversedInts(5000));
        datasets.put("Dużo duplikatów (n=3000, wartości 0..4)", randomInts(3000, 5, rnd));

        return datasets;
    }

    private static List<Object> randomInts(int size, int bound, Random rnd) {
        List<Object> list = new ArrayList<>(size);
        for (int i = 0; i < size; i++) {
            list.add(rnd.nextInt(bound));
        }
        return list;
    }

    private static List<Object> randomDoubles(int size, Random rnd) {
        List<Object> list = new ArrayList<>(size);
        for (int i = 0; i < size; i++) {
            list.add(rnd.nextDouble() * 10_000.0);
        }
        return list;
    }

    private static List<Object> randomStrings(int size, Random rnd) {
        List<Object> list = new ArrayList<>(size);
        for (int i = 0; i < size; i++) {
            list.add("str_" + String.format("%05d", rnd.nextInt(100_000)));
        }
        return list;
    }

    private static List<Object> nearlySortedInts(int size, double swapRatio, Random rnd) {
        List<Object> list = new ArrayList<>(size);
        for (int i = 0; i < size; i++) {
            list.add(i);
        }
        int swaps = (int) (size * swapRatio);
        for (int i = 0; i < swaps; i++) {
            int a = rnd.nextInt(size);
            int b = rnd.nextInt(size);
            Collections.swap(list, a, b);
        }
        return list;
    }

    private static List<Object> reversedInts(int size) {
        List<Object> list = new ArrayList<>(size);
        for (int i = size; i > 0; i--) {
            list.add(i);
        }
        return list;
    }
}