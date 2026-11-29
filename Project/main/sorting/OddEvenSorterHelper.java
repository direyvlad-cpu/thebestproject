package Project.main.sorting;

import Project.main.CustomArrayList;

import java.util.Comparator;
import java.util.function.BiConsumer;

public class OddEvenSorterHelper {

    public static <T> void sort(CustomArrayList<T> list, OddEvenComparator<T> comparator,
                                BiConsumer<CustomArrayList<T>, Comparator<T>> standardSortAlgorithm) {


        CustomArrayList<T> evenElements = new CustomArrayList<>();
        CustomArrayList<Integer> evenIndices = new CustomArrayList<>();

            // 1. Проходим по списку и находим чётные элементы
            for (int i = 0; i < list.size(); i++) {
                T element = list.get(i);
                long value = comparator.getFieldExtractor().applyAsLong(element);

                // Задание 6: если значение чётное - запоминаем индекс и сам элемент
                if (value % 2 == 0) {
                    evenElements.add(element);
                    evenIndices.add(i);
                }
            }

            if (evenElements.size() <= 1) return; // Сортировать нечего

            // 2. Сортируем только вытащенные чётные элементы твоим алгоритмом
            standardSortAlgorithm.accept(evenElements, comparator.getBaseComparator());

            // 3. Вставляем отсортированные чётные элементы обратно по их индексам
            for (int i = 0; i < evenIndices.size(); i++) {
                list.set(evenIndices.get(i), evenElements.get(i));
            }
    }

}