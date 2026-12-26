package leaf.system.model;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * 系统-安全配置(密钥)
 *
 * @author LiuYF
 * @since  2026/12/02
 */
@Setter
@Getter
@Component
@ConfigurationProperties(prefix = "security")
public class SecurityProperties {
    /**
     * AES
     */
    private  AES aes = new AES();

    /**
     * RSA
     */
    private  RSA rsa = new RSA();

    @Setter
    @Getter
    public static class AES {
        /**
         * 密钥
         */
        private String key;
    }

    @Setter
    @Getter
    public static class RSA {
        /**
         * 公钥(加密)
         */
        private String publicKey;

        /**
         * 私钥(解密)
         */
        private String privateKey;
    }
}
