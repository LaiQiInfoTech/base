package cn.firco.base;

import java.util.UUID;
import java.util.random.RandomGenerator;

public final class RandomUtil {
    private RandomUtil() {
    }

    public static String randomUuid() {
        return UUID.randomUUID().toString().replace("-", "");
    }

    public static String randomString(int length) {
        RandomGenerator random = RandomGenerator.getDefault();
        StringBuilder value = new StringBuilder(length);
        for (int index = 0; index < length; index++) {
            value.append((char) random.nextInt('a', 'z' + 1));
        }
        return value.toString();
    }
}
