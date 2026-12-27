package com.insight.utils.redis;

import com.insight.utils.common.ContextHolder;
import com.insight.utils.pojo.base.BusinessException;
import org.springframework.context.ApplicationContext;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.data.redis.core.types.Expiration;

import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * @author 宣炳刚
 * @date 2023/6/16
 * @remark Redis Key Ops
 */
public class KeyOps {
    private static volatile StringRedisTemplate redis;
    private static volatile ApplicationContext redisContext;

    protected static StringRedisTemplate redis() {
        var context = ContextHolder.getContext();
        if (context == null) {
            throw new BusinessException("Spring ApplicationContext 尚未初始化");
        }

        var current = redis;
        if (current != null && redisContext == context) {
            return current;
        }

        synchronized (KeyOps.class) {
            context = ContextHolder.getContext();
            if (context == null) {
                throw new BusinessException("Spring ApplicationContext 尚未初始化");
            }

            if (redis != null && redisContext == context) {
                return redis;
            }

            current = context.getBean(StringRedisTemplate.class);
            redis = current;
            redisContext = context;
            return current;
        }
    }

    /**
     * Redis中是否存在指定键
     *
     * @param key 键
     * @return 是否存在指定键
     */
    public static Boolean hasKey(String key) {
        return redis().hasKey(key);
    }

    /**
     * 从Redis删除指定键
     *
     * @param key 键
     */
    public static void delete(String key) {
        redis().delete(key);
    }

    /**
     * 获取Key过期时间
     *
     * @param key 键
     * @return 过期时间
     */
    public static long getExpire(String key) {
        var expire = redis().getExpire(key);
        return expire == null ? -2L : expire;
    }

    /**
     * 设置Key过期时间
     *
     * @param key  键
     * @param time 时间长度
     * @param unit 时间单位
     */
    public static void setExpire(String key, long time, TimeUnit unit) {
        if (time <= 0) {
            delete(key);
        } else {
            redis().expire(key, Expiration.from(time, unit));
        }
    }

    /**
     * 修改过期时间
     *
     * @param key  键
     * @param time 要改变的秒数
     */
    public static void changeExpire(String key, long time) {
        var expire = getExpire(key);
        if (expire < 0) {
            return;
        }

        if (expire + time <= 0) {
            delete(key);
        } else {
            setExpire(key, expire + time, TimeUnit.SECONDS);
        }
    }

    /**
     * 执行Redis脚本
     *
     * @param script 脚本
     * @param keys   键
     * @param args   参数
     * @return 脚本执行结果
     */
    public static <T> T execute(DefaultRedisScript<T> script, List<String> keys, Object... args) {
        return redis().execute(script, keys, args);
    }
}
