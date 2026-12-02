package strategy;


import collection.CustomArrayList;

public interface DataFiller<T> {
    CustomArrayList<T> fill (int size);
}
