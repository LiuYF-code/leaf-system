package leaf.system.util.base;

import org.springframework.util.CollectionUtils;

import java.util.*;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.function.Function;

/**
 * 系统-List集合工具类
 *
 * @author LiuYF
 * @since 2026-11-6
 */
public class ListUtil {
    /**
     * 根据指定属性分割集合
     *
     * @param list 需要分割的集合
     * @param extractor 属性提取 Lambda 例如: User::getId
     * @param delimiter 分割标识
     * @param <T> 集合元素类型
     * @param <R> 属性类型
     * @return 分割后的集合
     */
    public static <T, R> List<List<T>> splitByProperty(
            List<T> list,
            Function<T, R> extractor,
            R delimiter) {

        List<List<T>> result = new ArrayList<>();
        List<T> currentGroup = new ArrayList<>();
        result.add(currentGroup);

        for (T item : list) {
            // 判断当前对象是否等于分割标识
            if (Objects.equals(extractor.apply(item), delimiter)) {
                currentGroup = new ArrayList<>();
                result.add(currentGroup);
                continue;
            }

            currentGroup.add(item);
        }
        return result;
    }

    /**
     * 对比集合并直接执行回调
     *
     * @param oldDataList 旧集合
     * @param newDataList 新集合
     * @param extractor 需要对比的属性 Lambda 例如: User::getId
     * @param addProcessor 处理新增数据的逻辑(回调) 允许为 null
     * @param updateProcessor 处理更新数据的逻辑(回调) 允许为 null
     * @param deleteProcessor 处理删除数据的逻辑(回调) 允许为 null
     * @param <T> 集合元素类型
     * @param <R> 属性类型
     */
    public static <T, R> void compare(
            List<T> oldDataList,
            List<T> newDataList,
            Function<T, R> extractor,
            Consumer<List<T>> addProcessor,
            Consumer<List<T>> updateProcessor,
            Consumer<List<T>> deleteProcessor) {
        // 1. 安全处理空集合
        List<T> oldList = Optional.ofNullable(oldDataList).orElse(Collections.emptyList());
        List<T> newList = Optional.ofNullable(newDataList).orElse(Collections.emptyList());

        // 2. 如果没有新数据 -> 全删
        if (CollectionUtils.isEmpty(newList)) {
            if (!CollectionUtils.isEmpty(oldList) && deleteProcessor != null) {
                deleteProcessor.accept(oldList);
            }
            return;
        }

        // 3. 如果没有旧数据 -> 全增
        if (CollectionUtils.isEmpty(oldList)) {
            if (addProcessor != null) {
                addProcessor.accept(newList);
            }
            return;
        }

        // 4. 构建旧数据 Map(容量设置：size / 0.75 + 1，防止扩容)
        Map<R, T> oldMap = new HashMap<>((int) (oldList.size() / 0.75F + 1.0F));
        for (T item : oldList) {
            oldMap.put(extractor.apply(item), item);
        }

        // 准备临时容器
        List<T> addedList = new ArrayList<>();
        List<T> updatedList = new ArrayList<>();

        // 5. 遍历新数据，分类 "新增" 和 "修改"
        for (T newItem : newList) {
            R key = extractor.apply(newItem);
            // 尝试移除。如果返回非空，说明旧集合里有 -> 更新；否则 -> 新增
            T oldItem = oldMap.remove(key);
            if (oldItem != null) {
                updatedList.add(newItem);
            } else {
                addedList.add(newItem);
            }
        }

        // 6. Map 中剩下的就是 "删除"
        List<T> deletedList = new ArrayList<>(oldMap.values());

        // 7. 执行回调
        if (addProcessor != null && !CollectionUtils.isEmpty(addedList)) {
            addProcessor.accept(addedList);
        }
        if (updateProcessor != null && !CollectionUtils.isEmpty(updatedList)) {
            updateProcessor.accept(updatedList);
        }
        if (deleteProcessor != null && !CollectionUtils.isEmpty(deletedList)) {
            deleteProcessor.accept(deletedList);
        }
    }

    /**
     * 将扁平化数组转为树结构 时间复杂度：O(n)；空间复杂度：O(n)
     *
     * @param source 源数据
     * @param keyGetter keyGetter
     * @param parentKeyGetter parentKeyGetter
     * @param childrenSetter childrenSetter
     * @return 转换后的树结构
     */
    public static <T> List<T> list2Tree(
            List<T> source,
            Function<T, Object> keyGetter,
            Function<T, Object> parentKeyGetter,
            BiConsumer<T, List<T>> childrenSetter) {
        // 结果集合
        List<T> result = new ArrayList<>();

        if (source == null || source.isEmpty()) {
            return result;
        }

        // 1. 建立 父key -> 子节点列表 的映射
        Map<Object, List<T>> childrenMap = new HashMap<>(source.size());

        // 2. 遍历所有节点，将子节点放入父节点的children中
        for (T item : source) {
            // 取出 parentKey
            Object parentKey = parentKeyGetter.apply(item);

            // 根节点
            if (parentKey == null || "".equals(parentKey)) {
                result.add(item);
            } else {
                childrenMap.computeIfAbsent(parentKey, k -> new ArrayList<>()).add(item);
            }
        }

        // 3. 回填 children
        for (T item : source) {
            // 取出 key
            Object key = keyGetter.apply(item);
            List<T> children = childrenMap.get(key);

            if (children != null) {
                childrenSetter.accept(item, children);
            }
        }
        return result;
    }
}
