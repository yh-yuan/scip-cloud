package scip.message.model;

import lombok.Data;

import java.util.Date;

@Data
public class NoticeDetailVO {
    private String id;
    private String title;
    private String bodyText;
    /** 当前操作人 */
    private String creatorUser;
    /** 接收时间 */
    private Date lastModifyTime;
    private String toUserIds;

    private String files;

    /** 发布人员 */
    private String releaseUser;

    /** 发布时间 */
    private Date releaseTime;

    private String lastModifyUserId;

    /** 是否阅读 */
    private Integer isRead;
    /** type 1公告 2流程 */
    private Integer type;
    /** 工程业务主id */
    private String projectId;
    /** 业务id 工程业务子id */
    private String bussinessId;
    /** 流程编号 */
    private String flowCode;
    /** 流程名称 */
    private String flowName;
    /** 审批节点 */
    private String nodeName;

    private String taskId;
    private String taskNodeId;
    private String taskOperatorId;
    private String flowId;
    private int status;
    private int formType;
    private String processId;
    /** 发起人员 */
    private String operatorUser;
    /** 发起时间 */
    private Date operatorTime;
    /** 上一个处理人 */
    private String lastOperatorUser;
    /** 总数量 */
    private Integer total;

}
