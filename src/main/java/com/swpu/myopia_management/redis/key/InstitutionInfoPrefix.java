package com.swpu.myopia_management.redis.key;


/**
 * InstitutionInfoPrefix
 * 机构信息前缀
 * @author russell
 * @date 2026/1/29
 */
public class InstitutionInfoPrefix extends BasePrefix {
    public InstitutionInfoPrefix(String prefix) {
        super(prefix);
    }

    public InstitutionInfoPrefix(String prefix, int expireSeconds) {
        super(expireSeconds, prefix);
    }

    private static final int TTL_7_DAYS = 60 * 60 * 24 * 7;

    private static final int TTL_1_MONTH = 60 * 60 * 24 * 30;

    public static InstitutionInfoPrefix getById = new InstitutionInfoPrefix("institution:manager:", TTL_1_MONTH);

    public static InstitutionInfoPrefix getHospitalById = new InstitutionInfoPrefix("institution:hospital:id", TTL_7_DAYS);
}
