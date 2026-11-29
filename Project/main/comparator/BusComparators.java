package Project.main.comparator;

import Project.main.CustomArrayList;
import Project.main.model.Bus;

import java.util.Comparator;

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

    public static CustomArrayList<NamedComparator<Bus>> all() {
        return CustomArrayList.of(
                new NamedComparator<>("номер", new ByNumber()),
                new NamedComparator<>("модель", new ByModel()),
                new NamedComparator<>("пробег", new ByMileage()),
                new NamedComparator<>("по всем полям", new ByAllFields())
        );
    }


}
