package com.erp.system.domain.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 权限DTO
 */
@Data
@Schema(description = "权限信息")
public class PermissionDTO {

    @Schema(description = "父级ID")
    private Long parentId = 0L;

    @NotBlank(message = "权限名称不能为空")
    @Schema(description = "权限名称")
    private String name;

    @Schema(description = "权限编码")
    private String code;

    @NotNull(message = "类型不能为空")
    @Schema(description = "类型(1目录 2菜单 3按钮)")
    private Integer type;

    @Schema(description = "路由路径")
    private String path;

    @Schema(description = "组件路径")
    private String component;

    @Schema(description = "图标")
    private String icon;

    @Schema(description = "排序")
    private Integer sort = 0;

    @Schema(description = "是否可见(0否 1是)")
    private Integer visible = 1;

    @Schema(description = "状态(0禁用 1启用)")
    private Integer status = 1;
}
