package com.swpu.myopia_management.model.entity;

import lombok.Data;

import java.io.Serializable;

/**
 * 研究分组实体类
 */
@Data
public class ResearchGroup implements Serializable {
    
    private static final long serialVersionUID = 1L;
    
    /**
     * 分组 ID（使用名称作为 ID）
     */
    private String id;
    
    /**
     * 分组名称
     */
    private String name;
}
