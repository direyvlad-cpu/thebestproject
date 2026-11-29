package Project.main.comparator;

import Project.main.CustomArrayList;
import Project.main.model.User;

import java.util.Comparator;

public final class UserComparators {

    UserComparators() {}

    public static class ByName implements Comparator<User> {
        @Override
        public int compare(User u1, User u2) {
            return u1.getName().compareToIgnoreCase(u2.getName());
        }
    }

    public static class ByPassword implements Comparator<User> {
        @Override
        public int compare(User u1, User u2) {
            return u1.getPassword().compareTo(u2.getPassword());
        }
    }

    public static class ByEmail implements Comparator<User> {
        @Override
        public int compare(User u1, User u2) {
            return u1.getEmail().compareToIgnoreCase(u2.getEmail());
        }
    }

    public static class ByAllFields implements Comparator<User> {
        @Override
        public int compare(User u1, User u2) {
            return u1.compareTo(u2);
        }
    }

    public static CustomArrayList<NamedComparator<User>> all() {
        return CustomArrayList.of(
                new NamedComparator<>("имя", new UserComparators.ByName()),
                new NamedComparator<>("почта", new UserComparators.ByEmail()),
                new NamedComparator<>("пароль", new UserComparators.ByPassword()),
                new NamedComparator<>("все поля", new UserComparators.ByAllFields())
        );
    }
}

