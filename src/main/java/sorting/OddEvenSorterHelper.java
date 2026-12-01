package sorting;

import collection.CustomArrayList;

import java.util.Comparator;
import java.util.function.BiConsumer;

public class OddEvenSorterHelper {

    public static <T> void sort(CustomArrayList<T> list, OddEvenComparator<T> comparator,
                                BiConsumer<CustomArrayList<T>, Comparator<T>> standardSortAlgorithm) {

<<<<<<< HEAD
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
=======

        CustomArrayList<T> evenElements = new CustomArrayList<>();
        CustomArrayList<Integer> evenIndices = new CustomArrayList<>();

            // 1. Проходим по списку и находим чётные элементы
            for (int i = 0; i < list.size(); i++) {
                T element = list.get(i);
                long value = comparator.fieldExtractor().applyAsLong(element);

                // Задание 6: если значение чётное - запоминаем индекс и сам элемент
                if (value % 2 == 0) {
                    evenElements.add(element);
                    evenIndices.add(i);
                }
            }

            if (evenElements.size() <= 1) return; // Сортировать нечего

            // 2. Сортируем только вытащенные чётные элементы твоим алгоритмом
            standardSortAlgorithm.accept(evenElements, comparator.baseComparator());

            // 3. Вставляем отсортированные чётные элементы обратно по их индексам
            for (int i = 0; i < evenIndices.size(); i++) {
                list.set(evenIndices.get(i), evenElements.get(i));
            }
    }

>>>>>>> 0f1a5ad1252d6b4f19eaebf552c29a4aff6a6216
}