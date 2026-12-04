package model;

public final class Shipping {
    public static final double INSIDE_SYLHET_FEE = 70.0;
    public static final double OUTSIDE_SYLHET_FEE = 150.0;
    public static final String INSIDE_SYLHET_DAYS = "1-2 days";
    public static final String OUTSIDE_SYLHET_DAYS = "3-7 days";

    private Shipping() {
    }

    public static boolean isInsideSylhet(String address) {
        if (address == null) return false;
        String a = address.toLowerCase();
        return a.contains("sylhet") || a.contains("SYLHET");
    }

    public static double feeFor(String address) {
        return isInsideSylhet(address) ? INSIDE_SYLHET_FEE : OUTSIDE_SYLHET_FEE;
    }

    public static String zoneFor(String address) {
        return isInsideSylhet(address) ? "Inside Sylhet" : "Outside Sylhet";
    }
}
