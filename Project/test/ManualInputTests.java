package Project.test;

import Project.main.model.Bus;
import Project.main.model.User;
import Project.main.strategy.ModelInput;
import Project.main.model.Student;
import Project.main.exeption.ValidationException;

import java.util.Scanner;

public class ManualInputTests {
    public static void main(String[] args) {
        TestSupport.test("Ручной ввод повторяется после некорректных значений", () -> {
            // Сначала неверная группа, затем верная; затем оценка выше допустимой и верная.
            Scanner scanner = new Scanner("abc\n101\n5.5\n4.25\n123456\n");
            Student student = ModelInput.readStudent(scanner);
            TestSupport.assertEquals(101, student.getGroupNumber(), "Группа после повторного ввода");
            TestSupport.assertDoubleEquals(4.25, student.getAverageGrade(), 0.000001, "Оценка после повторного ввода");
            TestSupport.assertEquals(123456L, student.getGradeBookNumber(), "Зачётка");
        });
        TestSupport.test("Завершение ввода до заполнения полей обрабатывается", () -> {
            Scanner scanner = new Scanner("101\n");
            TestSupport.assertThrows(ValidationException.class,
                    () -> ModelInput.readStudent(scanner), "Недостаточно введённых данных");
        });

        TestSupport.test("Ручной ввод автобуса повторяется после некорректных значений", () -> {
            // Неверный номер, верный номер; пустая модель, верная модель;
            // отрицательный пробег, верный пробег.
            Scanner scanner = new Scanner("???\nА123ВС\n\nЛиАЗ 5292\n-5\n12.5\n");
            Bus bus = ModelInput.readBus(scanner);

            TestSupport.assertEquals("А123ВС", bus.getNumber(), "Номер автобуса после повторного ввода");
            TestSupport.assertEquals("ЛиАЗ 5292", bus.getModel(), "Модель автобуса после повторного ввода");
            TestSupport.assertDoubleEquals(12.5, bus.getMileage(), 0.000001, "Пробег после повторного ввода");
        });

        TestSupport.test("Завершение ввода автобуса до заполнения полей обрабатывается", () -> {
            Scanner scanner = new Scanner("А123ВС\n");
            TestSupport.assertThrows(ValidationException.class,
                    () -> ModelInput.readBus(scanner), "Недостаточно введённых данных для автобуса");
        });

        TestSupport.test("Ручной ввод пользователя повторяется после некорректных значений", () -> {
            // Пустое имя, верное имя; короткий пароль, верный пароль;
            // некорректный email, корректный email.
            Scanner scanner = new Scanner("   \nИван Петров\n123\nsecret123\nivan@invalid\nIvan@example.com\n");
            User user = ModelInput.readUser(scanner);

            TestSupport.assertEquals("Иван Петров", user.getName(), "Имя после повторного ввода");
            TestSupport.assertTrue(user.checkPassword("secret123"), "Пароль после повторного ввода");
            TestSupport.assertEquals("ivan@example.com", user.getEmail(), "Email после повторного ввода");
        });

        TestSupport.test("Завершение ввода пользователя до заполнения полей обрабатывается", () -> {
            Scanner scanner = new Scanner("Иван Петров\n");
            TestSupport.assertThrows(ValidationException.class,
                    () -> ModelInput.readUser(scanner), "Недостаточно введённых данных для пользователя");
        });

        TestSupport.printSummary();
    }
}
