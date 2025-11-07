package com.lrmz.util;

import org.mindrot.jbcrypt.BCrypt;
import org.bouncycastle.jce.provider.BouncyCastleProvider;
import org.bouncycastle.crypto.engines.SM4Engine;
import org.bouncycastle.crypto.modes.CBCBlockCipher;
import org.bouncycastle.crypto.paddings.PaddedBufferedBlockCipher;
import org.bouncycastle.crypto.params.KeyParameter;
import org.bouncycastle.crypto.params.ParametersWithIV;

import java.security.Security;
import java.util.Base64;

public class EncryptionUtil {
    // SM4加密密钥和IV（需要硬件级存储，这里暂时用固定值演示）
    private static final String SM4_KEY = "lrmz_security_key_12345678";
    private static final String SM4_IV = "lrmz_iv_12345678";
    
    static {
        // 注册Bouncy Castle提供者
        Security.addProvider(new BouncyCastleProvider());
    }
    
    /**
     * BCrypt加密
     * @param password 明文密码
     * @return BCrypt加密后的密码
     */
    public static String bcryptEncrypt(String password) {
        // 生成随机盐并加密，BCrypt会自动处理盐的存储
        return BCrypt.hashpw(password, BCrypt.gensalt());
    }
    
    /**
     * BCrypt验证
     * @param password 明文密码
     * @param hashed 加密后的密码
     * @return 是否验证通过
     */
    public static boolean bcryptVerify(String password, String hashed) {
        try {
            return BCrypt.checkpw(password, hashed);
        } catch (Exception e) {
            return false;
        }
    }
    
    /**
     * SM4加密（CBC模式）
     * @param data 待加密数据
     * @return 加密后的Base64字符串
     */
    public static String sm4Encrypt(String data) {
        try {
            // 创建SM4引擎
            PaddedBufferedBlockCipher cipher = new PaddedBufferedBlockCipher(new CBCBlockCipher(new SM4Engine()));
            
            // 设置密钥和IV
            KeyParameter keyParam = new KeyParameter(SM4_KEY.getBytes());
            ParametersWithIV ivParam = new ParametersWithIV(keyParam, SM4_IV.getBytes());
            
            // 初始化加密器
            cipher.init(true, ivParam);
            
            // 加密数据
            byte[] input = data.getBytes();
            byte[] output = new byte[cipher.getOutputSize(input.length)];
            int length = cipher.processBytes(input, 0, input.length, output, 0);
            cipher.doFinal(output, length);
            
            // 返回Base64编码结果
            return Base64.getEncoder().encodeToString(output);
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
    
    /**
     * SM4解密（CBC模式）
     * @param encryptedData 加密后的Base64字符串
     * @return 解密后的明文
     */
    public static String sm4Decrypt(String encryptedData) {
        try {
            // 创建SM4引擎
            PaddedBufferedBlockCipher cipher = new PaddedBufferedBlockCipher(new CBCBlockCipher(new SM4Engine()));
            
            // 设置密钥和IV
            KeyParameter keyParam = new KeyParameter(SM4_KEY.getBytes());
            ParametersWithIV ivParam = new ParametersWithIV(keyParam, SM4_IV.getBytes());
            
            // 初始化解密器
            cipher.init(false, ivParam);
            
            // 解密数据
            byte[] input = Base64.getDecoder().decode(encryptedData);
            byte[] output = new byte[cipher.getOutputSize(input.length)];
            int length = cipher.processBytes(input, 0, input.length, output, 0);
            cipher.doFinal(output, length);
            
            // 返回解密结果
            return new String(output).trim();
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
    
    /**
     * 双重加密：先BCrypt加密，再SM4加密
     * @param password 明文密码
     * @return 双重加密后的密码
     */
    public static String doubleEncrypt(String password) {
        // 先进行BCrypt加密
        String bcryptPassword = bcryptEncrypt(password);
        // 再进行SM4加密
        return sm4Encrypt(bcryptPassword);
    }
    
    /**
     * 双重验证：先SM4解密，再BCrypt验证
     * @param password 明文密码
     * @param encryptedPassword 双重加密后的密码
     * @return 是否验证通过
     */
    public static boolean doubleVerify(String password, String encryptedPassword) {
        // 先进行SM4解密
        String bcryptPassword = sm4Decrypt(encryptedPassword);
        if (bcryptPassword == null) {
            return false;
        }
        // 再进行BCrypt验证
        return bcryptVerify(password, bcryptPassword);
    }
    
    // 测试方法
    public static void main(String[] args) {
        String password = "test123456";
        
        // 测试双重加密
        String encrypted = doubleEncrypt(password);
        System.out.println("加密后：" + encrypted);
        
        // 测试双重验证
        boolean verified = doubleVerify(password, encrypted);
        System.out.println("验证结果：" + verified);
        
        // 测试错误密码验证
        boolean wrongVerified = doubleVerify("wrongpassword", encrypted);
        System.out.println("错误密码验证结果：" + wrongVerified);
    }
}