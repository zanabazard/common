package nm.common.utils;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public class Lists {
    @SuppressWarnings("unchecked")
    public static final <T> List<T> unmodifiableList(T... args) {
        return Collections.unmodifiableList(Arrays.asList(args));
    }

    public static boolean isNullOrEmpty(List<?> list) {
        return list == null || list.isEmpty();
    }
}
