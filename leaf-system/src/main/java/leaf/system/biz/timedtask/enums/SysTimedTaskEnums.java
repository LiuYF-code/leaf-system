package leaf.system.biz.timedtask.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 系统-定时任务模块 枚举
 *
 * @since 2026-11-21
 * @author LiuYF
 */
public class SysTimedTaskEnums {
    /**
     * 状态枚举
     */
    @Getter
    @AllArgsConstructor
    public enum Status {
        /**
         * 启动
         */
        START("1"),
        /**
         * 暂停
         */
        PAUSE("2"),
        /**
         * 停止
         */
        STOP("3");
        /**
         * 状态码
         */
        private final String code;

        /**
         * 判断 code 是否相等
         */
        public boolean eq(String code) {
            return this.code.equals(code);
        }
    }

    /**
     * 故障策略枚举
     */
    @Getter
    @AllArgsConstructor
    public enum MisfirePolicy {
        /**
         * 默认策略
         */
        DEFAULT("1"),
        /**
         * 立即执行
         */
        IMMEDIATE("2"),
        /**
         * 执行一次
         */
        NEXT_ONE("3"),
        /**
         * 忽略
         */
        IGNORE("4");
        /**
         * 状态码
         */
        private final String code;

        /**
         * 根据编码获取枚举
         *
         * @param code 状态码
         * @return 枚举对象
         */
        public static MisfirePolicy getByCode(String code) {
            for (MisfirePolicy value : values()) {
                if (value.getCode().equals(code)) {
                    return value;
                }
            }
            return DEFAULT;
        }

        /**
         * 判断 code 是否相等
         *
         * @param code 状态码
         */
        public boolean eq(String code) {
            return this.code.equals(code);
        }
    }
}
