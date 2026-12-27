package com.insight.utils.redis;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.data.redis.core.types.Expiration;
import org.springframework.stereotype.Component;

import java.util.Collections;

import static com.insight.utils.redis.KeyOps.redis;

/**
 * @author duxl
 * @date 2017/11/17
 * @remark redis分布式锁
 */
@Component
public class LockHandler {
    private final Logger logger = LoggerFactory.getLogger(LockHandler.class);

    /**
     * 单个业务持有锁的时间30s,防止死锁
     */
    private static final int LOCK_EXPIRE = 30 * 1000;
    /**
     * 默认100ms尝试一次
     */
    private static final int LOCK_TRY_INTERVAL = 100;
    /**
     * 默认尝试3s
     */
    private static final int LOCK_TRY_TIMEOUT = 3 * 1000;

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
        if (param == null || param.getKey() == null || param.getKey().isEmpty()) {
            return false;
        }

        if (timeout < 0 || tryInterval <= 0 || expire <= 0) {
            throw new IllegalArgumentException("锁超时时间、重试间隔和过期时间必须合法");
        }

        var key = "Lock:" + param.getKey();
        var value = param.getValue();
        if (value == null || value.isEmpty()) {
            return false;
        }

        var deadline = System.currentTimeMillis() + timeout;
        try {
            while (true) {
                var ok = redis().opsForValue().setIfAbsent(key, value, Expiration.milliseconds(expire));
                if (ok != null && ok) {
                    return true;
                }

                if (System.currentTimeMillis() >= deadline) {
                    return false;
                }

                Thread.sleep(tryInterval);
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return false;
        } catch (Exception e) {
            logger.error(e.getMessage());
            return false;
        }
    }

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
     * 释放锁
     */
    public void releaseLock(LockParam param) {
        if (param == null || param.getKey() == null || param.getKey().isEmpty()) {
            return;
        }

        if (param.getValue() == null || param.getValue().isEmpty()) {
            return;
        }

        String key = "Lock:" + param.getKey();
        redis().execute(UNLOCK, Collections.singletonList(key), param.getValue());
    }

    /**
     * 释放锁
     */
    private static final DefaultRedisScript<Long> UNLOCK = new DefaultRedisScript<>(
            "if redis.call('get', KEYS[1]) == ARGV[1] then return redis.call('del', KEYS[1]) else return 0 end",
            Long.class);
}
