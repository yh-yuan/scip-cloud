package scip.engine.model.flowengine.shuntjson.childnode;

import scip.engine.util.FlowNature;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * 解析引擎
 *
 * @author scip
 * @version V1.0.0
 * @copyright 上海建科
 */
@Data
public class Properties {

    /**
     * 流程代办
     */
    public MsgConfig waitMsgConfig = new MsgConfig();
    /**
     * 流程结束
     */
    public MsgConfig endMsgConfig = new MsgConfig();
    /**
     * 节点同意
     */
    public MsgConfig approveMsgConfig = new MsgConfig();
    /**
     * 节点拒绝
     */
    public MsgConfig rejectMsgConfig = new MsgConfig();
    /**
     * 节点抄送
     */
    public MsgConfig copyMsgConfig = new MsgConfig();
    /**
     * 子流程
     */
    public MsgConfig launchMsgConfig = new MsgConfig();
    /**
     * 超时
     */
    public MsgConfig overtimeMsgConfig = new MsgConfig();
    /**
     * 提醒
     */
    public MsgConfig noticeMsgConfig = new MsgConfig();
    //--------------------------超时配置------------------------------
    /**
     * 限时设置
     */
    private LimitModel timeLimitConfig = new LimitModel();
    /**
     * 超时设置
     */
    private TimeModel overTimeConfig = new TimeModel();
    /**
     * 提醒设置
     */
    private TimeModel noticeConfig = new TimeModel();
    /**
     * condition属性
     **/
    private Boolean isDefault = false;
    private List<ProperCond> conditions = new ArrayList<>();
    /**
     * approver属性
     **/
    private String title;
    /**
     * 异常处理规则 1.超级管理员 2.指定用户 3.上一节点审批人 4.默认通过 5.无法提交 6.流程发起人
     */
    private Integer errorRule = 1;
    /**
     * 指定人员处理异常
     */
    private List<String> errorRuleUser = new ArrayList<>();
    /**
     * 同意附加条件 1.无条件 2.同一部门 3.同一岗位 4.发起人上级 5.发起人下属
     */
    private Integer extraRule = 1;
    /**
     * 抄送附加条件 1.无条件 2.同一部门 3.同一岗位 4.发起人上级 5.发起人下属
     */
    private Integer extraCopyRule = 1;
    /**
     * 自动同意规则,默认不启用
     */
    private Boolean hasAgreeRule = false;
    /**
     * 自动同意规则 1.不启用 2.审批人为发起人 3.审批人与上一审批节点处理人相同 4.审批人审批过
     */
    private List<Integer> agreeRules = new ArrayList<>();
    /**
     * 发起人
     **/
    private List<String> initiator = new ArrayList<>();
    /**
     * 发起岗位
     **/
    private List<String> initiatePos = new ArrayList<>();
    /**
     * 发起角色
     **/
    private List<String> initiateRole = new ArrayList<>();
    /**
     * 发起部门
     **/
    private List<String> initiateOrg = new ArrayList<>();
    /**
     * 发起分组
     **/
    private List<String> initiateGroup = new ArrayList<>();
    /**
     * 批准人
     **/
    private List<String> approvers = new ArrayList<>();
    /**
     * 批准岗位
     **/
    private List<String> approverPos = new ArrayList<>();
    /**
     * 批准角色
     **/
    private List<String> approverRole = new ArrayList<>();
    /**
     * 批准部门
     **/
    private List<String> approverOrg = new ArrayList<>();
    /**
     * 批准分组
     **/
    private List<String> approverGroup = new ArrayList<>();
    /**
     * 经办对象
     **/
    private String assigneeType;
    /**
     * 字段
     **/
    private List<Map<String,Object>> formOperates = new ArrayList<>();
    /**
     * 传阅岗位
     **/
    private List<String> circulatePosition = new ArrayList<>();
    /**
     * 传阅人
     **/
    private List<String> circulateUser = new ArrayList<>();
    /**
     * 传阅角色
     **/
    private List<String> circulateRole = new ArrayList<>();
    /**
     * 传阅部门
     **/
    private List<String> circulateOrg = new ArrayList<>();
    /**
     * 传阅分组
     **/
    private List<String> circulateGroup = new ArrayList<>();
    /**
     * 流程进度
     **/
    private String progress = "50";
    /**
     * 驳回步骤 1.上一步骤 0.返回开始 2.从头开始
     **/
    private String rejectStep = FlowNature.START;
    /**
     * 驳回类型 1.重新审批 2.从当前节点审批
     */
    private Integer rejectType = 1;
    /**
     * 备注
     **/
    private String description;
    /**
     * 标题设置0-默认,1-自定义
     */
    private Integer titleType = FlowNature.TitleType;
    /**
     * 拒绝事件
     **/
    private FuncConfig rejectFuncConfig = new FuncConfig();
    /**
     * 同意事件
     **/
    private FuncConfig approveFuncConfig = new FuncConfig();
    /**
     * 开始事件
     **/
    private FuncConfig initFuncConfig = new FuncConfig();
    /**
     * 结束事件
     **/
    private FuncConfig endFuncConfig = new FuncConfig();
    /**
     * 超时事件
     **/
    private FuncConfig overtimeFuncConfig = new FuncConfig();
    /**
     * 提醒事件
     */
    private FuncConfig noticeFuncConfig = new FuncConfig();
    /**
     * 节点撤回事件
     **/
    private FuncConfig recallFuncConfig = new FuncConfig();
    /**
     * 发起撤回事件
     **/
    private FuncConfig flowRecallFuncConfig = new FuncConfig();
    /**
     * 天
     **/
    private Integer day = 0;
    /**
     * 时
     **/
    private Integer hour = 0;
    /**
     * 分
     **/
    private Integer minute = 0;
    /**
     * 秒
     **/
    private Integer second = 0;
    /**
     * 指定人审批(0:或签 1:会签 2.依次审批)
     **/
    private Integer counterSign = FlowNature.FixedApprover;
    /**
     * 自定义抄送人
     **/
    private Boolean isCustomCopy = false;
    /**
     * 发起人的第几级主管
     **/
    private Integer managerLevel = 1;
    /**
     * 部门的第几级主管
     **/
    private Integer departmentLevel = 1;
    /**
     * 表单字段
     **/
    private String formField;
    /**
     * 审批节点
     **/
    private String nodeId;
    /**
     * 会签比例
     **/
    private Long countersignRatio = 100L;
    /**
     * 请求路径
     **/
    private String getUserUrl;
    /**
     * 审批人为空时是否自动通过
     **/
    private Boolean noApproverHandler = false;
    /**
     * 前台按钮权限
     **/
    private Boolean hasAuditBtn = true;
    /**
     * 前台通过
     **/
    private String auditBtnText = "通过";
    /**
     * 前台按钮权限
     **/
    private Boolean hasRejectBtn = true;
    /**
     * 前台拒绝
     **/
    private String rejectBtnText = "退回";
    /**
     * 前台按钮权限
     **/
    private Boolean hasRevokeBtn = true;
    /**
     * 前台撤回
     **/
    private String revokeBtnText = "撤回";
    /**
     * 前台按钮权限
     **/
    private Boolean hasTransferBtn = false;
    /**
     * 前台转办
     **/
    private String transferBtnText = "转办";
    /**
     * 前端按钮权限
     */
    private Boolean hasFreeApproverBtn = false;
    /**
     * 前台加签
     */
    private String hasFreeApproverBtnText = "加签";
    /**
     * 前台按钮权限
     **/
    private Boolean hasSubmitBtn = true;
    /**
     * 前台提交
     **/
    private String submitBtnText = "提交审核";
    /**
     * 前台按钮权限
     **/
    private Boolean hasSaveBtn = false;
    /**
     * 前台保存
     **/
    private String saveBtnText = "保存草稿";
    /**
     * 前台按钮权限
     **/
    private Boolean hasPressBtn = true;
    /**
     * 前台催办
     **/
    private String pressBtnText = "催办";
    /**
     * 前台打印权限
     **/
    private Boolean hasPrintBtn = false;
    /**
     * 前台打印
     **/
    private String printBtnText = "打印";
    /**子流程属性**/
    /**
     * 打印id
     **/
    private String printId;
    /**
     * 是否批量审批
     */
    private Boolean isBatchApproval = false;
    /**
     * 是否评论
     */
    private Boolean isComment = false;
    /**
     * 是否有签名
     **/
    private Boolean hasSign = false;
    /**
     * 是否有意见
     **/
    private Boolean hasOpinion = true;
    /**
     * 超时设置
     **/
    private TimeOutConfig timeoutConfig = new TimeOutConfig();
    /**
     * 是否加签
     **/
    private Boolean hasFreeApprover = false;
    /**
     * 审批类型
     */
    private String initiateType;
    /**
     * 子流程引擎id
     */
    private String flowId;
    /**
     * 表单赋值
     */
    private List<FlowAssignModel> assignList = new ArrayList<>();
    /**
     * 子流程异步同步(true 异步 false同步)
     */
    private Boolean isAsync = false;
    /**
     * 表单字段审核方式的类型 (1-用户 2-部门)
     */
    private String formFieldType = "1";
    /**
     * 默认标题
     */
    private String defaultContent;
    /**
     * 自定义
     */
    private String titleContent = "";
    /**
     * 表单id
     */
    private String formId = "";
}
