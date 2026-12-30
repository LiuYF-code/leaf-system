package leaf.system.core;

import jakarta.servlet.http.HttpServletResponse;
import leaf.system.util.CryptoUtil;
import leaf.system.util.ServletUtil;
import leaf.system.biz.user.domain.vo.SysUserVO;
import leaf.system.util.HttpUtil;
import leaf.system.util.base.JSONUtil;
import leaf.system.model.LSCurrentUser;

import java.util.ArrayList;
import java.util.List;

/**
 * 系统-系统用户
 *
 * @author LiuYF
 * @since 2026-05-27
 */
public class SysUserManager {
    public final static String LS_PASSWORD_SALT = "LSPWDSALT";

    public final static String LS_TOKEN_NAME = "ls-token";

    /**
     * token key
     */
    public final static String LS_TOKEN_KEY = "AdminToken";

    /**
     * 密码加密
     *
     * @param password 密码
     * @return 加密后的密码
     */
    public static String md5Pwd(String password) {
        return CryptoUtil.md5(LS_PASSWORD_SALT + "::" + password);
    }

    /**
     * 当前登录用户
     */
    private static final ThreadLocal<LSCurrentUser> CURRENT_USER = new ThreadLocal<>();

    /**
     * 设置当前用户
     *
     * @param currentUser 当前用户
     */
    public static void setCurrent(LSCurrentUser currentUser) {
        CURRENT_USER.set(currentUser);
    }

    /**
     * 获取当前用户
     *
     * @return 当前用户
     */
    public static LSCurrentUser getCurrent() {
        return CURRENT_USER.get();
    }

    /**
     * 移除当前用户，防止内存泄漏
     */
    public static void removeCurrentUser() {
        CURRENT_USER.remove();
    }

    /**
     * 设置后台登录
     *
     * @param userId 用户ID
     * @param duration 过期时间的时间戳（秒级）
     *                 -1表示浏览器关闭后失效
     * @param tokenVersion token版本
     */
    public static void setBackendLogin(String userId, long duration, String tokenVersion) {
        HttpServletResponse response = HttpUtil.response();
        int durationMs = (int) (duration * 1000);

        ServletUtil.setCookie(
                response, LS_TOKEN_KEY,
                generateToken(
                        true,
                        duration,
                        new UserInfo(userId, tokenVersion, null)
                ),
                durationMs
        );
    }

    /**
     * 获取后台登录
     *
     * @return SysUserVO
     */
    public static SysUserVO getBackendLogin() {
        return getCurrent().getUser();
    }

    /**
     * 获取后台登录ID
     *
     * @return 登录用户ID
     */
    public static String getLoginId() {
        return getCurrent().getId();
    }

    /**
     * 移除后台登录
     */
    public static void removeBackendLoginId() {
        ServletUtil.clearCookie(HttpUtil.response(),LS_TOKEN_KEY);
    }

    /**
     * 获取用户角色ID列表
     *
     * @return 角色ID列表
     */
    public static List<String> getRoleIdList() {
        List<String> result = new ArrayList<>();

        if (getCurrent().getUser() != null) {
            result.addAll(getCurrent().getUser().getRoleIdList());
        }
        return result.stream().distinct().toList();
    }

    /**
     * 生成token
     *
     * @param isBackend 是否后台
     * @param duration 过期时间(时间戳)
     * @param userInfo 用户信息
     * @return token
     */
    public static String generateToken(boolean isBackend, long duration, UserInfo userInfo) {
        String tokenJson = JSONUtil.toJson(
                new Token(
                        LS_TOKEN_NAME,
                        isBackend,
                        duration,
                        System.currentTimeMillis(),
                        userInfo
                )
        );
        return CryptoUtil.AES.encryptCBC(tokenJson);
    }

    /**
     * 解析token
     *
     * @param token token
     * @return Token
     */
    public static Token parseToken(String token) {
        String decrypt = CryptoUtil.AES.decryptCBC(token);

        if (decrypt == null) {
            return null;
        }
        return JSONUtil.toObject(decrypt, Token.class);
    }

    /**
     * Token信息
     *
     * @param name token名称
     * @param isBackend 是否后台
     * @param duration 持续时间
     * @param loginTime 登录时间
     * @param userInfo 用户信息
     */
    public record Token(
            String name,
            boolean isBackend,
            long duration,
            long loginTime,
            UserInfo userInfo) {}

    /**
     * 用户信息
     *
     * @param id ID
     * @param tokenVersion token版本
     * @param extra 额外信息
     */
    public record UserInfo(
            String id,
            String tokenVersion,
            String extra) {}
}
