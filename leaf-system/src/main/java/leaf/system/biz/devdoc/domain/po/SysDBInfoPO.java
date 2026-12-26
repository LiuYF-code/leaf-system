package leaf.system.biz.devdoc.domain.po;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;

/**
 * 系统-开发文档模块 数据库信息 PO
 *
 * @author LiuYF
 * @since 2026-07-09
 */
public class SysDBInfoPO extends HashMap<String, Object> {
    /**
     * 将指定的值与此映射中的指定键相关联
     *
     * @param key 键
     * @param value 值
     * @return 与key关联的先前值，如果null没有映射， key
     */
    @Override
    public Object put(String key, Object value) {
        if (value != null) {
            String valueStr;

            // 将各个类型转为字符串
            if (value instanceof LocalDateTime) {
                valueStr = ((LocalDateTime) value).format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
            } else if (value instanceof LocalDate) {
                valueStr = ((LocalDate) value).format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
            } else {
                valueStr = String.valueOf(value);
            }
            return super.put(key, valueStr);
        }
        return super.put(key, null);
    }

    public String get(String key) {
        return String.valueOf(super.get(key));
    }
}
