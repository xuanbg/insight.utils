package com.insight.utils.redis;

import com.insight.utils.Json;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.data.redis.core.types.Expiration;

import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * @author 宣炳刚
 * @date 2023/6/16
 * @remark Redis String Value Ops
 */
public final class StringOps extends KeyOps {
    private static final DefaultRedisScript<Long> INCR_SCRIPT = new DefaultRedisScript<>(
            "local c = redis.call('incr', KEYS[1]);" +
                    "if c == 1 or redis.call('ttl', KEYS[1]) < 0 then" +
                    "  redis.call('expire', KEYS[1], ARGV[1]);" +
                    "end;" +
                    "return c", Long.class);

    /**
     * 从Redis读取指定键的值
     *
     * @param key 键
     * @return Value
     */
    public static String get(String key) {
        return redis().opsForValue().get(key);
    }

    /**
     * 从Redis读取指定键的值
     *
     * @param key  键
     * @param type 指定的类型
     * @return Value
     */
    public static <T> T get(String key, Class<T> type) {
        var val = redis().opsForValue().get(key);
        if (val == null) {
            return null;
        }

        if (type == String.class) {
            return type.cast(val);
        }

        return Json.toBean(val, type);
    }

    /**
     * 以键值对方式保存数据到Redis
     *
     * @param key   键
     * @param value 值
     */
    public static void set(String key, Object value) {
        set(key, value, null);
    }

    /**
     * 以键值对方式保存数据到Redis
     *
     * @param key   键
     * @param value 值
     * @param time  过期时间(秒),为空、0或负数不设置过期时间
     */
    public static void set(String key, Object value, Long time) {
        set(key, value, time, TimeUnit.SECONDS);
    }

    /**
     * 以键值对方式保存数据到Redis
     *
     * @param key   键
     * @param value 值
     * @param time  时间长度,为空、0或负数不设置过期时间
     * @param unit  时间单位
     */
    public static void set(String key, Object value, Long time, TimeUnit unit) {
        var json = Json.toJson(value);
        if (time == null || time <= 0) {
            redis().opsForValue().set(key, json);
        } else {
            redis().opsForValue().set(key, json, Expiration.from(time, unit));
        }
    }

    /**
     * 如果Key不存在,保存数据到Redis
     *
     * @param key   键
     * @param value 值
     * @return 是否保存
     */
    public static Boolean setIfAbsent(String key, Object value) {
        return setIfAbsent(key, value, null);
    }

    /**
     * 如果Key不存在, 保存数据到Redis
     *
     * @param key     键
     * @param value   值
     * @param timeout 超时时间
     * @return 是否保存
     */
    public static Boolean setIfAbsent(String key, Object value, Integer timeout) {
        return setIfAbsent(key, value, timeout, TimeUnit.SECONDS);
    }

    /**
     * 如果Key不存在,保存数据到Redis
     *
     * @param key     键
     * @param value   值
     * @param timeout 超时时间
     * @param unit    时间单位
     * @return 是否保存
     */
    public static Boolean setIfAbsent(String key, Object value, Integer timeout, TimeUnit unit) {
        var json = Json.toJson(value);
        if (timeout == null || timeout <= 0) {
            var absent = redis().opsForValue().setIfAbsent(key, json);
            return absent != null && absent;
        }

        var absent = redis().opsForValue().setIfAbsent(key, json, Expiration.from(timeout, unit));
        return absent != null && absent;
    }

    /**
     * 如果Key存在, 保存数据到Redis
     *
     * @param key   键
     * @param value 值
     * @return 是否保存
     */
    public static Boolean setIfPresent(String key, Object value) {
        return setIfPresent(key, value, null);
    }

    /**
     * 如果Key存在, 保存数据到Redis
     *
     * @param key     键
     * @param value   值
     * @param timeout 超时时间
     * @return 是否保存
     */
    public static Boolean setIfPresent(String key, Object value, Integer timeout) {
        return setIfPresent(key, value, timeout, TimeUnit.SECONDS);
    }

    /**
     * 如果Key存在, 保存数据到Redis
     *
     * @param key     键
     * @param value   值
     * @param timeout 超时时间
     * @param unit    时间单位
     * @return 是否保存
     */
    public static Boolean setIfPresent(String key, Object value, Integer timeout, TimeUnit unit) {
        var json = Json.toJson(value);
        if (timeout == null || timeout <= 0) {
            var present = redis().opsForValue().setIfPresent(key, json);
            return present != null && present;
        }

        var absent = redis().opsForValue().setIfPresent(key, json, Expiration.from(timeout, unit));
        return absent != null && absent;
    }

    /**
     * 对Key的值进行自增操作
     *
     * @param key 键
     * @return 自增后的值
     */
    public static Long increment(String key) {
        return redis().opsForValue().increment(key);
    }

    /**
     * 对Key的值进行自增操作，并设置过期时间
     *
     * @param key 键
     * @param ttl 过期时间(秒)，小于等于0时不设置过期时间
     * @return 自增后的值
     */
    public static Long increment(String key, long ttl) {
        if (ttl <= 0) {
            return redis().opsForValue().increment(key);
        }

        return redis().execute(INCR_SCRIPT, List.of(key), ttl);
    }
}
