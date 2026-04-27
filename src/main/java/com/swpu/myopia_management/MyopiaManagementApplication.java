package com.swpu.myopia_management;

import com.github.xiaoymin.knife4j.spring.annotations.EnableKnife4j;
import lombok.extern.slf4j.Slf4j;
import org.dromara.x.file.storage.spring.EnableFileStorage;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@Slf4j
@EnableKnife4j
@EnableFileStorage
public class MyopiaManagementApplication {

    public static void main(String[] args) {
        SpringApplication.run(MyopiaManagementApplication.class, args);
        log.info("MyopiaManagementApplication启动成功");
    }

}
