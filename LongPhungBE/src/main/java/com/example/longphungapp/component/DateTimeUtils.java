package com.example.longphungapp.component;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZoneOffset;

public final class DateTimeUtils {

    private static final ZoneOffset DB_OFFSET = ZoneOffset.UTC;
    private static final ZoneId VN_ZONE = ZoneId.of("Asia/Ho_Chi_Minh");

    private DateTimeUtils() {}

    public static LocalDateTime toVietnam(LocalDateTime utc) {
        if (utc == null) {
            return null;
        }

        return utc.atOffset(DB_OFFSET)
                .atZoneSameInstant(VN_ZONE)
                .toLocalDateTime();
    }
}

