package leaf.system.exception;

/**
 * 系统-分布式锁异常
 *
 * @author LiuYF
 * @since 2026-12-01
 */
public class DistributedLockException extends RuntimeException {

    public DistributedLockException(String message) {
        super(message);
    }

    public DistributedLockException(String message, Throwable cause) {
        super(message, cause);
    }
}
