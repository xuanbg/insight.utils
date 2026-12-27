package com.insight.utils;

import org.apache.commons.codec.digest.DigestUtils;
import org.jsoup.Jsoup;
import org.jsoup.safety.Cleaner;
import org.jsoup.safety.Safelist;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.math.BigDecimal;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.*;
import java.util.concurrent.ThreadLocalRandom;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * @author duxl
 * @date 2017年9月14日
 * @remark 基础帮助类
 */
public final class Util {

    /**
     * 清理富文本
     *
     * @param html 富文本
     * @return 清理后的富文本
     */
    public static String cleanRichText(String html) {
        if (isEmpty(html)) {
            return html;
        }

        var cleaner = new Cleaner(Safelist.none());
        return cleaner.clean(Jsoup.parse(html)).text();
    }

    /**
     * 清理富文本
     *
     * @param html 富文本
     * @return 清理后的富文本
     */
    public static String rich2Text(String html) {
        if (isEmpty(html)) {
            return null;
        }

        var doc = Jsoup.parse(html);
        var elements = doc.select("span");
        for (var element : elements) {
            var style = element.attr("style");
            if (style.isEmpty()) {
                continue;
            }

            // 判断是否包含 font-emphasize:dot（忽略大小写和空格）
            if (style.toLowerCase().contains("dot")) {
                element.attr("style", "text-emphasis: dot black; text-emphasis-position: under");
            } else if (style.toLowerCase().contains("underline")) {
                element.attr("style", "text-decoration: underline");
            } else {
                element.unwrap();
            }
        }

        var text = doc.body().html()
                .replaceAll("<h[1-4][^>]*>", "<b>")
                .replaceAll("</h[1-4]>", "</b><br>")
                .replaceAll("<h[5-6][^>]*>", "")
                .replaceAll("</h[5-6]>", "<br>")
                .replaceAll("(?s)<span style=\"\"[^>]*>(.*?)</span>", "$1")
                .replaceAll("(?s)(<p[^>]*>(.*?)</p>)(<br>*)*", "$1<br>")
                .replaceAll("https://img.xkw.com/", "/xkw-img/");

        var safelist = new Safelist();
        // 基础标签：加粗、斜体、下划线、图片、换行、表格等
        safelist.addTags("b", "strong", "i", "em", "u", "strike", "s", "sub", "sup");
        safelist.addTags("img", "br");
        safelist.addTags("table", "tr", "td", "th", "tbody", "caption");
        safelist.addTags("span"); // 必须加上 span（如果数据用 div 包裹，也加上 "div"）

        // 图片属性
        safelist.addAttributes("img", "src", "alt", "width", "height");
        // 表格属性
        safelist.addAttributes("table", "border", "cellpadding", "cellspacing");
        safelist.addAttributes("td", "colspan", "rowspan");
        safelist.addAttributes("th", "colspan", "rowspan");

        safelist.addAttributes(":all", "style");
        return Jsoup.clean(text, safelist).replace("\n", "");
    }

    /**
     * 获取文件字节数
     *
     * @param path 文件路径
     * @return 字节数
     */
    public static Long getFileSize(String path) {
        var file = new File(path);
        return file.length();
    }

    /**
     * 获取文件哈希值
     *
     * @param path 文件路径
     * @return 哈希值
     */
    public static String getFileHash(String path) throws IOException, NoSuchAlgorithmException {
        var md = MessageDigest.getInstance("MD5");

        int length;
        var buffer = new byte[8192];
        try (var fs = new FileInputStream(path)) {
            while ((length = fs.read(buffer)) != -1) {
                md.update(buffer, 0, length);
            }
        }

        var digest = md.digest();
        var builder = new StringBuilder();
        for (var b : digest) {
            builder.append(String.format("%02x", b));
        }

        return builder.toString();
    }

    /**
     * 生成uuid
     *
     * @return uuid
     */
    public static String uuid() {
        return UUID.randomUUID().toString().replace("-", "");
    }

    /**
     * 使用正则提取字符串
     *
     * @param regex  正则表达式
     * @param source 源字符串
     * @param group  分组
     * @return 符合正则的字符串
     */
    public static String getMatcher(String regex, String source, int group) {
        var pattern = Pattern.compile(regex);
        var matcher = pattern.matcher(source);

        return matcher.find() ? matcher.group(group) : null;
    }

    /**
     * 取最小值
     *
     * @param args 整数数组
     * @return 最小值
     */
    public static Integer getMin(Integer... args) {
        return Arrays.stream(args).min(Integer::compare).orElseThrow();
    }

    /**
     * 取最大值
     *
     * @param args 整数数组
     * @return 最大值
     */
    public static Integer getMax(Integer... args) {
        return Arrays.stream(args).max(Integer::compare).orElseThrow();
    }

    /**
     * 数组取最小值
     *
     * @param args 整数数组
     * @return 最小值
     */
    public static Integer getMin(int[] args) {
        return Arrays.stream(args).min().orElseThrow();
    }

    /**
     * 数组取最大值
     *
     * @param args 整数数组
     * @return 最大值
     */
    public static Integer getMax(int[] args) {
        return Arrays.stream(args).max().orElseThrow();
    }

    /**
     * 数值是否为0
     *
     * @param decimal 数值
     * @return 是否为0
     */
    public static boolean isZero(BigDecimal decimal) {
        return decimal == null || BigDecimal.ZERO.compareTo(decimal) == 0;
    }

    /**
     * 数值是否为正数
     *
     * @param decimal 数值
     * @return 是否为正数
     */
    public static boolean isPositive(BigDecimal decimal) {
        return decimal != null && BigDecimal.ZERO.compareTo(decimal) < 0;
    }

    /**
     * 数值是否为负数
     *
     * @param decimal 数值
     * @return 是否为负数
     */
    public static boolean isNegative(BigDecimal decimal) {
        return decimal != null && BigDecimal.ZERO.compareTo(decimal) > 0;
    }

    /**
     * 获取一个0-指定最大值的随机数
     *
     * @param max 最大值
     * @return 随机正整数
     */
    public static int getRandom(int max) {
        if (max < 0) {
            throw new IllegalArgumentException("max 不能小于0");
        }

        return (int) ThreadLocalRandom.current().nextLong((long) max + 1);
    }

    /**
     * 生成一个指定长度的纯数字组成的随机字符串
     *
     * @param length 生成字符串长度(1-8)
     * @return 随机字符串
     */
    public static String randomString(Integer length) {
        if (length == null || length < 1 || length > 8) {
            throw new IllegalArgumentException("length 必须在 1-8 之间");
        }

        int bound = (int) Math.pow(10, length);
        return String.format("%0" + length + "d", ThreadLocalRandom.current().nextInt(bound));
    }

    /**
     * 将对象转换成HashMap
     *
     * @param obj 源对象
     * @return HashMap
     */
    public static Map<String, String> objectToMap(Object obj) throws IllegalAccessException {
        Map<String, String> map = new HashMap<>(32);
        for (var field : obj.getClass().getDeclaredFields()) {
            var fieldName = field.getName();
            field.setAccessible(true);
            var val = field.get(obj);
            if (val == null) {
                continue;
            }

            var typeName = field.getType().getSimpleName();
            var value = "String".equals(typeName) ? (String) val : Json.toJson(val);
            map.put(fieldName, value);
        }

        return map;
    }

    /**
     * 数值金额转换为中文大写金额
     *
     * @param amount 金额(两位小数)
     * @return 中文大写金额
     */
    public static String convertAmountToCn(BigDecimal amount) {
        return convertAmountToCn(amount, 0);
    }

    /**
     * 数字转固定长度字符串,左补零
     *
     * @param num 输入数字
     * @param len 字符串长度
     * @return 转换后的字符串
     */
    public static String flushLeft(int num, int len) {
        var format = "%0" + len + "d";

        return String.format(format, num);
    }

    /**
     * 数值金额转换为中文大写金额
     *
     * @param amount 金额(两位小数)
     * @param type   补整类型,0:到角补整;1:到元补整
     * @return 中文大写金额
     */
    public static String convertAmountToCn(BigDecimal amount, int type) {
        var val = amount.multiply(BigDecimal.valueOf(100)).longValue();

        return convertAmountToCn(val, type);
    }

    /**
     * 数值金额转换为中文大写金额
     *
     * @param amount 金额(分)
     * @return 中文大写金额
     */
    public static String convertAmountToCn(long amount) {
        return convertAmountToCn(amount, 0);
    }

    /**
     * 数值金额转换为中文大写金额
     *
     * @param amount 金额(分)
     * @param type   补整类型,0:到角补整;1:到元补整
     * @return 中文大写金额
     */
    public static String convertAmountToCn(long amount, int type) {
        if (amount == 0) {
            return "零元整";
        }

        if (amount > 99999999999999L || amount < -99999999999999L) {
            return "不支持万亿及更高金额";
        }

        var isNegative = amount < 0;
        var cnAmount = new StringBuilder(isNegative ? "(负)" : "");
        var value = String.valueOf(Math.abs(amount));
        var length = value.length();

        var digital = "零壹贰叁肆伍陆柒捌玖";
        var position = "仟佰拾亿仟佰拾万仟佰拾元角分".substring(14 - length);
        var zeroCount = 0;
        for (var i = 0; i < length; i++) {
            var val = Integer.parseInt(value.substring(i, i + 1));
            var digVal = digital.substring(val, val + 1);
            var posVal = position.substring(i, i + 1);
            if (val > 0) {
                if (zeroCount > 0 && (length - i + 2) % 4 > 0) {
                    cnAmount.append("零");
                }

                zeroCount = 0;
            } else {
                digVal = "";
                var posIsEmpty = (length - i + 1) % 4 > 0 || (zeroCount > 2 && "万".equals(posVal));
                if (posIsEmpty) {
                    posVal = "";
                }

                zeroCount++;
            }

            cnAmount.append(digVal).append(posVal);
        }

        if (zeroCount > type) {
            cnAmount.append("整");
        }

        return cnAmount.toString();
    }

    /**
     * 驼峰转下划线
     *
     * @param str 源字符串
     * @return 转换后字符串
     */
    public static String camelToUnderScore(String str) {
        var compile = Pattern.compile("[A-Z]");
        var matcher = compile.matcher(str);
        var sb = new StringBuilder();
        while (matcher.find()) {
            matcher.appendReplacement(sb, "_" + matcher.group(0).toLowerCase());
        }

        matcher.appendTail(sb);
        return sb.toString();
    }

    /**
     * 下划线转驼峰
     *
     * @param str 源字符串
     * @return 转换后字符串
     */
    public static String underScoreToCamel(String str) {
        str = str.toLowerCase();
        var compile = Pattern.compile("_[a-z]");
        var matcher = compile.matcher(str);
        var sb = new StringBuilder();
        while (matcher.find()) {
            matcher.appendReplacement(sb, matcher.group(0).toUpperCase().replace("_", ""));
        }

        matcher.appendTail(sb);
        return sb.toString();
    }

    /**
     * 16进制表示的字符串转换为字节数组
     *
     * @param hexString 16进制表示的字符串
     * @return byte[] 字节数组
     */
    public static byte[] hexStringToByteArray(String hexString) {
        var len = hexString.length();
        var bytes = new byte[len / 2];
        for (var i = 0; i < len; i += 2) {
            // 两位一组，表示一个字节,把这样表示的16进制字符串，还原成一个字节
            bytes[i / 2] = (byte) ((Character.digit(hexString.charAt(i), 16) << 4) + Character
                    .digit(hexString.charAt(i + 1), 16));
        }

        return bytes;
    }

    /**
     * byte[]数组转换为16进制的字符串
     *
     * @param data 要转换的字节数组
     * @return 转换后的结果
     */
    public static String byteArrayToHexString(byte[] data) {
        var sb = new StringBuilder(data.length * 2);
        for (var b : data) {
            var v = b & 0xff;
            if (v < 16) {
                sb.append('0');
            }
            sb.append(Integer.toHexString(v));
        }

        return sb.toString().toUpperCase(Locale.getDefault());
    }

    /**
     * 获取字符串中指定字符的个数
     *
     * @param str 指定字符串
     * @param c   指定字符
     * @return 字符个数
     */
    public static int getCharCount(String str, char c) {
        var count = 0;
        for (var i = 0; i < str.length(); i++) {
            if (str.charAt(i) == c) {
                count++;
            }
        }
        return count;
    }

    /**
     * 逗号分割字符串转整型集合
     *
     * @param str 逗号分割字符串
     * @return 整型集合
     */
    public static List<Integer> toIntList(String str) {
        if (isEmpty(str)) {
            return new ArrayList<>();
        }

        return Arrays.stream(str.split(","))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .map(Integer::parseInt)
                .collect(Collectors.toList());
    }

    /**
     * 逗号分割字符串转长整型集合
     *
     * @param str 逗号分割字符串
     * @return 长整型集合
     */
    public static List<Long> toLongList(String str) {
        if (isEmpty(str)) {
            return new ArrayList<>();
        }

        return Arrays.stream(str.split(","))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .map(Long::parseLong)
                .collect(Collectors.toList());
    }

    /**
     * 逗号分割字符串转字符串集合
     *
     * @param str 逗号分割字符串
     * @return 字符串集合
     */
    public static List<String> toStringList(String str) {
        return toStringList(str, ",");
    }

    /**
     * 字符串转字符串集合
     *
     * @param str 分割字符
     * @return 字符串集合
     */
    public static List<String> toStringList(String str, String regex) {
        if (str == null) {
            return new ArrayList<>();
        }

        var list = str.split(regex);
        return Arrays.asList(list);
    }

    /**
     * 分割list
     *
     * @param source 原list
     * @param n      每个list size
     * @param <T>    类型
     * @return List<List>
     */
    public static <T> List<List<T>> splitList(List<T> source, Integer n) {
        if (source == null) {
            return null;
        }

        if (n == null || n <= 0) {
            throw new IllegalArgumentException("n 必须大于 0");
        }

        List<List<T>> result = new ArrayList<>();
        for (int i = 0; i < source.size(); i += n) {
            result.add(new ArrayList<>(source.subList(i, Math.min(i + n, source.size()))));
        }

        return result;
    }

    /**
     * 集合是否完全相同
     *
     * @param list1 集合1
     * @param list2 集合2
     * @param <T>   类型
     * @return 集合是否完全相同
     */
    public static <T> boolean isDuplicate(List<T> list1, List<T> list2) {
        // 检查引用是否相同
        if (list1 == list2) {
            return true;
        }

        // 检查是否为null
        if (list1 == null || list2 == null) {
            return false;
        }

        // 使用equals方法比较
        return list1.equals(list2);
    }

    /**
     * 比较两个集合是否相同
     *
     * @param list1 集合1
     * @param list2 集合2
     * @param <T>   类型
     * @return 集合是否不同
     */
    public static <T> boolean equalIgnoreOrder(List<T> list1, List<T> list2) {
        if (list1 == list2) {
            return true;
        }

        if (list1 == null || list2 == null || list1.size() != list2.size()) {
            return false;
        }

        Map<T, Long> counts = new HashMap<>();
        list1.forEach(e -> counts.merge(e, 1L, Long::sum));
        list2.forEach(e -> counts.merge(e, -1L, Long::sum));

        return counts.values().stream().allMatch(v -> v == 0);
    }

    /**
     * 将一个fix字符串转换成map
     *
     * @param content 字符串，比如x1=a&x2=b
     * @param s1      词组分隔符
     * @return map
     */
    public static Map<String, String> fix(String content, String s1) {
        var map = new HashMap<String, String>(16);
        if (isEmpty(content) || isEmpty(s1)) {
            return map;
        }

        for (var a : content.split(Pattern.quote(s1), -1)) {
            var index = a.indexOf('=');
            if (index < 0) {
                continue;
            }

            map.put(a.substring(0, index), a.substring(index + 1));
        }

        return map;
    }

    /**
     * 字符串是否不为空
     *
     * @param str 字符串
     * @return 是否为空
     */
    public static boolean isNotEmpty(String str) {
        return str != null && !str.isEmpty();
    }

    /**
     * 字符串是否为空
     *
     * @param str 字符串
     * @return 是否为空
     */
    public static boolean isEmpty(String str) {
        return str == null || str.isEmpty();
    }

    /**
     * 集合是否不为空
     *
     * @param list 集合
     * @return 是否不为空
     */
    public static <T> boolean isNotEmpty(List<T> list) {
        return list != null && !list.isEmpty() && list.stream().anyMatch(Objects::nonNull);
    }

    /**
     * 集合是否为空
     *
     * @param list 集合
     * @return 是否为空
     */
    public static <T> boolean isEmpty(List<T> list) {
        return list == null || list.isEmpty() || list.stream().allMatch(Objects::isNull);
    }

    /**
     * 集合是否有空值
     *
     * @param list 集合
     * @return 是否有空值
     */
    public static <T> boolean hasAnyEmpty(List<T> list) {
        return list == null || list.isEmpty() || list.stream().anyMatch(Objects::isNull);
    }

    /**
     * 生成Map
     *
     * @param key   键
     * @param value 值
     * @return Map
     */
    public static Map<String, Object> generateMap(String key, Object value) {
        Map<String, Object> map = new HashMap<>(16);
        map.put(key, value);

        return map;
    }

    /**
     * md5 加密
     *
     * @param key 字符串
     * @return 密文
     */
    public static String md5(String key) {
        return isEmpty(key) ? "-" : DigestUtils.md5Hex(key);
    }

    /**
     * sha 散列
     *
     * @param key 字符串
     * @return hash散列
     */
    public static String sha(String key) {
        return DigestUtils.sha256Hex(key);
    }

    /**
     * sha 散列
     *
     * @param key 字符串
     * @return hash散列
     */
    public static String sha1(String key) {
        return DigestUtils.sha1Hex(key);
    }
}
