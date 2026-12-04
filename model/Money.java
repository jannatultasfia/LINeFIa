package model;

import java.math.BigDecimal;
import java.math.RoundingMode;

public final class Money {
    public static final String CURRENCY = "BDT";

    private Money() {
    }

    public static String format(double amount) {
        BigDecimal value = BigDecimal.valueOf(amount).setScale(2, RoundingMode.HALF_UP);
        boolean negative = value.signum() < 0;
        String plain = value.abs().toPlainString();
        int dot = plain.indexOf('.');
        String whole = plain.substring(0, dot);
        String fraction = plain.substring(dot);
        return (negative ? "-" : "") + CURRENCY + " " + group(whole) + fraction;
    }

    private static String group(String digits) {
        if (digits.length() <= 3) {
            return digits;
        }
        String lastThree = digits.substring(digits.length() - 3);
        String rest = digits.substring(0, digits.length() - 3);
        StringBuilder sb = new StringBuilder();
        int first = rest.length() % 2;
        if (first == 1) {
            sb.append(rest.charAt(0));
        }
        for (int i = first; i < rest.length(); i += 2) {
            if (sb.length() > 0) {
                sb.append(',');
            }
            sb.append(rest, i, i + 2);
        }
        return sb + "," + lastThree;
    }
}
