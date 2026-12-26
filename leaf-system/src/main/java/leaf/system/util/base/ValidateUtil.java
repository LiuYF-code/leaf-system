package leaf.system.util.base;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.regex.Pattern;

/**
 * 系统-数据验证类
 *
 * @author LiuYF
 */
public class ValidateUtil {
    /**
     * 中国手机号正则
     */
    private static final Pattern PHONE_PATTERN = Pattern.compile("^(1[3-9]\\d{9}$)");

    /**
     * 邮箱正则
     */
    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$");

    /**
     * 是否为 integer 类型
     *
     * @param str 需要验证的字符串
     * @return boolean
     */
    public static boolean isIntegerType(String str) {
        try {
            Integer.parseInt(str);
            return true;
        } catch(NumberFormatException e) {
            return false;
        }
    }

    /**
     * 是否为整数
     *
     * @param str 需要验证的字符串
     * @return boolean
     */
    public static boolean isInteger(String str) {
        return str != null && str.matches("^[0-9]*[0-9][0-9]*$");
    }

    /**
     * 是否为小数
     *
     * @param str 需要验证的字符串
     * @return boolean
     */
    public static boolean isDecimal(String str) {
        return str != null && str.matches("-?\\d+(\\.\\d+)?");
    }

    /**
     * 是否为日期时间字符串
     *
     * @param str 需要验证的字符串
     * @param formatStr 字符串格式
     * @return boolean
     */
    public static boolean isDateTimeStr(String str,String formatStr) {
        if (str == null || str.isEmpty()) {return false;

        }

        SimpleDateFormat simpleDateFormat = new SimpleDateFormat(formatStr);

        try {
            Date date = simpleDateFormat.parse(str);
            return str.equals(simpleDateFormat.format(date));
        } catch (ParseException e) {
            return false;
        }
    }

    /**
     * 是否为手机号
     *
     * @param str 需要验证的字符串
     * @return true为手机号
     */
    public static boolean isPhone(String str){
        if (str != null && str.length() == 11) {
            return PHONE_PATTERN.matcher(str).matches();
        }

        return false;
    }

    /**
     * 是否为邮箱
     *
     * @param str 需要验证的字符串
     * @return true为邮箱
     */
    public static boolean isEmail(String str){
        if (str != null && (!str.isEmpty())) {
            return EMAIL_PATTERN.matcher(str).matches();
        }

        return false;
    }

    /**
     * 是否为身份证号
     * @param str 需要验证的字符串
     * @return true为身份证号
     */
    public static boolean isIDCard(String str) {
        int[] PARITYBIT = {'1', '0', 'X', '9', '8', '7', '6', '5', '4', '3', '2'};
        int[] POWER_LIST = {7, 9, 10, 5, 8, 4, 2, 1, 6, 3, 7, 9, 10, 5, 8, 4, 2};

        // 1. 身份证号码长度
        if (str == null ||  str.length() != 18) {
            return false;
        }

        char[] cs = str.toUpperCase().toCharArray();

        // 2. 校验位数
        int power = 0;

        for (int i = 0; i < cs.length; i++) {
            if (i == cs.length - 1 && cs[i] == 'X')
                break;// 最后一位可以 是X或x
            if (cs[i] < '0' || cs[i] > '9')
                return false;
            if (i < cs.length - 1) {
                power += (cs[i] - '0') * POWER_LIST[i];
            }
        }

        // 3. 校验区位码
        String zoneCode = str.substring(0, 2);
        if (ZoneCode.getByCode(zoneCode) == null) {
            return false;
        }

        // 4. 校验年份
        String year = str.substring(6, 10);
        final int iyear = Integer.parseInt(year);

        if (iyear < 1900 || iyear > Calendar.getInstance().get(Calendar.YEAR))
            return false;//1900年的PASS，超过今年的PASS

        // 5. 校验月份
        String month = str.substring(10, 12);
        final int imonth = Integer.parseInt(month);

        if (imonth < 1 || imonth > 12) {
            return false;
        }

        // 6. 校验天数
        String day = str.substring(12, 14);
        final int iday = Integer.parseInt(day);

        if (iday < 1 || iday > 31)
            return false;

        // 7. 校验"校验码"
        return cs[cs.length - 1] == PARITYBIT[power % 11];
    }

    /**
     * 区码枚举
     */
    @Getter
    @AllArgsConstructor
    public enum ZoneCode {
        BEIJING("11", "北京"),
        TIANJIN("12", "天津"),
        HEBEI("13", "河北"),
        SHANXI("14", "山西"),
        NEIMENGGU("15", "内蒙古"),
        LIAONING("21", "辽宁"),
        JILIN("22", "吉林"),
        HEILONGJIANG("23", "黑龙江"),
        SHANGHAI("31", "上海"),
        JIANGSU("32", "江苏"),
        ZHEJIANG("33", "浙江"),
        ANHUI("34", "安徽"),
        FUJIAN("35", "福建"),
        JIANGXI("36", "江西"),
        SHANDONG("37", "山东"),
        HENAN("41", "河南"),
        HUBEI("42", "湖北"),
        HUNAN("43", "湖南"),
        GUANGDONG("44", "广东"),
        GUANGXI("45", "广西"),
        HAINAN("46", "海南"),
        CHONGQING("50", "重庆"),
        SICHUAN("51", "四川"),
        GUIZHOU("52", "贵州"),
        YUNNAN("53", "云南"),
        XIZANG("54", "西藏"),
        SHAANXI("61", "陕西"),
        GANSU("62", "甘肃"),
        QINGHAI("63", "青海"),
        NINGXIA("64", "宁夏"),
        XINJIANG("65", "新疆"),
        TAIWAN("71", "台湾"),
        HONGKONG("81", "香港"),
        MACAO("82", "澳门"),
        FOREIGN("91", "外国");

        /**
         * 编码
         */
        private final String code;
        /**
         * 描述
         */
        private final String name;

        /**
         * 根据编码获取枚举
         *
         * @param code 编码
         * @return 枚举对象
         */
        public static ZoneCode getByCode(String code) {
            for (ZoneCode value : values()) {
                if (value.getCode().equals(code)) {
                    return value;
                }
            }
            return null;
        }

        /**
         * 判断 code 是否相等
         *
         * @param code 编码
         */
        public boolean eq(Object code) {
            return this.code.equals(String.valueOf(code));
        }
    }
}
