package electricity.billing.system.util;

import java.awt.Choice;
import java.util.List;

public final class Months {

    public static final List<String> ALL = List.of(
            "January", "February", "March", "April", "May", "June",
            "July", "August", "September", "October", "November", "December");

    private Months() {}

    public static void fill(Choice choice) {
        for (String month : ALL) {
            choice.add(month);
        }
    }

    public static boolean isValid(String month) {
        return month != null && ALL.contains(month.trim());
    }
}