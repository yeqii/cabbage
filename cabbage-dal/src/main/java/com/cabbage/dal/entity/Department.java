package com.cabbage.dal.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * <p>
 * 部门表
 * </p>
 *
 * @author cabbage
 * @since 2026-06-27
 */
@Data
@TableName("department")
@Schema(description = "部门表")
public class Department {

    @Schema(description = "主键ID")
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @Schema(description = "部门名称")
    @TableField("name")
    private String name;

    @Schema(description = "部门编码")
    @TableField("code")
    private String code;

    @Schema(description = "层级：1-一级部门 2-二级部门 3-三级部门")
    @TableField("level")
    private Integer level;

    @Schema(description = "父部门ID，0表示顶级")
    @TableField("parent_id")
    private Long parentId;

    @Schema(description = "排序序号")
    @TableField("sort_order")
    private Integer sortOrder;

    @Schema(description = "负责人")
    @TableField("leader")
    private String leader;

    @Schema(description = "状态：1-启用 0-禁用")
    @TableField("status")
    private Integer status;

    @Schema(description = "创建时间")
    @TableField("created_at")
    private LocalDateTime createdAt;

    @Schema(description = "更新时间")
    @TableField("updated_at")
    private LocalDateTime updatedAt;
}
