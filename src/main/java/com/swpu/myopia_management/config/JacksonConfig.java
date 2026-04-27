package com.swpu.myopia_management.config;

import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.deser.LocalDateDeserializer;
import com.fasterxml.jackson.datatype.jsr310.deser.LocalDateTimeDeserializer;
import com.fasterxml.jackson.datatype.jsr310.ser.LocalDateSerializer;
import com.fasterxml.jackson.datatype.jsr310.ser.LocalDateTimeSerializer;
import org.springframework.boot.autoconfigure.jackson.Jackson2ObjectMapperBuilderCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.format.DateTimeFormatter;
import java.util.TimeZone;

/**
 * JacksonConfig
 * Jackson 序列化配置 - 统一时间格式返回给前端
 * 配置说明：
 * - LocalDateTime: 返回格式 "yyyy-MM-dd HH:mm:ss"
 * - LocalDate: 返回格式 "yyyy-MM-dd"
 * - 禁用时间戳格式，使用字符串格式
 */
@Configuration
public class JacksonConfig {

    /**
     * 日期时间格式
     */
    private static final String DATETIME_PATTERN = "yyyy-MM-dd HH:mm:ss";
    
    /**
     * 日期格式
     */
    private static final String DATE_PATTERN = "yyyy-MM-dd";

    /**
     * 自定义 Jackson 序列化配置
     * 统一 Java 8 时间类型的序列化格式
     */
    @Bean
    public Jackson2ObjectMapperBuilderCustomizer jackson2ObjectMapperBuilderCustomizer() {
        return builder -> {
            // 禁用将日期序列化为时间戳（使用字符串格式）
            builder.featuresToDisable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
            
            // 配置 LocalDateTime 序列化和反序列化格式
            builder.serializers(
                new LocalDateTimeSerializer(DateTimeFormatter.ofPattern(DATETIME_PATTERN))
            );
            builder.deserializers(
                new LocalDateTimeDeserializer(DateTimeFormatter.ofPattern(DATETIME_PATTERN))
            );
            
            // 配置 LocalDate 序列化和反序列化格式
            builder.serializers(
                new LocalDateSerializer(DateTimeFormatter.ofPattern(DATE_PATTERN))
            );
            builder.deserializers(
                new LocalDateDeserializer(DateTimeFormatter.ofPattern(DATE_PATTERN))
            );
            
            // 时区设置（可选，默认使用系统时区）
            builder.timeZone(TimeZone.getTimeZone("Asia/Shanghai"));
        };
    }
}
