package org.demo.utils;

import lombok.extern.slf4j.Slf4j;
import org.apache.commons.codec.binary.Base64;
import org.bouncycastle.jce.provider.BouncyCastleProvider;

import javax.crypto.Cipher;
import java.io.ByteArrayOutputStream;
import java.io.FileInputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.security.*;
import java.security.cert.CertificateFactory;
import java.security.cert.X509Certificate;
import java.security.spec.PKCS8EncodedKeySpec;
import java.security.spec.X509EncodedKeySpec;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.Map;

/**
 * RSA 2048/1024 PKCS12
 */
@Slf4j
public class RSAUtil {
    private static final Provider provider = new BouncyCastleProvider();
    public static final String ALGORITHM = "RSA";
    public static final String PKCS_TYPE = "PKCS12";
    public static final String SIGN_ALGORITHM = "SHA256withRSA"; //SHA512withRSA
    public static final String SHA512 = "SHA512withRSA";
    public static final String TRANSFORMATION = "RSA/ECB/PKCS1Padding";
    public static final int KEY_2048_SIZE = 2048;
    public static final String PUBLIC_KEY = "public";
    public static final String PRIVATE_KEY = "private";

    public static Map<String, String> generateKeyPair() throws Exception {
        return generateKeyPair(KEY_2048_SIZE);
    }

    /**
     * 生成秘钥
     *
     * @return
     * @throws Exception
     */
    public static Map<String, String> generateKeyPair(Integer size) throws Exception {
        KeyPairGenerator keyPairGenerator = KeyPairGenerator.getInstance(ALGORITHM, provider);
        // 使用 SecureRandom 类获取随机数生成器
        keyPairGenerator.initialize(size, new SecureRandom());
        KeyPair keyPair = keyPairGenerator.generateKeyPair();
        // 获取公钥和私钥
        PublicKey publicKey = keyPair.getPublic();
        PrivateKey privateKey = keyPair.getPrivate();
        Map<String, String> map = new HashMap<>();
        map.put(PUBLIC_KEY, getKeyBase64(publicKey));
        map.put(PRIVATE_KEY, getKeyBase64(privateKey));
        return map;
    }

    /**
     * 获取私钥
     *
     * @param privateKey 私钥字符串
     * @return
     */
    public static PrivateKey getPrivateKey(String privateKey) throws Exception {
        // 移除 PEM 文件的头部和尾部
        privateKey = privateKey.replace("-----BEGIN PRIVATE KEY-----", "");
        privateKey = privateKey.replace("-----END PRIVATE KEY-----", "");
        privateKey = privateKey.replaceAll("\\s", ""); // 移除所有空白字符
        privateKey = privateKey.replaceAll("\n", "");
        KeyFactory keyFactory = KeyFactory.getInstance(ALGORITHM, provider);
        byte[] decodedKey = Base64.decodeBase64(privateKey.getBytes());
        PKCS8EncodedKeySpec keySpec = new PKCS8EncodedKeySpec(decodedKey);
        return keyFactory.generatePrivate(keySpec);
    }

    /**
     * 获取公钥
     *
     * @param publicKey 公钥字符串
     * @return
     */
    public static PublicKey getPublicKey(String publicKey) throws Exception {
        publicKey = publicKey.replace("-----BEGIN PUBLIC KEY-----", "");
        publicKey = publicKey.replace("-----END PUBLIC KEY-----", "");
        publicKey = publicKey.replaceAll("\\s", ""); // 移除所有空白字符
        publicKey = publicKey.replaceAll("\n", "");
        KeyFactory keyFactory = KeyFactory.getInstance(ALGORITHM, provider);
        byte[] decodedKey = Base64.decodeBase64(publicKey.getBytes());
        X509EncodedKeySpec keySpec = new X509EncodedKeySpec(decodedKey);
        return keyFactory.generatePublic(keySpec);
    }

    /**
     * 加密
     *
     * @param key
     * @param data
     * @return
     * @throws Exception
     */
    public static String encrypt(String key, String data) throws Exception {
        return Base64.encodeBase64String(encrypt(getPublicKey(key), data.getBytes(StandardCharsets.UTF_8)));
    }

    /**
     * 解密
     *
     * @param key
     * @param data
     * @return
     * @throws Exception
     */
    public static String decrypt(String key, String data) throws Exception {
        return new String(decrypt(getPrivateKey(key), Base64.decodeBase64(data)));
    }

    /**
     * 加密
     *
     * @param key  加密的密钥
     * @param data 待加密的明文数据
     * @return 加密后的数据
     * @throws Exception
     */
    public static byte[] encrypt(Key key, byte[] data) throws Exception {
        try {
            Cipher cipher = Cipher.getInstance(TRANSFORMATION, provider);
            cipher.init(Cipher.ENCRYPT_MODE, key);
            int blockSize = cipher.getBlockSize();//获得加密块大小，如：加密前数据为128个byte，而key_size=1024 加密块大小为 127 byte,加密后为128个byte;因此共有2个加密块，第一个127 byte第二个为1个byte
            int outputSize = cipher.getOutputSize(data.length);//获得加密块加密后块大小
            int leavedSize = data.length % blockSize;
            int blocksSize = leavedSize != 0 ? data.length / blockSize + 1 : data.length / blockSize;
            byte[] raw = new byte[outputSize * blocksSize];
            int i = 0;
            while (data.length - i * blockSize > 0) {
                cipher.doFinal(data, i * blockSize, Math.min(data.length - i * blockSize, blockSize), raw, i * outputSize);
                // 这里面doUpdate方法不可用，查看源代码后发现每次doUpdate后并没有什么实际动作除了把byte[]放到 ByteArrayOutputStream中，而最后doFinal的时候才将所有的byte[]进行加密，可是到了此时加密块大小很可能已经超出了 OutputSize所以只好用dofinal方法。
                i++;
            }
            return raw;
        } catch (Exception e) {
            log.error("处理失败: {}", e.getMessage(), e);
            throw e;
        }
    }

    /**
     * 解密
     *
     * @param key 解密的密钥
     * @param raw 已经加密的数据
     * @return 解密后的明文
     * @throws Exception
     */
    public static byte[] decrypt(Key key, byte[] raw) throws Exception {
        try {
            Cipher cipher = Cipher.getInstance(TRANSFORMATION, provider);
            cipher.init(Cipher.DECRYPT_MODE, key);
            int blockSize = cipher.getBlockSize();
            ByteArrayOutputStream bout = new ByteArrayOutputStream(64);
            int j = 0;
            while (raw.length - j * blockSize > 0) {
                bout.write(cipher.doFinal(raw, j * blockSize, blockSize));
                j++;
            }
            return bout.toByteArray();
        } catch (Exception e) {
            log.error("处理失败: {}", e.getMessage(), e);
            throw e;
        }
    }

    /**
     * 签名
     *
     * @param privateKey
     * @param text
     * @return
     * @throws Exception
     */
    public static String sign(PrivateKey privateKey, String text, String signAlgorithm) throws Exception {
        signAlgorithm = StringUtil.getValue(signAlgorithm, SIGN_ALGORITHM);
        Signature signature = Signature.getInstance(signAlgorithm, provider);
        signature.initSign(privateKey);
        signature.update(text.getBytes(StandardCharsets.UTF_8));
        byte[] data = signature.sign();
        return Base64.encodeBase64String(data);
    }

    /**
     * 签名
     *
     * @param privateKey
     * @param text
     * @return
     * @throws Exception
     */
    public static String sign(String privateKey, String text) throws Exception {
        return sign(privateKey, text, null);
    }

    /**
     * 签名
     *
     * @param privateKey
     * @param text
     * @return
     * @throws Exception
     */
    public static String sign(String privateKey, String text, String signAlgorithm) throws Exception {
        return sign(getPrivateKey(privateKey), text, signAlgorithm);
    }

    /**
     * 验签
     *
     * @param publicKey
     * @param text
     * @param sign
     * @return
     * @throws Exception
     */
    public static boolean verify(String publicKey, String text, String sign) throws Exception {
        return verify(publicKey, text, sign, null);
    }

    /**
     * 验签
     *
     * @param publicKey
     * @param text
     * @param sign
     * @return
     * @throws Exception
     */
    public static boolean verify(String publicKey, String text, String sign, String signAlgorithm) throws Exception {
        return verify(getPublicKey(publicKey), text, sign, signAlgorithm);
    }

    /**
     * 验签
     *
     * @param publicKey
     * @param text
     * @param sign
     * @return
     * @throws Exception
     */
    public static boolean verify(PublicKey publicKey, String text, String sign, String signAlgorithm) throws Exception {
        signAlgorithm = StringUtil.getValue(signAlgorithm, SIGN_ALGORITHM);
        Signature signature = Signature.getInstance(signAlgorithm, provider);
        signature.initVerify(publicKey);
        signature.update(text.getBytes(StandardCharsets.UTF_8));
        byte[] signed = Base64.decodeBase64(sign);
        return signature.verify(signed);
    }

    /**
     * 加载公钥
     */
    public static PublicKey loadPublicKey(String path) throws Exception {
        try (InputStream inStream = Files.newInputStream(Paths.get(path))) {
            // 创建X509工厂类
            CertificateFactory cf = CertificateFactory.getInstance("X.509");
            // 创建证书对象
            X509Certificate oCert = (X509Certificate) cf.generateCertificate(inStream);
            return oCert.getPublicKey();
        }
    }

    /**
     * 加载私钥
     */
    public static PrivateKey loadPrivateKey(String path, String password) throws Exception {
        try (FileInputStream ksfis = new FileInputStream(path)) {
            KeyStore ks = KeyStore.getInstance(PKCS_TYPE);
            char[] storePwd = password.toCharArray();
            char[] keyPwd = password.toCharArray();
            ks.load(ksfis, storePwd);
            String keyAlias = null;
            Enumeration<String> enumas = ks.aliases();
            if (enumas.hasMoreElements()) {
                keyAlias = enumas.nextElement();
            }
            // 从密钥仓库得到私钥
            return (PrivateKey) ks.getKey(keyAlias, keyPwd);
        }
    }

    /**
     * 获取秘钥base64字符串
     *
     * @param key
     * @return
     */
    public static String getKeyBase64(Key key) {
        return Base64.encodeBase64String(key.getEncoded());
    }
}