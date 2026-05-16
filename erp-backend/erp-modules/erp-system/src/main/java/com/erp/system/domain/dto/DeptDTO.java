package com.erp.system.domain.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 部门DTO
 */
@Data
@Schema(description = "部门信息")
public class DeptDTO {

    @Schema(description = "父部门ID")
    private Long parentId = 0L;

    @NotBlank(message = "部门名称不能为空")
    @Schema(description = "部门名称")
    private String deptName;

    @Schema(description = "部门编码")
    private String deptCode;

    @Schema(description = "负责人")
    private String leader;

    @Schema(description = "联系电话")
    private String phone;

    @Schema(description = "排序")
    private Integer sort = 0;

    @Schema(description = "状态(0禁用 1启用)")
    private Integer status = 1;
}
