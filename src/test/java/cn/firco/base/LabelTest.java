package cn.firco.base;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class LabelTest {
    @Label("标题")
    private String title;

    @Test
    void exposesFieldNameAtRuntime() throws NoSuchFieldException {
        assertEquals("标题", LabelTest.class.getDeclaredField("title").getAnnotation(Label.class).value());
    }
}
