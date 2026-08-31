package com.demo.flowable.req.process;

import com.demo.flowable.common.result.PageReq;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 流程定义查询请求。
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class ProcessQueryReq extends PageReq {

    /** 流程定义 key */
    private String key;

    /** 流程名称（模糊） */
    private String name;

    /** 是否只看最新版本 */
    private Boolean latest;

    /** 挂起状态：true 已挂起，false 正常 */
    private Boolean suspended;
}
