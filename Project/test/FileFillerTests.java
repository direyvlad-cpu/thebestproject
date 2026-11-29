package Project.test;

import Project.main.CustomArrayList;
import Project.main.model.Bus;
import Project.main.model.User;
import Project.main.strategy.ModelParser;
import Project.main.strategy.FileFiller;
import Project.main.model.Student;
import Project.main.exeption.ValidationException;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

public class FileFillerTests {
    public static void main(String[] args) throws IOException {
        Path validFile = Files.createTempFile("students-valid-", ".txt");
        Path invalidFile = Files.createTempFile("students-invalid-", ".txt");
        Path shortFile = Files.createTempFile("students-short-", ".txt");

        Path validBusFile = Files.createTempFile("buses-valid-", ".txt");
        Path invalidBusFile = Files.createTempFile("buses-invalid-", ".txt");

        Path validUserFile = Files.createTempFile("users-valid-", ".txt");
        Path invalidUserFile = Files.createTempFile("users-invalid-", ".txt");

        try {
            Files.writeString(validFile,
                    "# тестовый файл\n\n101;4.5;123456\n102;3.8;123457\n",
                    StandardCharsets.UTF_8);
            Files.writeString(invalidFile,
                    "101;4.5;123456\nневерно;5.5;0\n",
                    StandardCharsets.UTF_8);
            Files.writeString(shortFile, "101;4.5;123456\n", StandardCharsets.UTF_8);

            Files.writeString(validBusFile,
                    "# тестовый файл автобусов\n\nА123ВС;ЛиАЗ 5292;12.5\nВ456СЕ;ПАЗ 3205;0\n",
                    StandardCharsets.UTF_8);
            Files.writeString(invalidBusFile,
                    "А123ВС;ЛиАЗ 5292;12.5\n???;ПАЗ 3205;5\n",
                    StandardCharsets.UTF_8);

            Files.writeString(validUserFile,
                    "# тестовый файл пользователей\n\n"
                            + "Иван Петров;secret123;Ivan@example.com\n"
                            + "Мария Сидорова;password1;Maria@Example.com\n",
                    StandardCharsets.UTF_8);
            Files.writeString(invalidUserFile,
                    "Иван Петров;secret123;Ivan@example.com\n"
                            + "Мария;123;maria@example.com\n",
                    StandardCharsets.UTF_8);

            TestSupport.test("Чтение нужного числа записей из файла", () -> {
                CustomArrayList<Student> students = new FileFiller<>(validFile, ModelParser::parseStudent).fill(2);
                TestSupport.assertEquals(2, students.size(), "Количество студентов");
                TestSupport.assertEquals(102, students.get(1).getGroupNumber(), "Данные второй записи");
            });

            TestSupport.test("Повреждённая строка файла вызывает понятную ошибку", () -> {
                try {
                    new FileFiller<>(invalidFile, ModelParser::parseStudent).fill(2);
                    throw new AssertionError("Ожидалась ошибка разбора файла");
                } catch (ValidationException e) {
                    TestSupport.assertTrue(e.getMessage().contains("строка 2"), "В сообщении должен быть номер строки");
                }
            });

            TestSupport.test("Недостаточное число записей отклоняется", () ->
                    TestSupport.assertThrows(ValidationException.class,
                            () -> new FileFiller<>(shortFile, ModelParser::parseStudent).fill(2),
                            "Не хватает записей"));

            TestSupport.test("Отсутствующий файл отклоняется", () ->
                    TestSupport.assertThrows(ValidationException.class,
                            () -> new FileFiller<>(validFile.resolveSibling("not-existing-file.txt"),
                                    ModelParser::parseStudent).fill(1),
                            "Файл не найден"));

            TestSupport.test("Формат с лишним полем отклоняется", () ->
                    TestSupport.assertThrows(ValidationException.class,
                            () -> ModelParser.parseStudent("101;4.5;123456;лишнее"),
                            "Лишнее поле"));

            TestSupport.test("Чтение нужного числа автобусов из файла", () -> {
                CustomArrayList<Bus> buses = new FileFiller<>(validBusFile, ModelParser::parseBus).fill(2);

                TestSupport.assertEquals(2, buses.size(), "Количество автобусов");
                TestSupport.assertEquals("В456СЕ", buses.get(1).getNumber(), "Номер второго автобуса");
                TestSupport.assertEquals("ПАЗ 3205", buses.get(1).getModel(), "Модель второго автобуса");
                TestSupport.assertDoubleEquals(0.0, buses.get(1).getMileage(), 0.000001, "Пробег второго автобуса");
            });

            TestSupport.test("Повреждённая строка файла автобусов вызывает понятную ошибку", () -> {
                try {
                    new FileFiller<>(invalidBusFile, ModelParser::parseBus).fill(2);
                    throw new AssertionError("Ожидалась ошибка разбора файла автобусов");
                } catch (ValidationException e) {
                    TestSupport.assertTrue(e.getMessage().contains("строка 2"),
                            "В сообщении должен быть номер строки для автобуса");
                }
            });

            TestSupport.test("Чтение нужного числа пользователей из файла", () -> {
                CustomArrayList<User> users = new FileFiller<>(validUserFile, ModelParser::parseUser).fill(2);

                TestSupport.assertEquals(2, users.size(), "Количество пользователей");
                TestSupport.assertEquals("Мария Сидорова", users.get(1).getName(), "Имя второго пользователя");
                TestSupport.assertEquals("maria@example.com", users.get(1).getEmail(),
                        "Email второго пользователя нормализован");
                TestSupport.assertTrue(users.get(1).checkPassword("password1"),
                        "Пароль второго пользователя");
            });

            TestSupport.test("Повреждённая строка файла пользователей вызывает понятную ошибку", () -> {
                try {
                    new FileFiller<>(invalidUserFile, ModelParser::parseUser).fill(2);
                    throw new AssertionError("Ожидалась ошибка разбора файла пользователей");
                } catch (ValidationException e) {
                    TestSupport.assertTrue(e.getMessage().contains("строка 2"),
                            "В сообщении должен быть номер строки для пользователя");
                }
            });

            TestSupport.printSummary();
        } finally {
            Files.deleteIfExists(validFile);
            Files.deleteIfExists(invalidFile);
            Files.deleteIfExists(shortFile);

            Files.deleteIfExists(validBusFile);
            Files.deleteIfExists(invalidBusFile);

            Files.deleteIfExists(validUserFile);
            Files.deleteIfExists(invalidUserFile);
        }
    }
}
