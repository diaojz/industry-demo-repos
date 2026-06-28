package com.zykj.his.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.math.BigDecimal;

/**
 * 开立医嘱请求（CPOE 下达）。
 */
@Data
public class CreateOrderRequest {

    @NotNull(message = "就诊ID不能为空")
    private Long encounterId;

    @NotBlank(message = "医嘱类别不能为空")
    private String orderCategory;

    @NotBlank(message = "医嘱性质不能为空")
    private String orderNature;

    @NotBlank(message = "项目编码不能为空")
    private String itemCode;

    private String itemName;

    private BigDecimal dosage;

    private String dosageUnit;

    private String route;

    private String frequency;

    private Integer skinTestFlag;
}
