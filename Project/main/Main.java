package Project.main;

import Project.main.comparator.BusComparators;
import Project.main.comparator.NamedComparator;
import Project.main.comparator.StudentComparators;
import Project.main.comparator.UserComparators;
import Project.main.model.Bus;
import Project.main.model.Student;
import Project.main.model.User;
import Project.main.sorting.*;
import Project.main.strategy.*;
import Project.main.validation.*;



import java.nio.file.Path;
import java.util.Comparator;
import java.util.List;
import java.util.Scanner;
import java.util.function.Function;
import java.util.Random;

/**
 * Главный класс приложения управления сущностями (Студенты, Автобусы, Пользователи).
 * Обеспечивает циклическое меню, выбор стратегий заполнения и выполнение кастомных сортировок.
 */
public class Main {

    private static final Scanner SCANNER = new Scanner(System.in);

    public static void main(String[] args) {

        while (true) {
            System.out.println("""
                    Выберите класс для работы:
                    1 - Студенты
                    2 - Автобусы
                    3 - Пользователи
                    0 - выход""");
            System.out.print("Ваш выбор: ");

            switch (SCANNER.nextLine().trim()) {
                case "1" -> runStudentMenu();
                case "2" -> runBusMenu();
                case "3" -> runUserMenu();
                case "0" -> {
                    System.out.println("Работа завершена.");
                    return;
                }
                default -> System.out.println("Нет такой команды, попробуйте снова.");
            }
        }
    }

    // ---------- Общий цикл меню для любого класса ----------

    private static <T, V> void runEntityMenu(
            DataFiller<T> randomFiller,
            DataFiller<T> manualFiller,
            DataFiller<T> fileFiller,
            List<NamedComparator<T>> comparators,
            OddEvenComparator<T> oddEvenOrdering,
            String countPrompt,
            Function<T, V> getField,
            Function<String, V> valueParser) {

        CustomArrayList<T> items = new CustomArrayList<>();
        Sorter<T> sorter = new Sorter<>();
        ModelFileWriter<T> writer = new ModelFileWriter<>(Path.of("output.txt"));
        ParallelCounter<T> counter = new ParallelCounter<>();

        while (true) {
            printItems(items, 10); // выводим рабочий массив перед меню, максимум 10 элементов
            System.out.println("""
                    1 - заполнить массив
                    2 - отсортировать
                    3 - сортировка чёт/нечёт (доп-1)
                    4 - записать результат в файл (доп-2)
                    5 - подсчитать вхождения элемента (доп-4)
                    0 - выход в выбор класса""");
            System.out.print("Ваш выбор: ");
            switch (SCANNER.nextLine().trim()) {
                case "1" -> items = fillFromMenu(randomFiller, manualFiller, fileFiller);
                case "2" -> {
                    sorter.setStrategy(chooseStrategy());
                    sorter.sort(items, chooseComparator(comparators));
                    items.forEach(System.out::println);
                }
                case "3" -> {
                    if (oddEvenOrdering == null) {
                        System.out.println("Сортировка чёт/нечёт для этого типа не поддерживается.");
                    } else {
                        System.out.println("Выберите алгоритм для сортировки чёт/нечёт:");
                        sorter.setStrategy(chooseStrategy());
                        OddEvenSorterHelper.sort(items, oddEvenOrdering, sorter::sort);
                        items.forEach(System.out::println);
                    }
                }
                case "4" -> writer.append(items);
                case "5" -> {
                    System.out.print(countPrompt);
                    try {
                        String rawInput = SCANNER.nextLine().trim();
                        V value = valueParser.apply(rawInput);
                        long count = counter.countByField(items, getField, value);

                        if (count == 0) {
                            System.out.println("Значение " + value + " не найдено (проверьте корректность ввода)");
                        } else {
                            System.out.println("Найдено вхождений: " + count);
                        }
                    } catch (ValidationException | IllegalStateException e) {
                        System.out.println("Ошибка: " + e.getMessage());
                    }
                }
                case "0" -> {
                    return;
                }
                default -> System.out.println("Нет такой команды, попробуйте снова.");
            }
        }
    }

    private static void runStudentMenu() {
        runEntityMenu(
                new RandomFiller<>(RandomFiller::randomStudent),
                new ConsoleDataFiller<>(() -> ModelInput.readStudent(SCANNER)),
                new FileFiller<>(Path.of("students.txt"), ModelParser::parseStudent),
                StudentComparators.all(),
                new OddEvenOrdering<>(Student::getGroupNumber, new StudentComparators.ByGroup()),
                "Введите номер группы для подсчёта кол-ва студентов: ",
                Student::getGroupNumber,
                value -> DataValidator.parsePositiveInt(value, "Номер группы")
        );
    }

    private static void runBusMenu() {
        runEntityMenu(
                new RandomFiller<>(RandomFiller::randomBus),
                new ConsoleDataFiller<>(() -> ModelInput.readBus(SCANNER)),
                new FileFiller<>(Path.of("buses.txt"), ModelParser::parseBus),
                BusComparators.all(),
                new OddEvenOrdering<>(b -> (long) b.getMileage(), new BusComparators.ByMileage()),
                "Введите модель автобуса для подсчёта кол-ва: ",
                Bus::getModel,
                DataValidator::validateBusModel
        );
    }

    private static void runUserMenu() {
        runEntityMenu(
                new RandomFiller<>(RandomFiller::randomUser),
                new ConsoleDataFiller<>(() -> ModelInput.readUser(SCANNER)),
                new FileFiller<>(Path.of("users.txt"), ModelParser::parseUser),
                UserComparators.all(),
                null,
                "Введите почту для подсчёта кол-ва пользователей: ",
                User::getEmail,
                DataValidator::validateEmail
        );
    }

    private static <T> CustomArrayList<T> fillFromMenu(DataFiller<T> randomFiller,
                                                       DataFiller<T> manualFiller,
                                                       DataFiller<T> fileFiller) {
        try {
            System.out.print("Длина массива: ");
            int size = DataValidator.validatePositiveInt(SCANNER.nextLine(), "Длина массива");
            System.out.println("1 - случайно, 2 - вручную, 3 - из файла");
            DataFiller<T> filler = switch (SCANNER.nextLine().trim()) {
                case "1" -> randomFiller;
                case "2" -> manualFiller;
                default -> fileFiller;
            };
            
            List<T> rawList = filler.fill(size);
            CustomArrayList<T> customList = new CustomArrayList<>();
            if (rawList != null) {
                for (T item : rawList) {
                    customList.add(item);
                }
            }
            return customList;
        } catch (ValidationException e) {
            System.out.println("Ошибка: " + e.getMessage());
            return new CustomArrayList<>();
        }
    }

    private static <T> void printItems(CustomArrayList<T> items, int maxSize) {
        if (items.isEmpty()) {
            System.out.println("\n  [Массив пуст — заполните его через пункт 1]");
        } else {
            System.out.println("\n  --- Текущий массив (" + items.size() + " эл.): ---");
            int shown = Math.min(items.size(), maxSize);
            for (int i = 0; i < shown; i++) {
                System.out.println("  " + (i + 1) + ". " + items.get(i));
            }
            if (items.size() > maxSize) {
                System.out.println("  ... и ещё " + (items.size() - maxSize) + " эл. (показаны первые " + maxSize + ")");
            }
        }
        System.out.println();
    }

    private static <T> SortStrategy<T> chooseStrategy() {
        System.out.println("1 - пузырьковая, 2 - вставками, 3 - слиянием");
        return switch (SCANNER.nextLine().trim()) {
            case "1" -> new BubbleSortStrategy<>();
            case "2" -> new InsertionSortStrategy<>();
            default -> new MergeSortStrategy<>();
        };
    }

    private static <T> Comparator<T> chooseComparator(List<NamedComparator<T>> options) {
        for (int i = 0; i < options.size(); i++) {
            System.out.println((i + 1) + " - " + options.get(i).name());
        }
        System.out.print("Поле: ");
        int index;
        try {
            index = Integer.parseInt(SCANNER.nextLine().trim()) - 1;
        } catch (NumberFormatException e) {
            index = options.size() - 1;
        }
        if (index < 0 || index >= options.size()) {
            index = options.size() - 1;
        }
        return options.get(index).comparator();
    }

}
