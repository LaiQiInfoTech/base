package cn.firco.base;

import java.time.Duration;

public final class DatetimeFormatUtil {
    private DatetimeFormatUtil() {
    }

    public static String formatDurationShort(Duration d) {
        if (d == null || d.isNegative() || d.isZero()) {
            return "0分钟";
        }
        long totalMinutes = d.toMinutes();
        long days = totalMinutes / (60 * 24);
        long hours = (totalMinutes % (60 * 24)) / 60;
        long minutes = totalMinutes % 60;

        StringBuilder sb = new StringBuilder();
        if (days > 0) {
            sb.append(days).append("天");
        }
        if (hours > 0) {
            sb.append(hours).append("小时");
        }
        if (minutes > 0 && days == 0) {
            sb.append(minutes).append("分钟");
        }
        if (sb.length() == 0) {
            sb.append("少于1分钟");
        }
        return sb.toString();
    }
}
