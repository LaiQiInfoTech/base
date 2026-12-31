package cn.firco.base;

import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.ObjectStreamClass;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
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
    void preservesJavaSerializationWithoutExposingCause() throws Exception {
        IllegalStateException cause = new IllegalStateException("private");
        Result<String> original = Result.failWithCause("DENIED", "操作失败", "partial", cause);
        assertEquals(646322053702707782L, ObjectStreamClass.lookup(Result.class).getSerialVersionUID());
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        try (ObjectOutputStream output = new ObjectOutputStream(bytes)) {
            output.writeObject(original);
        }
        try (ObjectInputStream input = new ObjectInputStream(new ByteArrayInputStream(bytes.toByteArray()))) {
            Result<?> restored = (Result<?>) input.readObject();
            assertEquals(original, restored);
            assertEquals(original.hashCode(), restored.hashCode());
            assertNull(restored.getCause());
        }
    }
}
