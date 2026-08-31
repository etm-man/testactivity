package com.demo.flowable.res.leave;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 请假单响应。
 */
@Data
public class LeaveRes {

    private Long id;
    private String processInstanceId;
    private String applyUserId;
    private String applyUserName;
    private String deptName;
    private String leaveType;
    private BigDecimal days;
    private String reason;
    private Integer status;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;
}
