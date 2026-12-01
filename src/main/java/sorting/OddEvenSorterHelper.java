package sorting;

import collection.CustomArrayList;

import java.util.Comparator;
import java.util.function.BiConsumer;

public class OddEvenSorterHelper {

    public static <T> void sort(CustomArrayList<T> list, OddEvenComparator<T> comparator,
                                BiConsumer<CustomArrayList<T>, Comparator<T>> standardSortAlgorithm) {

        CustomArrayList<T> evenElements = new CustomArrayList<>();
        CustomArrayList<T> oddElements = new CustomArrayList<>();

        // 1. Разбираем список на чётные и нечётные по значению поля
        for (int i = 0; i < list.size(); i++) {
            long value = comparator.fieldExtractor().applyAsLong(list.get(i));
            if (value % 2 == 0) {
                evenElements.add(list.get(i));
            } else {
                oddElements.add(list.get(i)); // нечётные сохраняют исходный порядок
            }
        }

        if (evenElements.size() <= 1) return; // сортировать нечего

        // 2. Сортируем только чётные элементы твоим алгоритмом (merge sort)
        standardSortAlgorithm.accept(evenElements, comparator.baseComparator());

        // 3. Пишем обратно: сначала чётные (отсортированные), затем нечётные как были
        int k = 0;
        for (int i = 0; i < evenElements.size(); i++) {
            list.set(k++, evenElements.get(i));
        }
        for (int i = 0; i < oddElements.size(); i++) {
            list.set(k++, oddElements.get(i));
        }
    }
}