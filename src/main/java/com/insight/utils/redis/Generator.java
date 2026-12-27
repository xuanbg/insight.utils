package com.insight.utils.redis;

import com.insight.utils.Json;
import com.insight.utils.Util;
import com.insight.utils.common.ContextHolder;
import com.insight.utils.pojo.base.BusinessException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.concurrent.ThreadLocalRandom;
import java.util.regex.Pattern;

/**
 * @author duxl
 * @date 2017年8月22日
 * @remark 常用Generator
 */
public final class Generator {
    private static final Logger logger = LoggerFactory.getLogger(Generator.class);
    private static final Pattern CODE_TOKEN = Pattern.compile("#([2-8])(?!\\d)");
    private static final LockHandler LOCK;
    private static final Map<String, Object> SET;

    static {
        LOCK = ContextHolder.getContext().getBean(LockHandler.class);
        var val = StringOps.get("Config:GarbleSet");
        Map<String, Object> set = null;
        if (val != null && !val.isEmpty()) {
            try {
                set = Json.toMap(val);
            } catch (Exception e) {
                logger.warn("Config:GarbleSet 解析失败，将重新生成: {}", e.getMessage());
            }
        }

        if (set == null || set.isEmpty()) {
            List<String> list = new ArrayList<>();
            for (var i = 0; i < 100; i++) {
                list.add(Util.flushLeft(i, 2));
            }

            var random = new Random();
            set = new HashMap<>(128);
            for (var i = 0; i < 100; i++) {
                var index = random.nextInt(100 - i);
                set.put(Util.flushLeft(i, 2), list.get(index));
                list.remove(index);
            }

            StringOps.set("Config:GarbleSet", set);
        }

        SET = set;
    }

    /**
     * 获取指定格式的加密编码
     *
     * @param format 编码格式,日期格式为yyyy-MM-dd的组合,流水号格式为#l,l为加密流水号位数
     * @param group  分组格式
     * @return 编码
     */
    public static String newCode(String format, String group) {
        return newCode(format, group, true);
    }

    /**
     * 获取指定格式的编码
     *
     * @param format    编码格式,日期格式为yyyy-MM-dd的组合,流水号格式为#l,l为流水号位数,前补0
     * @param group     分组格式
     * @param isEncrypt 是否加密流水号
     * @return 编码
     */
    public static String newCode(String format, String group, Boolean isEncrypt) {
        if (Util.isEmpty(group)) {
            throw new BusinessException("分组不能为空！");
        }

        if (Util.isEmpty(format)) {
            throw new BusinessException("编码格式不正确！");
        }

        var matcher = CODE_TOKEN.matcher(format);
        if (!matcher.find()
                || format.indexOf('#') != matcher.start()
                || format.indexOf('#', matcher.end()) >= 0) {
            throw new BusinessException("编码格式不正确！需要有且仅有一个 2-8 位流水号段，例如：#4");
        }

        int len = Integer.parseInt(matcher.group(1));

        format = replace(format);
        group = replace(group);

        var param = new LockParam(group);
        if (!LOCK.tryLock(param)) {
            throw new BusinessException("获取流水号锁失败");
        }

        try {
            long max = (long) Math.pow(10, len);
            long no;
            var key = "CodeGroup:" + group;
            var val = StringOps.get(key);

            if (val == null || val.isEmpty()) {
                no = Boolean.TRUE.equals(isEncrypt)
                        ? ThreadLocalRandom.current().nextLong(max)
                        : 1L;
            } else {
                try {
                    no = Long.parseLong(val) + 1;
                } catch (NumberFormatException e) {
                    logger.warn("流水号值非法，重新从1开始: {}", val);
                    no = 1L;
                }
            }

            if (no >= max) {
                throw new BusinessException("流水号已用尽: " + key);
            }

            StringOps.set(key, no);

            var code = String.format("%0" + len + "d", no);
            if (Boolean.TRUE.equals(isEncrypt)) {
                for (var i = 1; i < len; i++) {
                    code = garble(code);
                }
            }

            return format.replaceFirst(Pattern.quote("#" + len),
                    java.util.regex.Matcher.quoteReplacement(code));
        } finally {
            try {
                LOCK.releaseLock(param);
            } catch (Exception e) {
                logger.error("释放锁失败: {}", e.getMessage());
            }
        }
    }

    /**
     * 字符串混淆
     *
     * @param str 输入字符串
     * @return 混淆后字符串
     */
    private static String garble(String str) {
        var len = str.length();
        var first = len > 2 ? str.substring(0, 1) : "";
        var high = len > 3 ? str.substring(1, len - 2) : "";
        var low = String.valueOf(SET.get(str.substring(len - 2, len)));

        return high + low + first;
    }

    /**
     * 日期替换
     *
     * @param str 原始字符串
     * @return 替换后的字符串
     */
    private static String replace(String str) {
        String[] array = {"yyyy", "yy", "MM", "dd"};
        for (var format : array) {
            var date = getDateTime(format);
            if (date == null || date.isEmpty()) {
                continue;
            }

            str = str.replace(format, date);
        }

        return str;
    }

    /**
     * 获取当前日期时间
     *
     * @param pattern - 日期时间格式
     * @return 指定格式的日期时间
     */
    private static String getDateTime(String pattern) {
        try {
            var formatter = DateTimeFormatter.ofPattern(pattern);
            var datetime = LocalDateTime.now();

            return datetime.format(formatter);
        } catch (Exception ex) {
            logger.error("发生异常: {}", ex.getMessage());
        }

        return null;
    }
}
