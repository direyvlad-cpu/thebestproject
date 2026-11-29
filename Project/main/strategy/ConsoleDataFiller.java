package Project.main.strategy;

import Project.main.CustomArrayList;
import Project.main.validation.DataValidator;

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
    public CustomArrayList<T> fill(int size) {
        DataValidator.validatePositiveInt(size, "Размер коллекции");
        CustomArrayList<T> list = new CustomArrayList<>(size);
        System.out.println("\n--- Запуск ручного ввода объектов ---");

        for (int i = 0; i < size; i++) {
            System.out.println("Ввод данных для объекта " + (i + 1) + " из " + size + ":");
            list.add(consoleSupplier.get());
        }
        return list;
    }
}
