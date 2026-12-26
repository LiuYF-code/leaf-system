package leaf.system.annotate;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 启动Mail
 */
// 只能用于类上
@Target(ElementType.TYPE)
// 运行时保留
@Retention(RetentionPolicy.RUNTIME)
public @interface EnableMail {
}
