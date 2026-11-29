package Project.main.strategy;

import java.util.List;

public interface DataFiller<T> {
    List<T> fill (int size);
}
