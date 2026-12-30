package leaf.system.util;

import leaf.system.core.SysLog;
import leaf.system.model.SecurityProperties;

import javax.crypto.Cipher;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.OAEPParameterSpec;
import javax.crypto.spec.PSource;
import javax.crypto.spec.SecretKeySpec;
import java.math.BigInteger;
import java.nio.charset.StandardCharsets;
import java.security.*;
import java.security.spec.MGF1ParameterSpec;
import java.security.spec.PKCS8EncodedKeySpec;
import java.security.spec.X509EncodedKeySpec;
import java.util.Base64;
import java.util.HashMap;
import java.util.Map;

/**
 * 系统-加解密工具类
 *
 * @author LiuYF
 */
public class CryptoUtil {
    /**
     * md5 加密
     *
     * @param str 需要加密的字符串
     * @return 加密后的字符串
     */
    public static String md5(String str) {
        try {
            MessageDigest md = MessageDigest.getInstance("MD5");// 生成一个MD5加密计算摘要
            md.update(str.getBytes());// 计算md5函数
            return new BigInteger(1, md.digest()).toString(16);// 16是表示转换为16进制数
        } catch (NoSuchAlgorithmException e) {
            return null;
        }
    }

    /**
     * AES 对称加密
     */
    public static class AES {
        /**
         * 获取key
         *
         * @return key
         */
        public static String getKey() {
            return SpringContextHolder.getBean(SecurityProperties.class).getAes().getKey();
        }

        /**
         * AES 加密(默认 ECB, 速度快但安全性低)
         *
         * @param str 需要加密的字符串
         * @return 加密后的字符串
         */
        public static String encrypt(String str) {
            try {
                Cipher cipher = Cipher.getInstance("AES");// 获取加密对象
                // 创建加密规则
                // 第一个参数key的字节
                // 第二个参数表示加密算法
                SecretKeySpec sks = new SecretKeySpec(getKey().getBytes(StandardCharsets.UTF_8), "AES");
                // ENCRYPT_MODE：加密模式
                // DECRYPT_MODE: 解密模式
                // 初始化加密模式和算法
                cipher.init(Cipher.ENCRYPT_MODE, sks);
                byte[] bytes = cipher.doFinal(str.getBytes(StandardCharsets.UTF_8));// 加密
                return Base64.getEncoder().encodeToString(bytes); // 返回加密后的数据
            } catch (Exception e) {
                return null;
            }
        }

        /**
         * AES 解密(默认 ECB, 速度快但安全性低)
         *
         * @param str 需要解密的字符串
         * @return 解密后的明文
         */
        public static String decrypt(String str) {
            if (str == null) {
                return null;
            }

            try {
                Cipher cipher = Cipher.getInstance("AES");// 获取Cipher对象
                SecretKeySpec sks = new SecretKeySpec(getKey().getBytes(StandardCharsets.UTF_8), "AES");// 指定密钥规则
                cipher.init(Cipher.DECRYPT_MODE, sks);
                // 解密
                byte[] bytes = Base64.getDecoder().decode(str);
                byte[] decryptedBytes = cipher.doFinal(bytes);
                return new String(decryptedBytes, StandardCharsets.UTF_8);
            } catch (Exception e) {
                return null;
            }
        }

        /**
         * AES 加密(CBC, 安全性高但速度较慢, 随机 IV, 输出 Base64(IV + 密文))
         *
         * @param str 明文
         * @return Base64 编码的 IV+密文，失败返回 null
         */
        public static String encryptCBC(String str) {
            try {
                byte[] iv = new byte[16];
                new SecureRandom().nextBytes(iv);
                Cipher cipher = Cipher.getInstance("AES/CBC/PKCS5Padding");
                SecretKeySpec sks = new SecretKeySpec(getKey().getBytes(StandardCharsets.UTF_8), "AES");
                cipher.init(Cipher.ENCRYPT_MODE, sks, new IvParameterSpec(iv));
                byte[] cipherBytes = cipher.doFinal(str.getBytes(StandardCharsets.UTF_8));

                // IV + 密文 拼成一个数组
                byte[] combined = new byte[iv.length + cipherBytes.length];
                System.arraycopy(iv, 0, combined, 0, iv.length);
                System.arraycopy(cipherBytes, 0, combined, iv.length, cipherBytes.length);
                return Base64.getEncoder().encodeToString(combined);
            } catch (Exception e) {
                return null;
            }
        }

        /**
         * AES 解密(CBC, 安全性高但速度较慢, 随机 IV, 输入 Base64(IV + 密文))
         *
         * @param str Base64 编码的 IV+密文
         * @return 明文，失败返回 null
         */
        public static String decryptCBC(String str) {
            if (str == null) {
                return null;
            }
            try {
                byte[] combined = Base64.getDecoder().decode(str);
                if (combined.length < 16) {
                    return null; // 至少要有 IV
                }

                byte[] iv = new byte[16];
                System.arraycopy(combined, 0, iv, 0, 16);
                byte[] cipherBytes = new byte[combined.length - 16];
                System.arraycopy(combined, 16, cipherBytes, 0, cipherBytes.length);
                Cipher cipher = Cipher.getInstance("AES/CBC/PKCS5Padding");
                SecretKeySpec sks = new SecretKeySpec(getKey().getBytes(StandardCharsets.UTF_8), "AES");
                cipher.init(Cipher.DECRYPT_MODE, sks, new IvParameterSpec(iv));
                byte[] plainBytes = cipher.doFinal(cipherBytes);
                return new String(plainBytes, StandardCharsets.UTF_8);
            } catch (Exception e) {
                return null;
            }
        }

        /**
         * AES 加密(CBC, 安全性高但速度较慢, 指定iv)
         *
         * @param str 需要加密的字符串
         * @param iv iv
         * @return 加密后的字符串
         */
        public static String encryptCBC(String str, String iv) {
            try {
                Cipher cipher = Cipher.getInstance("AES/CBC/PKCS5Padding");
                SecretKeySpec sks = new SecretKeySpec(getKey().getBytes(StandardCharsets.UTF_8), "AES");
                cipher.init(Cipher.ENCRYPT_MODE, sks, new IvParameterSpec(iv.getBytes(StandardCharsets.UTF_8)));
                byte[] bytes = cipher.doFinal(str.getBytes(StandardCharsets.UTF_8));
                return Base64.getEncoder().encodeToString(bytes);
            } catch (Exception e) {
                return null;
            }
        }

        /**
         * AES 解密(CBC, 安全性高但速度较慢， 指定iv)
         *
         * @param str 需要解密的字符串
         * @param iv iv
         * @return 解密后的明文
         */
        public static String decryptCBC(String str, String iv) {
            if (str == null) return null;
            try {
                Cipher cipher = Cipher.getInstance("AES/CBC/PKCS5Padding");
                SecretKeySpec sks = new SecretKeySpec(getKey().getBytes(StandardCharsets.UTF_8), "AES");
                cipher.init(Cipher.DECRYPT_MODE, sks, new IvParameterSpec(iv.getBytes(StandardCharsets.UTF_8)));
                byte[] bytes = Base64.getDecoder().decode(str);
                return new String(cipher.doFinal(bytes), StandardCharsets.UTF_8);
            } catch (Exception e) {
                return null;
            }
        }
    }

    /**
     * RSA 非对称加密
     */
    public static class RSA {
        /**
         * 获取key
         *
         * @return key
         */
        public static SecurityProperties.RSA getKey() {
            return SpringContextHolder.getBean(SecurityProperties.class).getRsa();
        }

        /**
         * RSA 加密
         *
         * @param str 需要加密的字符串
         * @return 加密后的字符串
         */
        public static String encrypt(String str) {
            if (str == null) {
                return null;
            }

            try {
                PublicKey publicKey = getPublicKey(getKey().getPublicKey());
                byte[] encryptedBytes = encrypt(str, publicKey);
                return bytesToHex(encryptedBytes);
            } catch (Exception e) {
                throw new RuntimeException("RSA 加密失败", e);
            }
        }

        /**
         * RSA解密
         *
         * @param str 需要解密的字符串
         * @return 解密后的明文
         */
        public static String decrypt(String str) {
            if (str == null) {
                return null;
            }

            try {
                PrivateKey privateKey = getPrivateKey(getKey().getPrivateKey());
                byte[] decryptedBytes = decrypt(hexToBytes(str), privateKey);
                return new String(decryptedBytes, StandardCharsets.UTF_8);
            } catch (Exception e) {
                throw new RuntimeException("RSA 解密失败", e);
            }
        }

        /**
         * 生成 RSA 签名
         *
         * @param plaintext 需要签名的明文
         * @return 签名字符串
         */
        public static String signature(String plaintext) {
            try {
                PrivateKey signPrivateKey = getPrivateKey(getKey().getPrivateKey());
                return generateSignature(plaintext, signPrivateKey);
            } catch (Exception e) {
                return null;
            }
        }

        /**
         * RSA 验签
         *
         * @param signature 签名
         * @param plaintext 明文
         * @return true验证成功
         */
        public static boolean verifySignature(String signature, String plaintext) {
            try {
                PublicKey verifyPublicKey = getPublicKey(getKey().getPublicKey());
                return verifySignature(plaintext, signature, verifyPublicKey);
            } catch (Exception e) {
                return false;
            }
        }

        /**
         * 生成密钥对
         *
         * @param keySize 密钥长度
         *                keysize=1024--117
         *                keysize=2048--245
         *                keysize=3072--373
         *                keysize=4096--501
         * @return Map 类型
         * {
         *     "PUBLIC_KEY": "公钥",
         *     "PRIVATE_KEY": "私钥"
         * }
         */
        public static Map<String , String> generateRSAKey(int keySize) {
            Map<String, String> map = new HashMap<>();
            try {
                // 生成密钥对
                KeyPairGenerator keyPairGenerator = KeyPairGenerator.getInstance("RSA");
                keyPairGenerator.initialize(keySize);
                KeyPair keyPair = keyPairGenerator.generateKeyPair();
                // 获取公钥和私钥
                PublicKey publicKey = keyPair.getPublic();
                PrivateKey privateKey = keyPair.getPrivate();
                // 将公钥和私钥转换为PEM格式的字符串
                X509EncodedKeySpec spec1 = new X509EncodedKeySpec(publicKey.getEncoded());
                byte[] encodedKey1 = Base64.getEncoder().encode(spec1.getEncoded());
                String publicKeyStr = "-----BEGIN PUBLIC KEY-----\n" +
                        new String(encodedKey1) +
                        "\n-----END PUBLIC KEY-----";
                PKCS8EncodedKeySpec spec2 = new PKCS8EncodedKeySpec(privateKey.getEncoded());
                byte[] encodedKey2 = Base64.getEncoder().encode(spec2.getEncoded());

                String privateKeyStr = "-----BEGIN PRIVATE KEY-----\n" +
                        new String(encodedKey2) +
                        "\n-----END PRIVATE KEY-----";
                map.put("PUBLIC_KEY", publicKeyStr);
                map.put("PRIVATE_KEY", privateKeyStr);
            } catch (Exception e) {
                throw new RuntimeException("生成RSA密钥对失败", e);
            }
            return map;
        }

        /**
         * 将 PEM 格式的公钥字符串转换为 PublicKey 对象
         *
         * @param publicKeyStr 公钥
         * @return PublicKey 对象
         * @throws Exception 转换发生异常
         */
        private static PublicKey getPublicKey(String publicKeyStr) throws Exception {
            String key = publicKeyStr
                    .replace("-----BEGIN PUBLIC KEY-----", "")
                    .replace("-----END PUBLIC KEY-----", "")
                    .replaceAll("\\s", "");
            byte[] keyBytes = Base64.getDecoder().decode(key);
            X509EncodedKeySpec keySpec = new X509EncodedKeySpec(keyBytes);
            return KeyFactory.getInstance("RSA").generatePublic(keySpec);
        }

        /**
         * 将 PEM 格式的私钥字符串转换为 PrivateKey 对象
         *
         * @param privateKeyStr 私钥
         * @return PrivateKey 对象
         * @throws Exception 转换发生异常
         */
        private static PrivateKey getPrivateKey(String privateKeyStr) throws Exception {
            String key = privateKeyStr
                    .replace("-----BEGIN PRIVATE KEY-----", "")
                    .replace("-----END PRIVATE KEY-----", "")
                    .replaceAll("\\s", "");
            byte[] keyBytes = Base64.getDecoder().decode(key);
            PKCS8EncodedKeySpec keySpec = new PKCS8EncodedKeySpec(keyBytes);
            return KeyFactory.getInstance("RSA").generatePrivate(keySpec);
        }

        /**
         * 使用公钥进行加密
         *
         * @param plaintext 明文
         * @param publicKey 公钥
         * @return 加密后的字节数组
         * @throws Exception 转换发生异常
         */
        private static byte[] encrypt(String plaintext, PublicKey publicKey) throws Exception {
//            Cipher cipher = Cipher.getInstance("RSA/ECB/PKCS1Padding");
            Cipher cipher = Cipher.getInstance("RSA/ECB/OAEPPadding");
            OAEPParameterSpec oaepParams = new OAEPParameterSpec(
                    "SHA-256",
                    "MGF1",
                    MGF1ParameterSpec.SHA256,
                    PSource.PSpecified.DEFAULT
            );
            cipher.init(Cipher.ENCRYPT_MODE, publicKey, oaepParams);
            return cipher.doFinal(plaintext.getBytes(StandardCharsets.UTF_8));
        }

        /**
         * 使用私钥进行解密
         *
         * @param ciphertext 密文
         * @param privateKey 私钥
         * @return 加密后的字节数组
         * @throws Exception 转换发生异常
         */
        private static byte[] decrypt(byte[] ciphertext, PrivateKey privateKey) throws Exception {
//            Cipher cipher = Cipher.getInstance("RSA/ECB/PKCS1Padding");
            Cipher cipher = Cipher.getInstance("RSA/ECB/OAEPPadding");
            OAEPParameterSpec oaepParams = new OAEPParameterSpec(
                    "SHA-256",
                    "MGF1",
                    MGF1ParameterSpec.SHA256,
                    PSource.PSpecified.DEFAULT
            );
            cipher.init(Cipher.DECRYPT_MODE, privateKey, oaepParams);
            return cipher.doFinal(ciphertext);
        }

        /**
         * 使用私钥生成数字签名
         *
         * @param plaintext 明文
         * @param privateKey 私钥
         * @return 生成后的数字签名
         * @throws Exception 转换发生异常
         */
        private static String generateSignature(String plaintext, PrivateKey privateKey) throws Exception {
            Signature signature = Signature.getInstance("SHA256withRSA");
            signature.initSign(privateKey);
            signature.update(plaintext.getBytes(StandardCharsets.UTF_8));
            byte[] signBytes = signature.sign();
            return bytesToHex(signBytes);
        }

        /**
         * 使用公钥验证数字签名
         *
         * @param plaintext 明文
         * @param signature 签名
         * @param publicKey 公钥
         * @return true验证成功
         * @throws Exception 转换发生异常
         */
        private static boolean verifySignature(String plaintext, String signature, PublicKey publicKey) throws Exception {
            Signature verifier = Signature.getInstance("SHA256withRSA");
            verifier.initVerify(publicKey);
            verifier.update(plaintext.getBytes(StandardCharsets.UTF_8));
            byte[] signatureBytes = hexToBytes(signature);
            return verifier.verify(signatureBytes);
        }

        /**
         * 将字节数组转换为十六进制字符串
         *
         * @param bytes 需要转换的字节数组
         * @return 转换后的十六进制字符串
         */
        private static String bytesToHex(byte[] bytes) {
            StringBuilder sb = new StringBuilder();

            for (byte b : bytes) {
                String hex = Integer.toHexString(b & 0xFF);
                if (hex.length() == 1) { sb.append('0'); }
                sb.append(hex);
            }
            return sb.toString();
        }

        /**
         * 将十六进制字符串转换为字节数组
         *
         * @param hex 需要转换的十六进制字符串
         * @return 转换后的字节数组
         */
        private static byte[] hexToBytes(String hex) {
            int len = hex.length();
            byte[] bytes = new byte[len / 2];

            for (int i = 0; i < len; i += 2) {
                bytes[i / 2] = (byte) ((Character.digit(hex.charAt(i), 16) << 4) + Character.digit(hex.charAt(i + 1), 16));
            }
            return bytes;
        }
    }
}
