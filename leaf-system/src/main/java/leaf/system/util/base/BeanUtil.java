package leaf.system.util.base;

import org.springframework.beans.BeanUtils;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 系统-Bean具类
 *
 * @author LiuYF
 * @since 2026-12-11
 */
public class BeanUtil {
    /**
     * 复制对象
     *
     * @param source 源对象
     * @param target 目标对象类
     * @return 复制后的对象
     */
    public static <T> T copy(Object source, Class<T> target) {
        if (source == null || target == null) {
            return null;
        }
        try {
            T newInstance = target.newInstance();
            BeanUtils.copyProperties(source, newInstance);
            return newInstance;
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * 复制集合
     *
     * @param source 源集合
     * @param target 目标集合类
     * @return 复制后的集合
     */
    public static <T, K> List<K> copyList(List<T> source, Class<K> target) {
        if (null == source || source.isEmpty()) {
            return Collections.emptyList();
        }
        return source.stream().map(e -> copy(e, target)).collect(Collectors.toList());
    }
}
