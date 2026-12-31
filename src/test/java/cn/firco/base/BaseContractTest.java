package cn.firco.base;

import org.junit.jupiter.api.Test;

import java.lang.reflect.Modifier;
import java.time.Instant;
import java.time.ZoneId;
import java.util.function.Supplier;

import static org.junit.jupiter.api.Assertions.*;

class BaseContractTest {
    @Test
    void entityValidationBelongsToTheImplementation() throws NoSuchMethodException {
        assertTrue(BaseEntity.class.isInterface());
        assertTrue(Modifier.isAbstract(BaseEntity.class.getMethod("check").getModifiers()));
        assertEquals(Status.class, BaseEntity.class.getMethod("getStatus").getReturnType());
        assertTrue(Status.NORMAL.isNormal());
        assertTrue(Status.DELETED.isDeleted());
    }

    @Test
    void createsCompactUuidsAndLowercaseSuffixes() {
        String first = RandomUtil.randomUuid();
        assertTrue(first.matches("[0-9a-f]{32}"));
        assertNotEquals(first, RandomUtil.randomUuid());
        assertTrue(RandomUtil.randomString(8).matches("[a-z]{8}"));
    }

    @Test
    void formatsAnInstantInTheConfiguredZone() {
        Supplier<ZoneId> zone = () -> ZoneId.of("Asia/Shanghai");
        DisplayTimeFormatter.bind(zone);
        try {
            assertEquals("2026-01-01 08:00:00", DisplayTimeFormatter.formatDateTimeSeconds(Instant.parse("2026-01-01T00:00:00Z")));
        } finally {
            DisplayTimeFormatter.unbind(zone);
        }
        assertEquals(ZoneId.systemDefault(), DisplayTimeFormatter.zoneId());
    }
}
