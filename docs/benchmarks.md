# Analiza wydajności algorytmów sortowania (#19)

## Metodologia
- **Pomiar:** mediana z 7 uruchomień (po 3 przebiegach rozgrzewających JIT) za pomocą `System.nanoTime()`.
- **Powtarzalność:** stałe ziarno generatora (`Random(42)`), kierunek sortowania `ASC`.
- **Narzędzie:** `pl.put.poznan.sorter.benchmark.SortingBenchmarkRunner`.
- **Zakres:** 5 obecnie zmergowanych strategii (`bubble`, `insertion`, `merge`, `heap`, `quick`). Wyniki dla `radix` zostaną uzupełnione po zmergowaniu PR #35.

## Wyniki pomiarów

| Zestaw danych | bubble (ms) | insertion (ms) | merge (ms) | heap (ms) | quick (ms) | Najszybszy |
| :--- | ---: | ---: | ---: | ---: | ---: | :--- |
| Mały losowy (n=25, int) | 0.085 | 0.033 | 0.064 | 0.038 | 0.018 | **quick** |
| Duży losowy (n=5000, int) | 28.951 | 8.872 | 2.030 | 2.363 | 0.841 | **quick** |
| Duży losowy (n=5000, double) | 35.185 | 11.232 | 0.748 | 2.173 | 5.034 | **merge** |
| Duży losowy (n=5000, String) | 135.816 | 38.966 | 1.849 | 1.860 | 1.013 | **quick** |
| Prawie posortowany (n=5000, 2% zamian) | 47.410 | 1.317 | 0.979 | 0.696 | 0.306 | **quick** |
| Odwrócony (n=5000, int) | 68.298 | 51.687 | 0.863 | 0.659 | 0.254 | **quick** |
| Dużo duplikatów (n=3000, wartości 0..4) | 20.660 | 7.479 | 0.721 | 0.337 | 3.532 | **heap** |

## Wnioski do heurystyk automatycznego wyboru (#20)
1. **Duża liczba duplikatów:** `heap` (0.337 ms) i `merge` (0.721 ms) są wielokrotnie szybsze od `quick` (3.532 ms), który przy partycjonowaniu Lomuto degraduje się na powtarzających się wartościach. Przy niskiej liczbie unikalnych wartości należy wybierać **Heap Sort** (dla typów prostych) lub **Merge Sort** (gdy wymagana jest stabilność).
2. **Duże zbiory losowe i odwrócone (`int`, `String`):** najlepszy czas osiąga **Quick Sort** (0.254–1.013 ms) dzięki wyborowi pivota ze środka.
3. **Liczby zmiennoprzecinkowe (`double`) i obiekty JSON:** najbezpieczniejszym i stabilnym wyborem jest **Merge Sort** (0.748 ms dla `double`, zachowuje kolejność obiektów o równych kluczach).
4. **Małe zbiory (`n <= 32`) oraz dane niemal w pełni posortowane:** **Insertion Sort** (0.033 ms dla `n=25`) oraz **Quick Sort** (0.018 ms) mają pomijalny narzut rzędu dziesiątek mikrosekund; dla większych zbiorów nawet z 2% losowych zamian lepsze pozostają algorytmy $O(n \log n)$.
5. **Liczby całkowite po włączeniu `radix` (#35):** dla dużych zbiorów liczb całkowitych `radix` ($O(d \cdot n)$) będzie naturalnym kandydatem do dopisania przed `quick`.
6. **Bubble Sort:** konsekwentnie najwolniejszy w każdym teście (do 135.8 ms) – wykluczony z automatycznego wyboru w trybie `AUTO`.