package leaf.system.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 系统-通用枚举
 *
 * @author LiuYF
 * @since 2026-04-13
 */
public class CommonEnum {
    /**
     * 是否枚举
     */
    @Getter
    @AllArgsConstructor
    public enum YesNo {
        YES("1", "是"),
        NO("0", "否");
        /**
         * 状态码
         */
        private final String code;
        /**
         * 描述
         */
        private final String name;

        /**
         * 根据编码获取枚举
         *
         * @param code 状态码
         * @return 枚举对象
         */
        public static YesNo getByCode(String code) {
            for (YesNo value : values()) {
                if (value.getCode().equals(code)) {
                    return value;
                }
            }
            return null;
        }

        /**
         * 判断 code 是否相等
         *
         * @param code 状态码
         */
        public boolean eq(Object code) {
            return this.code.equals(String.valueOf(code));
        }
    }

    /**
     * 排序枚举
     */
    @Getter
    @AllArgsConstructor
    public enum Sort {
        ASC("asc", "正序"),
        DESC("desc", "倒序");
        /**
         * 状态码
         */
        private final String code;
        /**
         * 描述
         */
        private final String name;

        /**
         * 根据编码获取枚举
         *
         * @param code 状态码
         * @return 枚举对象
         */
        public static Sort getByCode(String code) {
            for (Sort value : values()) {
                if (value.getCode().equals(code)) {
                    return value;
                }
            }
            return null;
        }
    }
}
