package scip.engine.model;

import scip.base.Pagination;
import scip.engine.util.FlowNature;
import lombok.Data;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @author scip
 * @version V1.0.0
 * @copyright 上海建科
 *
 */
@Data
public class FlowHandleModel extends Pagination {
    /**
     * 意见
     **/
    private String handleOpinion;
    /**
     * 加签人
     **/
    private String freeApproverUserId;
    /**
     * 加签类型 1.前 2 后
     */
    private Integer freeApproverType = FlowNature.Later;
    /**
     * 审批数据
     **/
    private Map<String, Object> formData = new HashMap<>();
    /**
     * 自定义抄送人
     **/
    private String copyIds;
    /**
     * 签名
     **/
    private String signImg;
    /**
     * 指派节点
     **/
    private String nodeCode;
    /**
     * 候选人
     */
    private Map<String, List<String>> candidateList = new HashMap<>();
    /**
     * 异常处理人
     */
    private Map<String,List<String>> errorRuleUserList = new HashMap<>();
    /**
     * 选择分支
     */
    private List<String> branchList = new ArrayList<>();
    /**
     * 批量审批id
     */
    private List<String> ids = new ArrayList<>();
    /**
     * 经办文件
     **/
    private List<Object> fileList = new ArrayList<>();
    /**
     * 批量审批类型 0.通过 1.拒绝 2.转办
     */
    private Integer batchType = 0;
    /**
     * 批量发起流程
     */
    private List<String> delegateUserList = new ArrayList<>();
    /**
     * 驳回节点
     */
    private String rejectStep = "0";

}
