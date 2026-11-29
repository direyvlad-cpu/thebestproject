package Project.main.comparator;

import java.util.Comparator;

public record NamedComparator<T>(String name, Comparator<T> comparator) {
}
