package Project.main.strategy;

import Project.main.CustomArrayList;


public interface DataFiller<T> {
    CustomArrayList<T> fill (int size);
}
