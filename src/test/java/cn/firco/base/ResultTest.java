package cn.firco.base;

import org.junit.jupiter.api.Test;
import tools.jackson.databind.json.JsonMapper;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ResultTest {
    @Test
    void preservesOriginalWhenAppendingMessages() {
        IllegalStateException cause = new IllegalStateException();
        Result<String> original = Result.failWithCause("DENIED", "操作失败", "partial", cause);
        Result<String> appended = original.appendMessage("详情");

        assertEquals("操作失败", original.getMessage());
        assertEquals("操作失败\n详情", appended.getMessage());
        assertEquals("DENIED", appended.getCode());
        assertEquals("partial", appended.getData());
        assertSame(cause, appended.getCause());
        assertTrue(appended.isFailed());
    }

    @Test
    void preservesFailureWhenMappingPartialData() {
        Result<String> failure = Result.fail("DENIED", "操作失败", "partial");
        Result<Integer> mapped = failure.map(String::length);

        assertEquals(7, mapped.getData());
        assertTrue(mapped.isFailed());
        assertTrue(Result.fail((Result<?>) null).isFailed());
    }

    @Test
    void roundTripsUclientJsonWithoutExposingCause() {
        JsonMapper mapper = JsonMapper.shared();
        Result<String> original = Result.failWithCause("DENIED", "操作失败", "partial", new IllegalStateException());
        String encoded = mapper.writeValueAsString(original);

        assertEquals("操作失败", mapper.readTree(encoded).get("message").asString());
        assertTrue(mapper.readTree(encoded).get("isFailed").asBoolean());
        assertFalse(mapper.readTree(encoded).has("cause"));
        assertEquals(original, mapper.readValue(encoded, Result.class));
    }
}
