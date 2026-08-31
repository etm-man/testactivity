package com.demo.flowable.req.leave;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 请假提交请求。
 */
@Data
public class LeaveSubmitReq {

    /** personal / sick / annual */
    @NotBlank(message = "请假类型不能为空")
    private String leaveType;

    @NotNull(message = "请假天数不能为空")
    @DecimalMin(value = "0.5", message = "请假天数至少 0.5 天")
    private BigDecimal days;

    @NotBlank(message = "请假原因不能为空")
    private String reason;
}
