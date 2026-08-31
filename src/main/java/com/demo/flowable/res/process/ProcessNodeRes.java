package com.demo.flowable.res.process;

import lombok.Data;

/**
 * 流程节点（步骤）详情。
 */
@Data
public class ProcessNodeRes {

    /** 节点 id */
    private String id;

    /** 节点名称 */
    private String name;

    /** 节点类型：startEvent / userTask / gateway / endEvent */
    private String type;

    /** 审批人配置类型：assignee / candidateUsers / candidateGroups / none */
    private String approverType;

    /** 审批人（多个以逗号分隔） */
    private String approver;

    /**
     * 审批方式：
     * single=单人审批；countersign=会签（并行，全部通过）；
     * orsign=或签（任一通过即可）；sequential=或签（依次审批）；
     * gateway 时：exclusive/parallel/inclusive
     */
    private String signType;

    /** 表单 key（可选） */
    private String formKey;

    /** 会签集合变量名（会签节点发起时需要注入该变量的用户列表） */
    private String collectionVar;
}
