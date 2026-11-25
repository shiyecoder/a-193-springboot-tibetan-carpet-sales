package com.carpet.util;

import java.text.SimpleDateFormat;
import java.util.Date;

/**
 * 日期工具类 - 统一处理系统中所有的时间格式化
 */
public class DateUtils {

    /** 默认日期时间格式 */
    public static final String DEFAULT_PATTERN = "yyyy-MM-dd HH:mm:ss";
    /** 日期格式 */
    public static final String DATE_PATTERN = "yyyy-MM-dd";
    /** 时间格式 */
    public static final String TIME_PATTERN = "HH:mm:ss";
    /** 订单编号用日期格式 */
    public static final String ORDER_PATTERN = "yyyyMMddHHmmss";

    /**
     * 格式化日期为默认格式字符串
     */
    public static String format(Date date) {
        if (date == null) return "";
        return new SimpleDateFormat(DEFAULT_PATTERN).format(date);
    }

    /**
     * 按指定格式格式化日期
     */
    public static String format(Date date, String pattern) {
        if (date == null) return "";
        return new SimpleDateFormat(pattern).format(date);
    }

    /**
     * 生成订单编号（时间戳+随机数）
     */
    public static String generateOrderNo() {
        String dateStr = new SimpleDateFormat(ORDER_PATTERN).format(new Date());
        String random = String.valueOf((int) (Math.random() * 9000 + 1000));
        return "ORD" + dateStr + random;
    }
}
