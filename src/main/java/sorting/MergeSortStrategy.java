package sorting;

import java.util.Comparator;

import collection.CustomArrayList;

public class MergeSortStrategy<T> implements SortStrategy<T> {

    @Override
    public void sort(CustomArrayList<T> list, Comparator<? super T> comparator) {
        if (list == null || list.size() <= 1) return;

        if (comparator instanceof OddEvenComparator<?> oddEven) {
            @SuppressWarnings("unchecked")
            OddEvenComparator<T> typed = (OddEvenComparator<T>) oddEven;
            OddEvenSorterHelper.sort(list, typed, (l, c) -> this.performStandardSort(l, c));
            return;
        }

        performStandardSort(list, comparator);
    }

    public void performStandardSort(CustomArrayList<T> subList, Comparator<? super T> comparator) {
        if (subList.size() <= 1) return;

        int mid = subList.size() / 2;
        CustomArrayList<T> left = new CustomArrayList<>(mid);
        for (int i = 0; i < mid; i++) {
            left.add(subList.get(i));
        }

        CustomArrayList<T> right = new CustomArrayList<>(subList.size() - mid);
        for (int i = mid; i < subList.size(); i++) {
            right.add(subList.get(i));
        }

        performStandardSort(left, comparator);  // Рекурсивный вызов
        performStandardSort(right, comparator); // Рекурсивный вызов

        merge(subList, left, right, comparator);
    }

    private void merge(CustomArrayList<T> result, CustomArrayList<T> left, CustomArrayList<T> right, Comparator<? super T> comparator) {
        int i = 0, j = 0, k = 0;
        while (i < left.size() && j < right.size()) {
            if (comparator.compare(left.get(i), right.get(j)) <= 0) {
                result.set(k++, left.get(i++));
            } else {
                result.set(k++, right.get(j++));
            }
        }
        while (i < left.size()) result.set(k++, left.get(i++));
        while (j < right.size()) result.set(k++, right.get(j++));
    }
}