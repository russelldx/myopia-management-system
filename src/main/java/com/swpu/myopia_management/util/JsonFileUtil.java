package com.swpu.myopia_management.util;

import cn.hutool.core.io.FileUtil;
import cn.hutool.core.util.IdUtil;
import cn.hutool.json.JSONUtil;
import cn.hutool.json.JSONArray;
import cn.hutool.json.JSONObject;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.swpu.myopia_management.exception.BusinessException;
import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.locks.ReentrantReadWriteLock;

/**
 * JSON 文件存储工具类
 * 用于管理研究分组等配置数据的文件存储
 */
@Slf4j
@Component
public class JsonFileUtil {
    
    // 持久化存储路径（服务器固定目录，不受部署影响）
    private static final String PERSISTENT_STORAGE_PATH = System.getProperty("user.home") + "/.myopia_management/data/system";
    
    // 资源目录路径（classpath:data/system，仅用于初始化默认数据）
    private static final String RESOURCE_PATH = "data/system";
    
    private static final ObjectMapper objectMapper = new ObjectMapper();
    
    // 缓存数据：文件名 -> 数据列表
    private static final Map<String, List<Map<String, Object>>> dataCache = new ConcurrentHashMap<>();
    
    // 读写锁，保证线程安全
    private static final ReentrantReadWriteLock lock = new ReentrantReadWriteLock();
    
    private static final DateTimeFormatter FILE_DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss");
    
    /**
     * 初始化，从持久化目录或 classpath 加载 JSON 文件到缓存
     */
    @PostConstruct
    public void init() {
        try {
            // 确保持久化存储目录存在
            Path persistentPath = Paths.get(PERSISTENT_STORAGE_PATH);
            if (!Files.exists(persistentPath)) {
                Files.createDirectories(persistentPath);
                log.info("创建持久化 JSON 存储目录：{}", PERSISTENT_STORAGE_PATH);
            }
            
            // 优先从持久化目录加载数据
            loadAllFilesFromPersistent();
            
            // 如果持久化目录没有数据，则从 classpath 加载默认数据（首次启动）
            if (dataCache.isEmpty()) {
                log.info("持久化目录无数据，从 classpath 加载默认数据...");
                loadAllFilesFromClasspath();
                // 保存一份到持久化目录
                saveDefaultsToPersistent();
            } else {
                log.info("从持久化目录加载数据成功");
            }
        } catch (IOException e) {
            log.error("初始化 JSON 存储目录失败", e);
            throw new BusinessException("初始化 JSON 存储目录失败：" + e.getMessage());
        }
    }
    
    /**
     * 从 classpath 加载所有已存在的 JSON 文件到缓存
     */
    private void loadAllFilesFromClasspath() {
        // 预定义要加载的 JSON 文件名（classpath 无法直接列出目录内容）
        String[] jsonFiles = {"research_groups.json"};
        
        for (String fileName : jsonFiles) {
            loadFileFromClasspathToCache(fileName);
        }
    }
    
    /**
     * 从 classpath 加载默认数据并保存到持久化目录
     */
    private void saveDefaultsToPersistent() {
        String[] jsonFiles = {"research_groups.json"};
        
        for (String fileName : jsonFiles) {
            try {
                InputStream inputStream = JsonFileUtil.class.getClassLoader()
                        .getResourceAsStream(RESOURCE_PATH + "/" + fileName);
                
                if (inputStream != null) {
                    byte[] bytes = inputStream.readAllBytes();
                    String content = new String(bytes, StandardCharsets.UTF_8);
                    
                    // 复制到持久化目录
                    String fullPath = PERSISTENT_STORAGE_PATH + File.separator + fileName;
                    Files.writeString(Paths.get(fullPath), content, StandardCharsets.UTF_8);
                    log.info("复制默认数据到持久化目录：{}", fullPath);
                }
            } catch (IOException e) {
                log.error("复制默认数据失败：{}", fileName, e);
            }
        }
    }
    
    /**
     * 从持久化目录加载所有已存在的 JSON 文件到缓存
     */
    private void loadAllFilesFromPersistent() {
        try {
            Path path = Paths.get(PERSISTENT_STORAGE_PATH);
            if (Files.exists(path)) {
                Files.list(path)
                    .filter(p -> p.toString().endsWith(".json"))
                    .forEach(this::loadFileToCache);
            }
        } catch (IOException e) {
            log.error("从持久化目录加载 JSON 文件失败", e);
        }
    }
    
    /**
     * 从 classpath 将单个 JSON 文件加载到缓存
     */
    private void loadFileFromClasspathToCache(String fileName) {
        try {
            // 从 classpath 读取 JSON 文件
            InputStream inputStream = JsonFileUtil.class.getClassLoader()
                    .getResourceAsStream(RESOURCE_PATH + "/" + fileName);
            
            if (inputStream == null) {
                log.warn("无法找到 JSON 文件：{}/{}", RESOURCE_PATH, fileName);
                return;
            }
            
            // 读取 InputStream 为字符串
            byte[] bytes = inputStream.readAllBytes();
            String content = new String(bytes, StandardCharsets.UTF_8);
            
            List<Map<String, Object>> dataList = objectMapper.readValue(
                content, 
                objectMapper.getTypeFactory().constructCollectionType(List.class, Map.class)
            );
            dataCache.put(fileName, dataList);
            log.info("从 classpath 加载 JSON 文件到缓存：{}/{}, 记录数：{}", RESOURCE_PATH, fileName, dataList.size());
        } catch (IOException e) {
            log.error("从 classpath 加载 JSON 文件失败：{}", fileName, e);
        }
    }
    
    /**
     * 将单个 JSON 文件加载到缓存（从持久化目录）
     */
    private void loadFileToCache(Path filePath) {
        String fileName = filePath.getFileName().toString();
        try {
            String content = Files.readString(filePath, StandardCharsets.UTF_8);
            List<Map<String, Object>> dataList = objectMapper.readValue(
                content, 
                objectMapper.getTypeFactory().constructCollectionType(List.class, Map.class)
            );
            dataCache.put(fileName, dataList);
            log.debug("加载 JSON 文件到缓存：{}, 记录数：{}", fileName, dataList.size());
        } catch (IOException e) {
            log.error("加载 JSON 文件失败：{}", fileName, e);
        }
    }
    
    /**
     * 从缓存获取所有数据
     * @param fileName 文件名（不含.json 后缀）
     * @return 数据列表
     */
    @SuppressWarnings("unchecked")
    public <T> List<T> getAll(String fileName, Class<T> clazz) {
        lock.readLock().lock();
        try {
            List<Map<String, Object>> dataList = dataCache.get(fileName + ".json");
            if (dataList == null || dataList.isEmpty()) {
                return new ArrayList<>();
            }
            
            List<T> result = new ArrayList<>();
            for (Map<String, Object> item : dataList) {
                T obj = objectMapper.convertValue(item, clazz);
                result.add(obj);
            }
            return result;
        } finally {
            lock.readLock().unlock();
        }
    }
    
    /**
     * 根据 ID 获取单个数据
     * @param fileName 文件名（不含.json 后缀）
     * @param id 数据 ID
     * @return 数据对象，不存在则返回 null
     */
    @SuppressWarnings("unchecked")
    public <T> T getById(String fileName, String id, Class<T> clazz) {
        lock.readLock().lock();
        try {
            List<Map<String, Object>> dataList = dataCache.get(fileName + ".json");
            if (dataList == null || dataList.isEmpty()) {
                return null;
            }
            
            for (Map<String, Object> item : dataList) {
                if (id.equals(item.get("id"))) {
                    return objectMapper.convertValue(item, clazz);
                }
            }
            return null;
        } finally {
            lock.readLock().unlock();
        }
    }
    
    /**
     * 保存单个数据（添加或更新）
     * @param fileName 文件名（不含.json 后缀）
     * @param data 数据对象
     * @param <T> 数据类型
     */
    public <T> void save(String fileName, T data) {
        lock.writeLock().lock();
        try {
            List<Map<String, Object>> dataList = dataCache.computeIfAbsent(
                fileName + ".json", 
                k -> new ArrayList<>()
            );
            
            // 转换为 Map
            Map<String, Object> dataMap = objectMapper.convertValue(data, Map.class);
            
            // 查找是否已存在
            boolean exists = false;
            for (int i = 0; i < dataList.size(); i++) {
                Map<String, Object> item = dataList.get(i);
                if (dataMap.get("id").equals(item.get("id"))) {
                    // 更新
                    dataList.set(i, dataMap);
                    exists = true;
                    log.debug("更新数据：{}, ID: {}", fileName, dataMap.get("id"));
                    break;
                }
            }
            
            if (!exists) {
                // 新增
                dataList.add(dataMap);
                log.debug("新增数据：{}, ID: {}", fileName, dataMap.get("id"));
            }
            
            // 写入文件
            writeToFile(fileName);
        } finally {
            lock.writeLock().unlock();
        }
    }
    
    /**
     * 删除数据
     * @param fileName 文件名（不含.json 后缀）
     * @param id 数据 ID
     * @return 是否删除成功
     */
    public boolean delete(String fileName, String id) {
        lock.writeLock().lock();
        try {
            List<Map<String, Object>> dataList = dataCache.get(fileName + ".json");
            if (dataList == null || dataList.isEmpty()) {
                return false;
            }
            
            boolean removed = dataList.removeIf(item -> id.equals(item.get("id")));
            
            if (removed) {
                log.debug("删除数据：{}, ID: {}", fileName, id);
                writeToFile(fileName);
            }
            
            return removed;
        } finally {
            lock.writeLock().unlock();
        }
    }
    
    /**
     * 生成唯一 ID
     * @return 唯一 ID
     */
    public String generateId() {
        return IdUtil.getSnowflakeNextIdStr();
    }
    
    /**
     * 写入文件（到持久化目录）
     */
    private void writeToFile(String fileName) {
        try {
            String fullPath = PERSISTENT_STORAGE_PATH + File.separator + fileName + ".json";
            List<Map<String, Object>> dataList = dataCache.get(fileName + ".json");
            
            if (dataList == null || dataList.isEmpty()) {
                // 如果数据为空，删除文件
                FileUtil.del(fullPath);
                log.debug("数据为空，删除文件：{}", fullPath);
                return;
            }
            
            String json = objectMapper.writerWithDefaultPrettyPrinter()
                                    .writeValueAsString(dataList);
            
            Files.writeString(Paths.get(fullPath), json, StandardCharsets.UTF_8);
            log.debug("写入 JSON 文件：{}", fullPath);
        } catch (IOException e) {
            log.error("写入 JSON 文件失败：{}", fileName, e);
            throw new BusinessException("写入 JSON 文件失败：" + e.getMessage());
        }
    }
    
    /**
     * 清空缓存并从持久化目录重新加载
     */
    public void reload() {
        lock.writeLock().lock();
        try {
            dataCache.clear();
            loadAllFilesFromPersistent();
            log.info("从持久化目录重新加载所有 JSON 文件完成");
        } finally {
            lock.writeLock().unlock();
        }
    }
}
