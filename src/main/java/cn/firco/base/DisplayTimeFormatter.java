package cn.firco.base;

import java.time.Duration;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Supplier;

public final class DisplayTimeFormatter {
    private static final AtomicReference<Supplier<ZoneId>> ACTIVE = new AtomicReference<>();
    private static final DateTimeFormatter DATE_TIME = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
    private static final DateTimeFormatter DATE_TIME_SECONDS = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private DisplayTimeFormatter() {
    }

    public static void bind(Supplier<ZoneId> zone) {
        ACTIVE.set(zone);
    }

    public static void unbind(Supplier<ZoneId> zone) {
        ACTIVE.compareAndSet(zone, null);
    }

    public static ZoneId zoneId() {
        Supplier<ZoneId> zone = ACTIVE.get();
        if (zone == null) {
            return ZoneId.systemDefault();
        }
        return zone.get();
    }

    public static ZonedDateTime toDisplayTime(OffsetDateTime value) {
        return value.atZoneSameInstant(zoneId());
    }

    public static ZonedDateTime toDisplayTime(Instant value) {
        return value.atZone(zoneId());
    }

    public static String format(OffsetDateTime value, DateTimeFormatter formatter) {
        if (value == null) {
            return null;
        }
        return formatter.format(toDisplayTime(value));
    }

    public static String format(Instant value, DateTimeFormatter formatter) {
        if (value == null) {
            return null;
        }
        return formatter.format(toDisplayTime(value));
    }

    public static String formatDateTime(OffsetDateTime value) {
        return format(value, DATE_TIME);
    }

    public static String formatDateTimeSeconds(OffsetDateTime value) {
        return format(value, DATE_TIME_SECONDS);
    }

    public static String formatDateTimeSeconds(Instant value) {
        return format(value, DATE_TIME_SECONDS);
    }

    public static String formatRelativeDeadline(OffsetDateTime value, OffsetDateTime now) {
        Duration duration = Duration.between(now, value);
        if (duration.isZero()) {
            return "已到期";
        }
        Duration distance = duration.abs();
        String amount = "不到1分钟";
        if (distance.toDays() > 0) {
            amount = Math.ceilDiv(distance.toSeconds(), 86400) + "天";
        } else if (distance.toHours() > 0) {
            amount = Math.ceilDiv(distance.toSeconds(), 3600) + "小时";
        } else if (distance.toMinutes() > 0) {
            amount = Math.ceilDiv(distance.toSeconds(), 60) + "分钟";
        }
        if (duration.isNegative()) {
            return "已逾期" + amount;
        }
        return amount + "后";
    }
}
