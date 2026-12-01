import java.nio.file.Path;
import java.util.Comparator;
import java.util.Optional;
import java.util.Scanner;
import java.util.function.Function;

import collection.CustomArrayList;
import comparator.BusComparators;
import comparator.NamedComparator;
import comparator.StudentComparators;
import comparator.UserComparators;
import counter.ParallelCounter;
import exeption.ValidationException;
import model.Bus;
import model.Student;
import model.User;
import sorting.MergeSortStrategy;
import sorting.OddEvenComparator;
import sorting.OddEvenOrdering;
import sorting.OddEvenSorterHelper;
import sorting.Sorter;
import strategy.ConsoleDataFiller;
import strategy.DataFiller;
import strategy.FileFiller;
import strategy.ModelFileWriter;
import strategy.ModelInput;
import strategy.ModelParser;
import strategy.RandomFiller;
import validation.DataValidator;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;

/**
 * Главный класс приложения управления сущностями (Студенты, Автобусы, Пользователи).
 * Обеспечивает циклическое меню, выбор стратегий заполнения и выполнение кастомных сортировок.
 */
public class Main {
    
    private static final Scanner SCANNER = new Scanner(System.in);
    private static final int PREVIEW_LIMIT = 10;


    public static void main(String[] args) {
        System.setOut(new PrintStream(System.out, true, StandardCharsets.UTF_8));
        Scanner scanner = new Scanner(System.in, StandardCharsets.UTF_8);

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
            CustomArrayList<NamedComparator<T>> comparators,
            OddEvenComparator<T> oddEvenOrdering,
            Path outputPath,
            String countPrompt,
            Function<T, V> getField,
            Function<String, V> valueParser) {

        CustomArrayList<T> items = new CustomArrayList<>();
        Sorter<T> sorter = new Sorter<>();
        sorter.setStrategy(new MergeSortStrategy<>());
        ModelFileWriter<T> writer = new ModelFileWriter<>(Path.of("output.txt"));
        ParallelCounter<T> counter = new ParallelCounter<>();

        while (true) {
            printItems(items, PREVIEW_LIMIT); // выводим рабочий массив перед меню, максимум 10 элементов
            System.out.println("""
                    1 - заполнить массив
                    2 - отсортировать
                    3 - сортировка чёт/нечёт (доп-1)
                    4 - записать результат в файл (доп-2)
                    5 - подсчитать вхождения элемента (доп-4)
                    0 - выход в выбор класса""");
            System.out.print("Ваш выбор: ");

            String command = SCANNER.nextLine().trim();
            try {
                switch (command) {
                    case "1" -> {
                        Optional<CustomArrayList<T>> filled =
                                fillFromMenu(randomFiller, manualFiller, fileFiller);
                        if (filled.isPresent()) {
                            items = filled.get();
                        }
                    }
                    case "2" -> {
                        sorter.sort(items, chooseComparator(comparators));
                        printSorted(items);
                    }
                    case "3" -> {
                        if (oddEvenOrdering == null) {
                            System.out.println("Сортировка чёт/нечёт для этого типа не поддерживается.");
                        } else {
                            OddEvenSorterHelper.sort(items, oddEvenOrdering, (l, c) -> sorter.sort(l, c));
                            printSorted(items);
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
            } catch (ValidationException | IllegalStateException e) {
                System.out.println("Ошибка: " + e.getMessage());
            } catch (RuntimeException e) {
                System.out.println("Непредвиденная ошибка: " + e.getMessage());
            }

        }
    }

    private static void runStudentMenu() {
        runEntityMenu(
                new RandomFiller<>(RandomFiller::randomStudent),
                new ConsoleDataFiller<>(() -> ModelInput.readStudent(SCANNER)),
                new FileFiller<>(Path.of("students.txt"), ModelParser::parseStudent),
                StudentComparators.all(),
                OddEvenOrdering.byGroupNumber(),
                Path.of("students-output.txt"),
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
                OddEvenOrdering.byMileage(),
                Path.of("buses-output.txt"),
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
                OddEvenOrdering.byNameLength(),
                Path.of("users-output.txt"),
                "Введите почту для подсчёта кол-ва пользователей: ",
                User::getEmail,
                DataValidator::validateEmail
        );
    }

    private static <T> Optional<CustomArrayList<T>> fillFromMenu(DataFiller<T> randomFiller,
                                                       DataFiller<T> manualFiller,
                                                       DataFiller<T> fileFiller) {
        try {
            System.out.print("Длина массива: ");
            int size = DataValidator.validatePositiveInt(SCANNER.nextLine(), "Длина массива");
            System.out.println("1 - случайно, 2 - вручную, 3 - из файла");
            DataFiller<T> filler = switch (SCANNER.nextLine().trim()) {
                case "1" -> randomFiller;
                case "2" -> manualFiller;
                case "3" -> fileFiller;
                default -> null;
            };

            if (filler == null) {
                System.out.println("Неизвестная стратегия — заполнение отменено.");
                return Optional.empty();
            }

            return Optional.of(filler.fill(size));
        } catch (ValidationException e) {
            System.out.println("Ошибка: " + e.getMessage());
            return Optional.empty(); // Возвращаем пустой Optional при ошибке валидации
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

    private static <T> Comparator<T> chooseComparator(CustomArrayList<NamedComparator<T>> options) {
        for (int i = 0; i < options.size(); i++) {
            System.out.println((i + 1) + " - " + options.get(i).name());
        }
        while (true) {
            System.out.print("Поле: ");
            String raw = SCANNER.nextLine().trim();
            try {
                int index = Integer.parseInt(raw) - 1;
                if (index >= 0 && index < options.size()) {
                    return options.get(index).comparator();
                }
            } catch (NumberFormatException ignored) {
            }
            System.out.println("Некорректный выбор, попробуйте снова.");
        }
    }

    private static <T> void printSorted(CustomArrayList<T> items) {
        items.forEach(System.out::println);
    }
}