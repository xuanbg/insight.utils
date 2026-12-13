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
     * Redis中是否存在指定键和字段
     *
     * @param key   键
     * @param field 字段名称
     * @return 是否存在指定键
     */
    public static Boolean hasKey(String key, Object field) {
        if (field == null) {
            throw new BusinessException("field 不能为空");
        }

        return REDIS.opsForHash().hasKey(key, field.toString());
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

        var val = REDIS.opsForHash().get(key, field.toString());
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

        var val = REDIS.opsForHash().get(key, field.toString());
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
    public static Map<String, Object> entries(String key) {
        var raw = REDIS.opsForHash().entries(key);
        var map = new LinkedHashMap<String, Object>(raw.size());

        raw.forEach((k, v) -> map.put(k.toString(), decode(v)));
        return map;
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
        return Json.toBean(entries(key), type);
    }

    /**
     * 从Redis读取指定键下的全部字段名
     *
     * @param key 键
     * @return Keys
     */
    public static List<String> keys(String key) {
        var val = REDIS.opsForHash().keys(key);
        return Json.toList(val, String.class);
    }

    /**
     * 从Redis读取指定键下的全部值
     *
     * @param key 键
     * @return Value
     */
    public static List<Object> values(String key) {
        return REDIS.opsForHash().values(key);
    }

    /**
     * 从Redis读取指定键下的全部值为指定类型的对象集合
     *
     * @param key  键
     * @param type 指定的类型
     * @return Value
     */
    public static <T> List<T> values(String key, Class<T> type) {
        var values = new ArrayList<>(entries(key).values());
        return Json.toList(values, type);
    }

    /**
     * 以Hash方式保存数据到Redis
     *
     * @param key   键
     * @param field 字段名称
     * @param value 值
     */
    public static void put(String key, Object field, Object value) {
        if (field == null) {
            throw new BusinessException("field 不能为空");
        }

        REDIS.opsForHash().put(key, field.toString(), Json.toJson(value));
    }

    /**
     * 以Hash方式保存数据到Redis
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

        REDIS.opsForHash().putAll(key, values);
    }

    /**
     * 为指定的Hash键的值进行自增
     *
     * @param key   键
     * @param field 字段名称
     * @return 自增后的值
     */
    public static Long increment(String key, Object field) {
        return REDIS.opsForHash().increment(key, field.toString(), 1);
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

        REDIS.opsForHash().delete(key, field.toString());
    }

    /**
     * 解码
     *
     * @param value 待解码的值
     * @return 解码后的值
     */
    private static Object decode(Object value) {
        if (value == null) {
            return null;
        }

        var text = value.toString().trim();
        if (text.startsWith("{")) {
            var map = Json.toMap(text);
            return map != null ? map : text;
        }

        if (text.startsWith("[")) {
            var list = Json.toList(text, Object.class);
            return list != null ? list : text;
        }

        return text;
    }
}
