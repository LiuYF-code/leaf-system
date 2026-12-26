package leaf.system.util.base;

import org.apache.commons.lang3.StringUtils;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 系统-String工具类
 *
 * @author LiuYF
 */
public class StringUtil {
    /**
     * a~z A~Z 0~9
     */
    public static String CHAR = "abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYS1234567890";

    /**
     * 截取字符串
     *
     * @param str 字符串
     * @param open 开始
     * @param close 结束
     * @return 结果
     */
    public static String substring(String str, String open, String close) {
        if (StringUtils.isAnyBlank(str, open, close)) {
            return null;
        }

        int start = str.indexOf(open);
        if (start != -1) {
            int end = str.indexOf(close, start + open.length());
            if (end != -1) {
                return str.substring(start + open.length(), end);
            }
        }

        return null;
    }

    /**
     * 驼峰转下划线
     *
     * @param str 目标字符串
     * @return 转换后的字符串
     */
    public static String humpToUnderline(String str) {
        String regex = "([A-Z])";
        Matcher matcher = Pattern.compile(regex).matcher(str);
        while (matcher.find()) {
            String target = matcher.group();
            str = str.replaceAll(target, "_"+target.toLowerCase());
        }
        return str;
    }

    /**
     * 下划线转驼峰
     *
     * @param str 目标字符串
     * @return 转换后的字符串
     */
    public static String underlineToHump(String str) {
        String regex = "_(.)";
        Matcher matcher = Pattern.compile(regex).matcher(str);
        while (matcher.find()) {
            String target = matcher.group(1);
            str = str.replaceAll("_"+target, target.toUpperCase());
        }
        return str;
    }

    /**
     * 遮掩字符串
     *
     * @param str 待遮掩的字符串
     * @param start 开始位置
     * @param end 结束位置
     * @param maskChar 遮掩字符
     * @return 遮掩后的字符串
     */
    public static String mask(String str, int start, int end, char maskChar) {
        if (str == null || str.isEmpty()) {
            return str;
        }
        char[] chars = str.toCharArray();
        for (int i = start; i < end && i < chars.length; i++) {
            chars[i] = maskChar;
        }
        return new String(chars);
    }

    /**
     * 解析算式，并计算算式结果
     *
     * @param str 算式的字符串
     * @return 算式结果
     */
    public static BigDecimal eval(String str) {
        // 递归头
        if (StringUtils.isBlank(str)) {
            return BigDecimal.ZERO;
        }
        if (ValidateUtil.isDecimal(str)) {
            return new BigDecimal(str);
        }
        str = str.replaceAll(" ", ""); // 去除空格
        // 递归体
        if (str.contains(")")) {
            // 最后一个左括号
            int lIndex = str.lastIndexOf("(");
            // 对于的右括号
            int rIndex = str.indexOf(")", lIndex);
            return eval(str.substring(0, lIndex) + eval(str.substring(lIndex + 1, rIndex)) + str.substring(rIndex + 1));
        }
        if (str.contains("+")) {
            int index = str.lastIndexOf("+");
            return eval(str.substring(0, index)).add(eval(str.substring(index + 1)));
        }
        if (str.contains("-")) {
            int index = str.lastIndexOf("-");
            return eval(str.substring(0, index)).subtract(eval(str.substring(index + 1)));
        }
        if (str.contains("*")) {
            int index = str.lastIndexOf("*");
            return eval(str.substring(0, index)).multiply(eval(str.substring(index + 1)));
        }
        if (str.contains("/")) {
            int index = str.lastIndexOf("/");
            return eval(str.substring(0, index)).divide(eval(str.substring(index + 1)), RoundingMode.HALF_UP);
        }
        // 出错
        return null;
    }
}
