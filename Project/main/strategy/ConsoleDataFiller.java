package Project.main.strategy;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

/**
 * Универсальная стратегия заполнения коллекции через ручной ввод.
 * Реализует паттерн "Стратегия" (DataFiller) на дженериках.
 */
public class ConsoleDataFiller<T> implements DataFiller<T> {
    
    // Поставщик (рецепт), который умеет запрашивать данные в консоли 
    // и возвращать готовый объект (Студента, Автобус или Юзера)
    private final Supplier<T> consoleSupplier;

    /**
     * Конструктор стратегии ручного ввода.
     * 
     * @param consoleSupplier Лямбда-выражение, внутри которого написан Scanner и валидация
     */
    public ConsoleDataFiller(Supplier<T> consoleSupplier) {
        this.consoleSupplier = consoleSupplier;
    }

    @Override
    public List<T> fill(int size) {
        List<T> list = new ArrayList<>();
        System.out.println("\n--- Запуск ручного ввода объектов ---");
        
        for (int i = 0; i < size; i++) {
            System.out.println("Ввод данных для объекта " + (i + 1) + " из " + size + ":");
            
            // Вызываем инструкцию ввода. Программа перейдет в Main, 
            // считает данные, проверит их и вернет сюда готовый объект Y.
            T object = consoleSupplier.get();
            
            list.add(object);
        }
        
        return list;
    }
}
