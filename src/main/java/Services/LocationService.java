package Services;

/** Approximate straight-line distance between two map locations, in kilometres. */
public final class LocationService {
    private LocationService() { }
    public static double distanceKm(double lat1, double lon1, double lat2, double lon2) {
        if (!valid(lat1, lon1) || !valid(lat2, lon2))
            throw new IllegalArgumentException("Please choose valid map locations.");
        double a = Math.pow(Math.sin(Math.toRadians(lat2 - lat1) / 2), 2)
                + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2))
                * Math.pow(Math.sin(Math.toRadians(lon2 - lon1) / 2), 2);
        return 6371.0 * 2 * Math.atan2(Math.sqrt(a), Math.sqrt(Math.max(0, 1 - a)));
    }
    public static boolean valid(double lat, double lon) {
        return Double.isFinite(lat) && Double.isFinite(lon) && Math.abs(lat) <= 90 && Math.abs(lon) <= 180
                && !(lat == 0 && lon == 0);
    }
    public static double fee(double km) {
        if (!Double.isFinite(km) || km < 0) throw new IllegalArgumentException("Invalid delivery distance");
        return Math.round((2.0 + 0.5 * km) * 100.0) / 100.0;
    }
}
