package sorting;

<<<<<<< HEAD
import model.Student;
import model.Bus;
import model.User;
import java.util.Comparator;
import java.util.function.ToLongFunction;

public class OddEvenOrdering<T> implements OddEvenComparator<T> {

    private final ToLongFunction<T> fieldExtractor;
    private final Comparator<T> baseComparator;

    public OddEvenOrdering(ToLongFunction<T> fieldExtractor, Comparator<T> baseComparator) {
        this.fieldExtractor = fieldExtractor;
        this.baseComparator = baseComparator;
    }

    @Override
    public ToLongFunction<T> fieldExtractor() {
        return fieldExtractor;
    }

    @Override
    public Comparator<T> baseComparator() {
        return baseComparator;
    }
=======
import java.util.Comparator;
import java.util.function.ToLongFunction;

public record OddEvenOrdering<T>(ToLongFunction<T> fieldExtractor,
                                 Comparator<T> baseComparator) implements OddEvenComparator<T> {
>>>>>>> 0f1a5ad1252d6b4f19eaebf552c29a4aff6a6216

    @Override
    public int compare(T o1, T o2) {
        return baseComparator.compare(o1, o2);
    }
<<<<<<< HEAD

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
=======
>>>>>>> 0f1a5ad1252d6b4f19eaebf552c29a4aff6a6216
}