package Project.main.strategy;

import Project.main.CustomArrayList;
import Project.main.model.Bus;
import Project.main.model.Student;
import Project.main.model.User;
import Project.main.validation.DataValidator;
import Project.main.validation.ValidationException;

import java.util.*;
import java.util.function.Supplier;
import java.util.stream.IntStream;

public class RandomFiller<T> implements DataFiller<T> {
    private final Supplier<T> generator;
    private static final Random RANDOM = new Random();

    public RandomFiller(Supplier<T> generator) {
        if (generator == null) {
            throw new ValidationException("Генератор объектов не должен быть null.");
        }
        this.generator = generator;
    }

    @Override
    public CustomArrayList<T> fill(int size) {
        DataValidator.validatePositiveInt(size, "Размер коллекции");
        return IntStream.range(0, size)
                .mapToObj(_ -> generator.get())
                .collect(CustomArrayList.toCustomList());
    }

    // ---------- Фабричные генераторы для каждой модели ----------

    public static Student randomStudent() {
        int groupNumber = RANDOM.nextInt(900) + 100;
        // Округляем средний балл до 2 знаков после запятой (от 2.00 до 5.00)
        double averageGrade = Math.round((2.0 + RANDOM.nextDouble() * 3.0) * 100.0) / 100.0;
        long gradeBookNumber = 100_000L + RANDOM.nextInt(900_000);

        return Student.builder()
                .groupNumber(groupNumber)
                .averageGrade(averageGrade)
                .gradeBookNumber(gradeBookNumber)
                .build();
    }

    public static Bus randomBus() {
        String[] models = {"Volvo", "Mercedes-Benz", "MAN", "Scania", "ЛиАЗ", "ПАЗ"};
        String number = String.valueOf(RANDOM.nextInt(900) + 100);
        String model = models[RANDOM.nextInt(models.length)] + "_" + (RANDOM.nextInt(10) + 1);
        double mileage = Math.round(RANDOM.nextDouble() * 500_000 * 10.0) / 10.0;

        return Bus.builder()
                .number(number)
                .model(model)
                .mileage(mileage)
                .build();
    }

    public static User randomUser() {
        String[] names = {"Alex", "Maria", "Dmitry", "Elena", "Ivan", "Olga", "Sergey", "Anna", "Vladimir"};
        String name = names[RANDOM.nextInt(names.length)] + RANDOM.nextInt(100);
        // Генерируем пароль длиной 8+ символов, чтобы соответствовать DataValidator.validatePassword
        String password = "Pass" + (1000 + RANDOM.nextInt(9000));
        String email = name.toLowerCase() + "@mail.ru";

        return User.builder()
                .name(name)
                .password(password)
                .email(email)
                .build();
    }
}
