package Project.main.sorting;

import java.util.Comparator;
import java.util.function.ToLongFunction;

public record OddEvenOrdering<T>(ToLongFunction<T> fieldExtractor,
                                 Comparator<T> baseComparator) implements OddEvenComparator<T> {

    @Override
    public int compare(T o1, T o2) {
        return baseComparator.compare(o1, o2);
    }
}