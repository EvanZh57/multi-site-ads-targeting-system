package com.ads.common;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/** 时间工具（用于展示型时间戳）。 */
public final class Time {

    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("MM-dd HH:mm:ss");

    private Time() {}

    public static String now() {
        return LocalDateTime.now().format(FMT);
    }
}
