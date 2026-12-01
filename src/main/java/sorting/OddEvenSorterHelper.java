package sorting;

import collection.CustomArrayList;

import java.util.Comparator;
import java.util.function.BiConsumer;

public class OddEvenSorterHelper {

    public static <T> void sort(CustomArrayList<T> list, OddEvenComparator<T> comparator,
                                BiConsumer<CustomArrayList<T>, Comparator<? super T>> standardSortAlgorithm) {

        CustomArrayList<T> evenElements = new CustomArrayList<>();
        CustomArrayList<Integer> evenIndices = new CustomArrayList<>();

        // 1. Находим чётные элементы и запоминаем их индексы
        for (int i = 0; i < list.size(); i++) {
            T element = list.get(i);
            long value = comparator.fieldExtractor().applyAsLong(element);

            if (value % 2 == 0) {
                evenElements.add(element);
                evenIndices.add(i);
            }
        }

        if (evenElements.size() <= 1) return; // сортировать нечего

        // 2. Сортируем только чётные элементы
        standardSortAlgorithm.accept(evenElements, comparator.baseComparator());

        // 3. Возвращаем отсортированные чётные элементы строго на их ПРЕЖНИЕ МЕСТА
        for (int i = 0; i < evenIndices.size(); i++) {
            list.set(evenIndices.get(i), evenElements.get(i));
        }
    }
}