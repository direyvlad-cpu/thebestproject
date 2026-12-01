package sorting;

import model.Student;
import model.Bus;
import model.User;

import java.util.Comparator;
import java.util.function.ToLongFunction;

public record OddEvenOrdering<T>(ToLongFunction<T> fieldExtractor,
                                 Comparator<T> baseComparator) implements OddEvenComparator<T> {


    @Override
    public int compare(T o1, T o2) {
        return baseComparator.compare(o1, o2);
    }


    public static OddEvenComparator<Student> byGroupNumber() {
        return new OddEvenOrdering<>(
                student -> (long) student.getGroupNumber(),
                Comparator.comparingInt(Student::getGroupNumber)
        );
    }

    public static OddEvenComparator<Student> byAverageGrade() {
        return new OddEvenOrdering<>(
                student -> (long) student.getAverageGrade(),
                Comparator.comparingDouble(Student::getAverageGrade)
        );
    }

    public static OddEvenComparator<Bus> byMileage() {
        return new OddEvenOrdering<>(
                bus -> (long) bus.getMileage(),
                Comparator.comparingDouble(Bus::getMileage)
        );
    }

    public static OddEvenComparator<User> byNameLength() {
        return new OddEvenOrdering<>(
                user -> (long) user.getName().length(),
                Comparator.comparingInt(user -> user.getName().length())
        );
    }
}