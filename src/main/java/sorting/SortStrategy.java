package sorting;

import collection.CustomArrayList;

import java.util.Comparator;

public interface SortStrategy<T> {
    void sort(CustomArrayList<T> list, Comparator<? super T> comparator);
}