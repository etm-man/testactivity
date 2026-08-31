package com.demo.flowable.res.process;

import lombok.Data;

/**
 * 流程定义响应。
 */
@Data
public class ProcessDefRes {

    private String id;
    private String key;
    private String name;
    private int version;
    private String deploymentId;
    private String category;
    private String description;
    private boolean suspended;
    private String resourceName;
    private String diagramResourceName;
}
