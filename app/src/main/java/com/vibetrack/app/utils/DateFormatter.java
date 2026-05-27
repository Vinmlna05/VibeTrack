package com.vibetrack.app.utils;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
public class DateFormatter {
    private static final SimpleDateFormat DATE_FORMAT =
            new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
    public static String toDateString(Date date) {
        return DATE_FORMAT.format(date);
    }
    public static String toDateString(long timestamp) {
        return DATE_FORMAT.format(new Date(timestamp));
    }
    public static String toDateString() {
        return DATE_FORMAT.format(new Date());
    }
}
