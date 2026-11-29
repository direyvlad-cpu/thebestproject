package Project.main.comparator;

import Project.main.CustomArrayList;
import Project.main.model.Student;

import java.util.Comparator;

public final class StudentComparators {

    StudentComparators() {}

    public static class ByGroup implements Comparator<Student> {
        @Override
        public int compare(Student s1, Student s2) {
            return Integer.compare(s1.getGroupNumber(), s2.getGroupNumber());
        }
    }

    public static class ByAverageGrade implements Comparator<Student> {
        @Override
        public int compare(Student s1, Student s2) {
            return Double.compare(s1.getAverageGrade(), s2.getAverageGrade());
        }
    }

    public static class ByRecordBook implements Comparator<Student> {
        @Override
        public int compare(Student s1, Student s2) {
            return Long.compare(s1.getGradeBookNumber(), s2.getGradeBookNumber());
        }
    }

    public static class ByAllFields implements Comparator<Student> {
        @Override
        public int compare(Student s1, Student s2) {
            return s1.compareTo(s2);
        }
    }

    public static CustomArrayList<NamedComparator<Student>> all() {
        return CustomArrayList.of(
                new NamedComparator<>("группа", new ByGroup()),
                new NamedComparator<>("средний балл", new ByAverageGrade()),
                new NamedComparator<>("зачётка", new ByRecordBook()),
                new NamedComparator<>("по всем полям", new ByAllFields())
        );
    }
}

