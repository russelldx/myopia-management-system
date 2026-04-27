package com.swpu.myopia_management;

import com.swpu.myopia_management.redis.RedisService;
import jakarta.annotation.Resource;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.redis.core.RedisTemplate;


@SpringBootTest
class MyopiaManagementApplicationTests {

    @Resource
    private RedisService redisService;
    @Test
    void testRedisTemplate() {
//        redisService.getHash();
    }

}
