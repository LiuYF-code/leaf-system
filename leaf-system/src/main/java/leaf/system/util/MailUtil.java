package leaf.system.util;

import com.sun.mail.util.MailSSLSocketFactory;
import leaf.system.core.SysLog;

import javax.mail.*;
import javax.mail.internet.InternetAddress;
import javax.mail.internet.MimeMessage;
import java.security.GeneralSecurityException;
import java.util.Properties;

/**
 * 系统-邮箱操作类
 * 依赖 mail-x.x.x.jar activation-1.1.1.jar
 *
 * @author LiuYF
 */
public class MailUtil {
    private static String FROM_EMAIL;
    private static Session SESSION;

    /**
     * 配置Mail
     *
     * @param host 指定发送邮件的主机
     * @param port 端口号
     * @param fromEmail 发件人电子邮箱
     * @param password 密码
     */
    public static void config(String host,String port,String fromEmail,String password) {
        FROM_EMAIL = fromEmail;
        // 获取系统属性
        Properties properties = System.getProperties();
        // 设置邮件服务器
        properties.setProperty("mail.smtp.host", host);
        // 端口
        properties.setProperty("mail.smtp.port", port);
//        properties.put("mail.smtp.socketFactory.class", "javax.net.ssl.SSLSocketFactory");
        // 指定协议
        properties.put("mail.smtp.ssl.protocols", "TLSv1.2");
        // 设置SSL加密
        MailSSLSocketFactory sf = null;

        try {
            sf = new MailSSLSocketFactory();
        } catch(GeneralSecurityException e) {
            SysLog.error("【系统-邮箱】 设置SSL加密失败\n{}", SysLog.getException(e));
        }

        sf.setTrustAllHosts(true);
        properties.put("mail.smtp.ssl.enable", "true");
        properties.put("mail.smtp.ssl.socketFactory", sf);
        properties.put("mail.smtp.auth", "true");
        // 获取默认session对象
        SESSION = Session.getDefaultInstance(properties,new Authenticator(){
            public PasswordAuthentication getPasswordAuthentication() {
                return new PasswordAuthentication(fromEmail, password);//发件人邮件用户名、授权码
            }
        });
    }

    /**
     * 发送邮件
     *
     * @param toEmail 接收人的邮箱
     * @param title 头部消息
     * @param content 消息体
     * @return true发送成功
     */
    public static boolean sendEmail(String toEmail, String title, String content) {
        try{
            // 创建默认的 MimeMessage 对象
            MimeMessage message = new MimeMessage(SESSION);
            // setFrom: 头部头字段
            message.setFrom(new InternetAddress(FROM_EMAIL));
            // Set To:头部头字段
            message.addRecipient(Message.RecipientType.TO, new InternetAddress(toEmail));
            //Set Subject: 头部头字段
            message.setSubject(title);
            // 设置消息体
            message.setText(content);
            // 发送消息
            Transport.send(message);
            return true;
        } catch(MessagingException e) {
            SysLog.error("【系统-邮箱】 发送邮箱失败\n{}", SysLog.getException(e));
            return false;
        }
    }
}
