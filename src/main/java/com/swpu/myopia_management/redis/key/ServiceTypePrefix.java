package com.swpu.myopia_management.redis.key;

/**
 * 服务类型缓存前缀
 */
public class ServiceTypePrefix extends BasePrefix {

    public ServiceTypePrefix(String prefix) {
        super(prefix);
    }

    public ServiceTypePrefix(String prefix, int expireSeconds) {
        super(expireSeconds, prefix);
    }

    /**
     * 过期时间：1小时 = 3600秒
     */
    private static final int TTL_1_HOUR = 60 * 60;

    /**
     * 所有服务类型列表缓存
     */
    public static ServiceTypePrefix ALL_SERVICE_TYPES = new ServiceTypePrefix("service_type:all", TTL_1_HOUR);

    /**
     * 按分组ID查询服务类型列表缓存
     */
    public static ServiceTypePrefix SERVICE_TYPE_BY_GROUP = new ServiceTypePrefix("service_type:group:", TTL_1_HOUR);

    /**
     * 按ID查询服务类型详情缓存
     */
    public static ServiceTypePrefix SERVICE_TYPE_BY_ID = new ServiceTypePrefix("service_type:id:", TTL_1_HOUR);

    /**
     * 分页查询服务类型列表缓存(全部)
     * key格式: service_type:page:all:{pageNum}:{pageSize}
     */
    public static ServiceTypePrefix SERVICE_TYPE_PAGE_ALL = new ServiceTypePrefix("service_type:page:all:", TTL_1_HOUR);

    /**
     * 分页查询服务类型列表缓存(按分组)
     * key格式: service_type:page:group:{groupId}:{pageNum}:{pageSize}
     */
    public static ServiceTypePrefix SERVICE_TYPE_PAGE_GROUP = new ServiceTypePrefix("service_type:page:group:", TTL_1_HOUR);
}
