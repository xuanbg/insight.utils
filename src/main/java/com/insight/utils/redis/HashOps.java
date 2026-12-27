package com.insight.utils.redis;

import com.insight.utils.Json;
import com.insight.utils.pojo.base.BusinessException;

import java.util.*;

/**
 * @author 宣炳刚
 * @date 2023/6/16
 * @remark Redis Hash Value Ops
 */
public class HashOps extends KeyOps {

    /**
     * redis中是否存在指定键和字段
     *
     * @param key   键
     * @param field 字段名称
     * @return 是否存在指定键
     */
    public static Boolean hasKey(String key, Object field) {
        if (field == null) {
            throw new BusinessException("field 不能为空");
        }

        return redis().opsForHash().hasKey(key, field.toString());
    }

    /**
     * 读取指定键指定字段的值为字符串
     *
     * @param key   键
     * @param field 字段名称
     * @return Value
     */
    public static String get(String key, Object field) {
        if (field == null) {
            throw new BusinessException("field 不能为空");
        }

        var val = redis().opsForHash().get(key, field.toString());
        return val == null ? null : val.toString();
    }

    /**
     * 读取指定键指定字段的值为指定类型的对象
     *
     * @param key   键
     * @param field 字段名称
     * @param type  指定的类型
     * @return Value
     */
    public static <T> T get(String key, Object field, Class<T> type) {
        if (field == null) {
            throw new BusinessException("field 不能为空");
        }

        var val = redis().opsForHash().get(key, field.toString());
        if (val == null) {
            return null;
        }

        return Json.toBean(val.toString(), type);
    }

    /**
     * 读取指定键的数据为MAP
     *
     * @param key 键
     * @return Value
     */
    public static Map<Object, Object> entries(String key) {
        return redis().opsForHash().entries(key);
    }

    /**
     * 读取指定键的数据为对象
     *
     * @param key  键
     * @param type 指定的类型
     * @param <T>  泛型
     * @return Value
     */
    public static <T> T entries(String key, Class<T> type) {
        var raw = entries(key);
        if (raw == null || raw.isEmpty()) {
            return Json.toBean("{}", type);
        }

        var decoded = new LinkedHashMap<String, Object>(raw.size());
        raw.forEach((k, v) -> decoded.put(String.valueOf(k), decodeHashValue(v)));
        return Json.toBean(decoded, type);
    }

    /**
     * 从redis读取指定键下的全部字段名
     *
     * @param key 键
     * @return Keys
     */
    public static List<String> keys(String key) {
        var val = redis().opsForHash().keys(key);
        return Json.toList(val, String.class);
    }

    /**
     * 从redis读取指定键下的全部值
     *
     * @param key 键
     * @return Value
     */
    public static List<Object> values(String key) {
        return redis().opsForHash().values(key);
    }

    /**
     * 从redis读取指定键下的全部值为指定类型的对象集合
     *
     * @param key  键
     * @param type 指定的类型
     * @return Value
     */
    public static <T> List<T> values(String key, Class<T> type) {
        var raw = redis().opsForHash().values(key);
        if (raw == null || raw.isEmpty()) {
            return new ArrayList<>();
        }

        var list = new ArrayList<T>(raw.size());
        for (var value : raw) {
            if (value == null) {
                continue;
            }
            list.add(value instanceof String s ? Json.toBean(s, type) : Json.toBean(value, type));
        }

        return list;
    }

    /**
     * 以Hash方式保存数据到redis
     *
     * @param key   键
     * @param field 字段名称
     * @param value 值
     */
    public static void put(String key, Object field, Object value) {
        if (field == null) {
            throw new BusinessException("field 不能为空");
        }

        redis().opsForHash().put(key, field.toString(), Json.toJson(value));
    }

    /**
     * 以Hash方式保存数据到redis
     *
     * @param key 键
     * @param obj 对象
     */
    public static void putAll(String key, Object obj) {
        var map = Json.toMap(obj);
        if (map == null || map.isEmpty()) {
            return;
        }

        var values = new HashMap<String, Object>(map.size());
        map.forEach((k, v) -> {
            if (k != null && v != null) {
                values.put(k, Json.toJson(v));
            }
        });

        redis().opsForHash().putAll(key, values);
    }

    /**
     * 删除指定的Hash键
     *
     * @param key   键
     * @param field 字段名称
     */
    public static void delete(String key, Object field) {
        if (field == null) {
            throw new BusinessException("field 不能为空");
        }

        redis().opsForHash().delete(key, field.toString());
    }

    /**
     * 解码Hash值
     *
     * @param value 值
     * @return 解码后的值
     */
    private static Object decodeHashValue(Object value) {
        if (!(value instanceof String s)) {
            return value;
        }

        var text = s.stripLeading();
        if (!text.startsWith("{") && !text.startsWith("[")) {
            return s;
        }

        try {
            var decoded = Json.toBean(s, Object.class);
            return decoded == null ? s : decoded;
        } catch (BusinessException e) {
            return s;
        }
    }
}
