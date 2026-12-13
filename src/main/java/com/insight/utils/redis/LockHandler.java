package com.insight.utils.redis;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.data.redis.core.types.Expiration;
import org.springframework.stereotype.Component;

import java.util.Collections;

import static com.insight.utils.redis.KeyOps.REDIS;

/**
 * @author duxl
 * @date 2017/11/17
 * @remark redis分布式锁
 */
@Component
public class LockHandler {
    private static final Logger logger = LoggerFactory.getLogger(LockHandler.class);

    /**
     * 单个业务持有锁的时间30s,防止死锁
     */
    private final static int LOCK_EXPIRE = 30 * 1000;
    /**
     * 默认100ms尝试一次
     */
    private final static int LOCK_TRY_INTERVAL = 100;
    /**
     * 默认尝试3s
     */
    private final static int LOCK_TRY_TIMEOUT = 3 * 1000;

    /**
     * 尝试获取全局锁
     *
     * @param param 锁的名称
     * @return true 获取成功，false获取失败
     */
    public boolean tryLock(LockParam param) {
        return getLock(param, LOCK_TRY_TIMEOUT, LOCK_TRY_INTERVAL, LOCK_EXPIRE);
    }

    /**
     * 尝试获取全局锁
     *
     * @param param   锁的名称
     * @param timeout 获取超时时间 单位ms
     * @return true 获取成功，false获取失败
     */
    public boolean tryLock(LockParam param, int timeout) {
        return getLock(param, timeout, LOCK_TRY_INTERVAL, LOCK_EXPIRE);
    }

    /**
     * 尝试获取全局锁
     *
     * @param param       锁的名称
     * @param timeout     获取锁的超时时间
     * @param tryInterval 多少毫秒尝试获取一次
     * @return true 获取成功，false获取失败
     */
    public boolean tryLock(LockParam param, int timeout, int tryInterval) {
        return getLock(param, timeout, tryInterval, LOCK_EXPIRE);
    }

    /**
     * 尝试获取全局锁
     *
     * @param param           锁的名称
     * @param timeout         获取锁的超时时间
     * @param tryInterval     多少毫秒尝试获取一次
     * @param paramExpireTime 锁的过期
     * @return true 获取成功，false获取失败
     */
    public boolean tryLock(LockParam param, int timeout, int tryInterval, int paramExpireTime) {
        return getLock(param, timeout, tryInterval, paramExpireTime);
    }

    /**
     * 操作redis获取全局锁
     *
     * @param param       锁的名称
     * @param timeout     超时时间(毫秒)
     * @param tryInterval 多少ms尝试一次
     * @param expire      锁过期时间(毫秒)
     * @return true 获取成功，false获取失败
     */
    private boolean getLock(LockParam param, int timeout, int tryInterval, int expire) {
        var key = "Lock:" + param.getKey();
        var value = param.getValue();
        if (value == null || value.isEmpty()) {
            return false;
        }

        var deadline = System.currentTimeMillis() + timeout;
        try {
            while (true) {
                var expired = Expiration.milliseconds(expire);
                var ok = REDIS.opsForValue().set(key, value, spec -> spec.ifAbsent().expiration(expired));
                if (ok != null && ok) {
                    return true;
                }

                if (System.currentTimeMillis() >= deadline) {
                    return false;
                }

                Thread.sleep(tryInterval);
            }
        } catch (Exception e) {
            logger.error(e.getMessage());
            return false;
        }
    }

    /**
     * 释放锁
     */
    public void releaseLock(LockParam param) {
        String key = "Lock:" + param.getKey();
        REDIS.execute(UNLOCK, Collections.singletonList(key), param.getValue());
    }

    /**
     * 释放锁
     */
    private static final DefaultRedisScript<Long> UNLOCK = new DefaultRedisScript<>(
            "if redis.call('get', KEYS[1]) == ARGV[1] then return redis.call('del', KEYS[1]) else return 0 end",
            Long.class);
}
