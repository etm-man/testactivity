package com.demo.flowable.req.process;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 流程部署请求（直接提交 BPMN XML 文本）。
 */
@Data
public class DeployReq {

    /** 部署名称 */
    @NotBlank(message = "部署名称不能为空")
    private String name;

    /** 流程 key（与 XML 内 id 对应，用于展示） */
    private String key;

    /** 分类 */
    private String category;

    /** BPMN 2.0 XML 内容 */
    @NotBlank(message = "BPMN XML 内容不能为空")
    private String xml;
}
