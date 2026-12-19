package utils;

import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

public class DateFormater {

    public static String fromMillis(String millis){

        DateTimeFormatter formatter = DateTimeFormatter
                .ofPattern("dd MMM yyyy, HH:mm:ss", Locale.ENGLISH)
                .withZone(ZoneId.systemDefault());

        return formatter.format(Instant.ofEpochMilli(Long.parseLong(millis)));

    }

}
