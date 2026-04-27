package com.swpu.myopia_management.redis;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.convert.Convert;
import com.swpu.myopia_management.redis.key.KeyPrefix;
import com.swpu.myopia_management.redis.key.VoucherPrefix;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.serializer.SerializationException;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * RedisService
 * 封装 Redis 操作的服务类
 *
 * @author russell
 * @date 2026/1/29
 */
@Service
@Slf4j
public class RedisService {

    @Resource
    private RedisTemplate<String, Object> redisTemplate;

    public Long incr(KeyPrefix prefix, String key) {
        String realKey = prefix.getPrefix() + key;
        Long count = redisTemplate.opsForValue().increment(realKey);
        int expireSeconds = prefix.getExpireSeconds();
        if (expireSeconds > 0) {
            redisTemplate.expire(realKey, expireSeconds, TimeUnit.SECONDS);
        }
        return count;
    }

    public Long decr(KeyPrefix prefix, String key) {
        String realKey = prefix.getPrefix() + key;
        Long count = redisTemplate.opsForValue().decrement(realKey);
        int expireSeconds = prefix.getExpireSeconds();
        if (expireSeconds > 0) {
            redisTemplate.expire(realKey, expireSeconds, TimeUnit.SECONDS);
        }
        return count;
    }

    /**
     * 向set集合中添加元素
     */
    public <T> void sAdd(KeyPrefix prefix, String key, T value) {
        String realKey = prefix.getPrefix() + key;
        redisTemplate.opsForSet().add(realKey, value);
        int expireSeconds = prefix.getExpireSeconds();
        if (expireSeconds > 0) {
            redisTemplate.expire(realKey, expireSeconds, TimeUnit.SECONDS);
        }
    }

    /**
     * 获取set集合中的元素
     */
    public <T> Set<T> sMembers(KeyPrefix prefix, String key, Class<T> clazz) {
        String realKey = prefix.getPrefix() + key;
        Set<Object> set = redisTemplate.opsForSet().members(realKey);
        return set.stream().map(clazz::cast).collect(Collectors.toSet());
    }

    /**
     * 从set集合中移除元素
     */
    public <T> void sRemove(KeyPrefix prefix, String key, T value) {
        String realKey = prefix.getPrefix() + key;
        redisTemplate.opsForSet().remove(realKey, value);
    }

    public <T> void set(KeyPrefix prefix, String key, T value) {
        // 拼接key前缀
        String realKey = prefix.getPrefix() + key;
        // 根据是否设置过期时间调用不同方法
        int expireSeconds = prefix.getExpireSeconds();
        if (expireSeconds > 0) {
            redisTemplate.opsForValue().set(realKey, value, expireSeconds, TimeUnit.SECONDS);
        } else {
            redisTemplate.opsForValue().set(realKey, value);
        }
    }

    public <T> void setList(KeyPrefix prefix, String key, List<T> value) {
        // 拼接key前缀
        String realKey = prefix.getPrefix() + key;
        // 根据是否设置过期时间调用不同方法
        int expireSeconds = prefix.getExpireSeconds();
        if (expireSeconds > 0) {
            redisTemplate.opsForValue().set(realKey, value, expireSeconds, TimeUnit.SECONDS);
        } else {
            redisTemplate.opsForValue().set(realKey, value);
        }
    }

    @SuppressWarnings("unchecked")
    public <T> T get(KeyPrefix prefix, String key, Class<T> clazz) {
        try {
            // 拼接 key 前缀
            String realKey = prefix.getPrefix() + key;
            // 从 Redis 中获取值
            Object value = redisTemplate.opsForValue().get(realKey);
            if (value == null) {
                return null;
            }
            if (clazz.isInstance(value)) {
                return clazz.cast(value);
            }
            // 对于基本类型和包装类型，使用 Convert 进行转换
            if (clazz == Long.class || clazz == long.class) {
                return (T) Convert.toLong(value);
            }
            if (clazz == Integer.class || clazz == int.class) {
                return (T) Convert.toInt(value);
            }
            if (clazz == String.class) {
                return (T) Convert.toStr(value);
            }
            if (clazz == Boolean.class || clazz == boolean.class) {
                return (T) Convert.toBool(value);
            }
            // 对于复杂对象，使用 BeanUtil 转换
            return BeanUtil.toBean(value, clazz);
        } catch (SerializationException e) {
            // 记录序列化异常，删除损坏的缓存，返回 null 让调用方查数据库
            log.warn("Redis 反序列化失败，将删除损坏的缓存：key={}, clazz={}", 
                    prefix.getPrefix() + key, clazz.getSimpleName(), e);
            delete(prefix, key);
            return null;
        } catch (Exception e) {
            // 其他异常也返回 null
            log.error("Redis 获取数据失败：key={}", prefix.getPrefix() + key, e);
            return null;
        }
    }

    public <T> List<T> getList(KeyPrefix prefix, String key, Class<T> clazz) {
        try {
            String realKey = prefix.getPrefix() + key;
            Object value = redisTemplate.opsForValue().get(realKey);
            // 防止返回空集合，引发歧义
            if (value == null) {
                return null;
            }
            return Convert.toList(clazz, value);
        } catch (SerializationException e) {
            log.warn("Redis 反序列化失败，将删除损坏的缓存：key={}, clazz={}", 
                    prefix.getPrefix() + key, clazz.getSimpleName(), e);
            delete(prefix, key);
            return null;
        } catch (Exception e) {
            log.error("Redis 获取列表数据失败：key={}", prefix.getPrefix() + key, e);
            return null;
        }
    }
    
    public <T> void setHash(KeyPrefix prefix, String key, String hashKey, T value) {
        String realKey = prefix.getPrefix();
        if (key != null) {
            realKey += key;
        }
        redisTemplate.opsForHash().put(realKey, hashKey, value);
        // 设置TTL
        if (prefix.getExpireSeconds() > 0) {
            redisTemplate.expire(realKey, prefix.getExpireSeconds(), TimeUnit.SECONDS);
        }
    }

    public <T> T getHash(KeyPrefix prefix, String key, String hashKey, Class<T> clazz) {
        String realKey = prefix.getPrefix();
        if (key != null) {
            realKey += key;
        }
        try {
            Object value = redisTemplate.opsForHash().get(realKey, hashKey);
            if (value == null) {
                return null;
            }
            if (clazz.isInstance(value)) {
                return clazz.cast(value);
            }
            return BeanUtil.toBean(value, clazz);
        } catch (SerializationException e) {
            log.warn("Redis Hash 反序列化失败，将删除损坏的缓存：key={}, hashKey={}, clazz={}", 
                    realKey, hashKey, clazz.getSimpleName(), e);
            redisTemplate.opsForHash().delete(realKey, hashKey);
            return null;
        } catch (Exception e) {
            log.error("Redis 获取 Hash 数据失败：key={}, hashKey={}", realKey, hashKey, e);
            return null;
        }
    }

    public <T> void setHashList(KeyPrefix prefix, String hashKey, List<T> value) {
        redisTemplate.opsForHash().put(prefix.getPrefix(), hashKey, value);
        // 设置TTL
        if (prefix.getExpireSeconds() > 0) {
            redisTemplate.expire(prefix.getPrefix(), prefix.getExpireSeconds(), TimeUnit.SECONDS);
        }
    }

    public <T> List<T> getHashList(KeyPrefix prefix, String hashKey, Class<T> clazz) {
        return getHashList(prefix, null, hashKey, clazz);
    }

    public <T> List<T> getHashList(KeyPrefix prefix, String key, String hashKey, Class<T> clazz) {
        try {
            String realKey = prefix.getPrefix();
            if (key != null) {
                realKey += key;
            }
            Object value = redisTemplate.opsForHash().get(realKey, hashKey);
            if (value == null) {
                return null;
            }
            return Convert.toList(clazz, value);
        } catch (SerializationException e) {
            log.warn("Redis Hash List 反序列化失败，将删除损坏的缓存：key={}, hashKey={}, clazz={}", 
                    prefix.getPrefix() + (key != null ? key : ""), hashKey, clazz.getSimpleName(), e);
            String realKey = prefix.getPrefix();
            if (key != null) {
                realKey += key;
            }
            redisTemplate.opsForHash().delete(realKey, hashKey);
            return null;
        } catch (Exception e) {
            log.error("Redis 获取 Hash 列表数据失败：key={}, hashKey={}", 
                    prefix.getPrefix() + (key != null ? key : ""), hashKey, e);
            return null;
        }
    }


    /**
     * 获取指定hash的所有key值
     */
    public <T> Set<T> getAllHashKey(KeyPrefix prefix, String key, Class<T> clazz) {
        String realKey = prefix.getPrefix();
        if (key != null) {
            realKey += key;
        }
        Set<Object> keys = redisTemplate.opsForHash().keys(realKey);
        return keys.stream().map(clazz::cast).collect(Collectors.toSet());
    }
    /**
     * 获取指定hash的所有key值（优惠券专用）
     * @deprecated 优惠券功能已废弃
     */
    @Deprecated
    public <T> Set<T> getAllHashKey(VoucherPrefix getVoucher, Class<T> clazz) {
        return getAllHashKey(getVoucher, null, clazz);
    }

    public Boolean exists(KeyPrefix prefix, String key) {
        return redisTemplate.hasKey(prefix.getPrefix() + key);
    }

    public Boolean delete(KeyPrefix prefix, String key) {
        return redisTemplate.delete(prefix.getPrefix() + key);
    }

    public Boolean delete(KeyPrefix prefix) {
        return redisTemplate.delete(prefix.getPrefix());
    }
    
    /**
     * 删除所有匹配指定前缀的 key（支持通配符）
     * @param prefix 缓存键前缀
     * @return 删除的 key 数量
     */
    public Long deleteByPattern(KeyPrefix prefix) {
        String pattern = prefix.getPrefix() + "*";
        Set<String> keys = redisTemplate.keys(pattern);
        if (keys != null && !keys.isEmpty()) {
            return redisTemplate.delete(keys);
        }
        return 0L;
    }
}
