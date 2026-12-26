package leaf.system.util.base;

import lombok.Getter;

import java.util.Collection;
import java.util.Objects;

/**
 * 系统-工具类-参数校验(链式调用)
 *
 * @author LiuYF
 * @since 2026-07-09
 */
@Getter
public class ParamValidator {

    /**
     * 是否校验通过
     */
    private boolean success = true;

    /**
     * 第一个失败提示
     */
    private String message;

    private ParamValidator() {}

    public static ParamValidator create() {
        return new ParamValidator();
    }

    /**
     * 设置失败信息（仅记录第一次失败）
     */
    private void fail(String message) {
        if (success) {
            success = false;
            this.message = message;
        }
    }

    /**
     * 非空对象
     */
    public ParamValidator notNull(Object value, String message) {
        if (success && Objects.isNull(value)) {
            this.fail(message);
        }
        return this;
    }

    /**
     * 字符串非空
     */
    public ParamValidator notEmpty(String value, String message) {
        if (success && (value == null || value.isEmpty())) {
            this.fail(message);
        }
        return this;
    }

    /**
     * 字符串非空（排除空格）
     */
    public ParamValidator notBlank(String value, String message) {
        if (success && (value == null || value.trim().isEmpty())) {
            this.fail(message);
        }
        return this;
    }

    /**
     * 集合非空
     */
    public ParamValidator notEmpty(Collection<?> value, String message) {
        if (success && (value == null || value.isEmpty())) {
            this.fail(message);
        }
        return this;
    }

    /**
     * 手机号
     */
    public ParamValidator phone(String value, String message) {
        if (success && !ValidateUtil.isPhone(value)) {
            this.fail(message);
        }
        return this;
    }

    /**
     * 邮箱
     */
    public ParamValidator email(String value, String message) {
        if (success && !ValidateUtil.isEmail(value)) {
            this.fail(message);
        }
        return this;
    }

    /**
     * 自定义校验
     */
    public ParamValidator custom(boolean condition, String message) {
        if (success && !condition) {
            this.fail(message);
        }
        return this;
    }

    /**
     * 是否校验失败
     */
    public boolean hasError() {
        return !success;
    }
}
