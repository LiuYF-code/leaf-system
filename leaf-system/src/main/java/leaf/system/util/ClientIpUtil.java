package leaf.system.util;

import jakarta.servlet.http.HttpServletRequest;
import java.net.InetAddress;
import java.util.List;

/**
 * 客户端 IP 获取工具类。
 * 安全原则：
 * 1. 只有 TCP 对端（request.getRemoteAddr()）落在可信代理网段内时，才解析 X-Forwarded-For；
 * 2. 对端不在可信网段内（例如客户端直连应用），一律忽略转发头，直接返回 TCP 对端地址；
 * 3. X-Forwarded-For 从右向左扫描，跳过所有可信代理地址，取第一个非代理地址作为客户端 IP；
 * 4. 可信网段硬编码在此，不依赖任何客户端可控的输入。
 * 前提：反向代理（Nginx/LB）必须用 $remote_addr 覆盖写入 X-Forwarded-For，
 *      而不是 $proxy_add_x_forwarded_for 追加，否则客户端伪造头会被保留。
 *
 * @author LiuYF
 * @since 2026-12-28
 *
 */
public final class ClientIpUtil {
    /**
     * 可信代理网段（CIDR 格式）。
     * 按实际网络拓扑修改；不要盲目加入 0.0.0.0/0 或过大的网段。
     * 常见内网段：127.0.0.1（本机）、10.0.0.0/8、172.16.0.0/12、192.168.0.0/16。
     */
    private static final List<String> TRUSTED_CIDRS = List.of(
            "127.0.0.1",
            "10.0.0.0/8",
            "172.16.0.0/12",
            "192.168.0.0/16"
    );

    private ClientIpUtil() {}

    /**
     * 获取可信客户端 IP。
     *
     * @param request 当前 HTTP 请求
     * @return 客户端 IP；无法确定时返回 TCP 对端地址
     */
    public static String getClientIp(HttpServletRequest request) {
        // 1. 取 TCP 对端地址并归一化（IPv6 回环统一成 127.0.0.1）
        String remoteAddr = normalize(request.getRemoteAddr());

        // 2. 关键安全校验：对端不是可信代理，转发头一律不信任，直接返回对端地址
        //    这防止客户端直连应用时伪造 X-Forwarded-For
        if (!isTrustedProxy(remoteAddr)) {
            return remoteAddr;
        }

        // 3. 对端是可信代理，读取 X-Forwarded-For
        String xff = request.getHeader("X-Forwarded-For");
        if (xff == null || xff.isBlank()) {
            // 代理未写入转发头，只能返回代理地址
            return remoteAddr;
        }

        // 4. 从右向左扫描：越靠右的条目越接近可信代理
        //    跳过所有可信代理地址，取第一个非可信地址作为客户端 IP
        String[] parts = xff.split(",");
        for (int i = parts.length - 1; i >= 0; i--) {
            String ip = normalize(parts[i].trim());
            // 忽略空值和 "unknown" 占位符
            if (ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
                continue;
            }
            // 找到第一个非可信代理地址，即为客户端 IP
            if (!isTrustedProxy(ip)) {
                return ip;
            }
        }

        // 5. 所有条目都是可信代理地址（异常情况），回退到最左侧条目
        return normalize(parts[0].trim());
    }

    /**
     * 归一化 IP 字符串：IPv6 回环地址统一为 127.0.0.1，去除首尾空白。
     */
    private static String normalize(String ip) {
        if (ip == null) {
            return "";
        }
        if ("0:0:0:0:0:0:0:1".equals(ip) || "::1".equals(ip)) {
            return "127.0.0.1";
        }
        return ip.trim();
    }

    /**
     * 判断给定 IP 是否落在可信代理网段内。
     * IP 格式非法或解析失败时返回 false（失败即不信任）。
     */
    private static boolean isTrustedProxy(String ip) {
        if (ip == null || ip.isEmpty()) {
            return false;
        }
        try {
            InetAddress addr = InetAddress.getByName(ip);
            for (String cidr : TRUSTED_CIDRS) {
                if (matchesCidr(addr, cidr)) {
                    return true;
                }
            }
        } catch (Exception e) {
            // 解析失败视为不可信
            return false;
        }
        return false;
    }

    /**
     * 判断 InetAddress 是否匹配给定的 CIDR 网段。
     * 支持 IPv4/IPv6；地址族不一致时返回 false。
     */
    private static boolean matchesCidr(InetAddress addr, String cidr) {
        try {
            String[] parts = cidr.split("/");
            InetAddress network = InetAddress.getByName(parts[0]);
            // 未指定前缀长度时按单地址匹配
            int prefix = parts.length > 1 ? Integer.parseInt(parts[1]) : 32;

            byte[] a = addr.getAddress();
            byte[] n = network.getAddress();
            // 地址族不一致（IPv4 vs IPv6）不匹配
            if (a.length != n.length) {
                return false;
            }

            // 逐字节比较前缀部分
            int fullBytes = prefix / 8;
            int remainBits = prefix % 8;
            for (int i = 0; i < fullBytes; i++) {
                if (a[i] != n[i]) {
                    return false;
                }
            }
            // 比较剩余位
            if (remainBits > 0) {
                int mask = 0xFF << (8 - remainBits);
                if ((a[fullBytes] & mask) != (n[fullBytes] & mask)) {
                    return false;
                }
            }
            return true;
        } catch (Exception e) {
            return false;
        }
    }
}