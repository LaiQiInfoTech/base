package cn.firco.base;

import org.junit.jupiter.api.Test;

import java.time.Duration;

import static org.junit.jupiter.api.Assertions.assertEquals;

class FormattingUtilitiesTest {
    @Test
    void choosesSchemesForLocalAndPublicAddresses() {
        assertEquals("https://", HttpStringUtil.getUrlScheme("unresolvable.invalid"));
        assertEquals("http://", HttpStringUtil.getUrlScheme("localhost"));
        assertEquals("http://", HttpStringUtil.getUrlScheme("127.0.0.1:8080"));
        assertEquals("http://", HttpStringUtil.getUrlScheme("[::1]"));
        assertEquals("https://", HttpStringUtil.getUrlScheme("[2001:db8::1]"));
        assertEquals("https://", HttpStringUtil.getUrlScheme("https://example.com"));
    }

    @Test
    void formatsDurationUsingTheExistingUnits() {
        assertEquals("0分钟", DatetimeFormatUtil.formatDurationShort(null));
        assertEquals("0分钟", DatetimeFormatUtil.formatDurationShort(Duration.ofSeconds(-1)));
        assertEquals("少于1分钟", DatetimeFormatUtil.formatDurationShort(Duration.ofSeconds(1)));
        assertEquals("2小时5分钟", DatetimeFormatUtil.formatDurationShort(Duration.ofMinutes(125)));
        assertEquals("1天2小时", DatetimeFormatUtil.formatDurationShort(Duration.ofMinutes(1565)));
    }

    @Test
    void hashesUtf8ToLowercaseHex() {
        assertEquals("ba7816bf8f01cfea414140de5dae2223b00361a396177a9cb410ff61f20015ad", HashUtil.sha256("abc"));
    }
}
