package Project.main.comparator;

import Project.main.model.Bus;
import Project.main.model.Student;
import Project.main.model.User;

import java.util.Comparator;
import java.util.List;

public final class BusComparators {

    BusComparators() {}

    public static class ByNumber implements Comparator<Bus> {
        @Override
        public int compare(Bus b1, Bus b2) {
            return b1.getNumber().compareToIgnoreCase(b2.getNumber());
        }
    }

    public static class ByModel implements Comparator<Bus> {
        @Override
        public int compare(Bus b1, Bus b2) {
            return b1.getModel().compareToIgnoreCase(b2.getModel());
        }
    }

    public static class ByMileage implements Comparator<Bus> {
        @Override
        public int compare(Bus b1, Bus b2) {
            return Double.compare(b1.getMileage(), b2.getMileage());
        }
    }

    public static class ByAllFields implements Comparator<Bus> {
        @Override
        public int compare(Bus u1, Bus u2) {
            return u1.compareTo(u2);
        }
    }

    public static List<NamedComparator<Bus>> all() {
        return List.of(
                new NamedComparator<>("номер", new BusComparators.ByNumber()),
                new NamedComparator<>("модель", new BusComparators.ByModel()),
                new NamedComparator<>("пробег", new BusComparators.ByMileage()),
                new NamedComparator<>("по всем полям", new BusComparators.ByAllFields())
        );
    }


}
