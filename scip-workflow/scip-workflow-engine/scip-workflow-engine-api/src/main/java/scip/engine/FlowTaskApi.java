package scip.engine;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;
import scip.base.ActionResult;
import scip.base.UserInfo;
import scip.engine.entity.*;
import scip.engine.fallback.FlowTaskApiFallback;
import scip.engine.model.FlowAuditWithUserInfo;
import scip.engine.model.flowengine.FlowAppPageModel;
import scip.engine.model.flowengine.FlowModel;
import scip.engine.model.flowengine.FlowPagination;
import scip.engine.model.flowtask.FlowRevokeModel;
import scip.engine.model.flowtask.FlowTaskListModel;
import scip.engine.model.flowtask.FlowTaskOperatorListModel;
import scip.exception.WorkFlowException;
import scip.util.UserProvider;
import scip.utils.FeignName;

import java.util.List;

/**
 * api接口
 *
 * @author scip
 * @version V1.0.0
 * @copyright scip
 *
 */
@FeignClient(name = FeignName.WORKFLOW_SERVER_NAME, fallback = FlowTaskApiFallback.class, path = "/Engine/flowTemplateJson")
public interface FlowTaskApi {

	//———————————————流程任务数据——————————

	/**
	 * 列表（待我审批-根据流程编码获取）
	 *
	 * @return
	 */
	@PostMapping("/getWaitListByFlowTask")
	List<FlowTaskListModel> getWaitListByFlowTask(@RequestBody FlowTaskEntity flowTaskEntity);

	/**
	 * 列表（待我审批）
	 *
	 * @return
	 */
	@GetMapping("/GetWaitList")
	List<FlowTaskEntity> getWaitList();

	/**
	 * 列表（我已审批）
	 *
	 * @return
	 */
	@GetMapping("/GetTrialList")
	List<FlowTaskListModel> getTrialList();

	/**
	 * 列表（待我审批）
	 *
	 * @return
	 */
	@GetMapping("/GetAllWaitList")
	List<FlowTaskListModel> getAllWaitList();

	/**
	 * 列表（订单状态）
	 *
	 * @return
	 */
	@GetMapping("/GetOrderStaList/{idAll}")
	List<FlowTaskEntity> getOrderStaList(@PathVariable("idAll") String idAll);

	@PostMapping("/GetTaskList")
	List<FlowTaskEntity> getTaskList(@RequestBody String[] ids);

	/**
	 * 撤回
	 *
	 * @param flowRevokeModel
	 * @throws WorkFlowException
	 */
	@PostMapping("/Revoke")
	void revoke(@RequestBody FlowRevokeModel flowRevokeModel) throws WorkFlowException;

	/**
	 * 流程节点
	 *
	 * @param id
	 * @return
	 */
	@GetMapping("/getList/{id}")
	List<FlowTaskNodeEntity> getList(@PathVariable("id") String id);

	@GetMapping("/getInfo")
	FlowTaskNodeEntity getInfo(@RequestParam("id") String id);

	/**
	 * 流程委托列表
	 *
	 * @return
	 */
	@GetMapping("/getDelegateList")
	List<FlowDelegateEntity> getDelegateList();

	//———————————————流程引擎数据——————————

	@PostMapping(value = "/getListAll")
    FlowAppPageModel getListAll(@RequestBody FlowPagination pagination);


	@PostMapping("/getMainList")
	List<FlowTemplateJsonEntity> getMainList(@RequestBody List<String> templaIdList);

	@PostMapping("/getTemplateJsonList")
	List<FlowTemplateJsonEntity> getTemplateJsonList(@RequestBody List<String> templaJsonIdList);


	@GetMapping("/getFlowTemplateJsonEntity")
	FlowTemplateJsonEntity getFlowTemplateJsonEntity(@RequestParam ("id") String id) throws WorkFlowException;

	@GetMapping("/getFlowTemplateEntity")
    FlowTemplateEntity getFlowTemplateEntity(@RequestParam ("id") String id) throws WorkFlowException;

	@GetMapping("/getInfoSubmit")
	ActionResult<FlowTaskEntity> getInfoSubmit(@RequestParam("id") String id);

	@PostMapping("/deleteFlowTask")
	void deleteFlowTask(@RequestBody FlowTaskEntity taskEntity) throws WorkFlowException;

	/**
	 * 发起流程
	 * @param flowModel
	 * @return
	 */
	@PostMapping("/saveFlowModel")
	ActionResult saveFlowModel(@RequestBody FlowModel flowModel) throws WorkFlowException;

	/**
	 * 启动流程
	 * @param flowModel
	 * @return
	 */
	@PostMapping("/startFlowModel")
	ActionResult startFlowModel(@RequestBody FlowModel flowModel) throws WorkFlowException;

	/**
	 * 获取引擎id
	 * @param flowCode
	 * @return
	 */
	@GetMapping("/getFlowIdByFlowCode/{flowCode}")
	FlowTemplateJsonEntity getFlowIdByFlowCode(@PathVariable("flowCode") String flowCode);

	@GetMapping("/getFlowTaskOperatorList/{id}")
	FlowTaskOperatorListModel getFlowTaskOperatorList(@PathVariable("id") String id);


	@GetMapping("/getFlowTaskById/{id}")
	FlowTaskEntity getFlowTaskById(@PathVariable("id") String id) throws WorkFlowException;

	@GetMapping("/stopFlowTask/{id}")
	void stopFlowTask(@PathVariable("id") String id);

	@PostMapping("/updateFlowTaskById")
	void updateFlowTaskById(@RequestBody FlowTaskEntity entity);

	@GetMapping("/getFlowTaskOperatorListByTaskId/{taskId}")
	List<FlowTaskOperatorEntity> getFlowTaskOperatorListByTaskId (@PathVariable("taskId") String taskId);

	/**
	 * 待我审核审核
	 */
	@PostMapping("/Audit/{id}")
	ActionResult audit(@PathVariable("id") String id, @RequestBody FlowAuditWithUserInfo flowModel) throws WorkFlowException;

	/**
	 * 根据taskId查询tasknode列表
	 */
	@GetMapping("/getFlowTaskNodeListByTaskId/{taskId}")
	List<FlowTaskNodeEntity> getFlowTaskNodeListByTaskId (@PathVariable("taskId") String taskId);


	@GetMapping("/getFlowTaskNodeByNodeId/{nodeId}")
	FlowTaskNodeEntity getFlowTaskNodeByNodeId (@PathVariable("nodeId") String nodeId);

	/**
	 * 待我审核驳回
	 *
	 * @param id 待办主键值
	 * @return
	 */
	@PostMapping("/Reject/{id}")
	ActionResult reject(@PathVariable("id") String id, @RequestBody FlowAuditWithUserInfo flowModel) throws WorkFlowException;

	@PostMapping("/getFlowTaskNodeList")
	List<FlowTaskCurrentNode> getFlowTaskNodeList(@RequestBody List<String> taskIds);

	@PostMapping("/getFlowTaskCurrentNodeList")
	List<FlowTaskCurrentNode> getFlowTaskCurrentNodeList(@RequestBody List<String> taskIds);


	@PostMapping("/getFlowTaskNodeListWithoutUserId")
	List<FlowTaskCurrentNode> getFlowTaskNodeListWithoutUserId(@RequestBody List<String> taskIds);

	@PostMapping("/getCurrentNodeName")
	List<FlowTaskCurrentNode> getCurrentNodeName(@RequestBody List<String> taskIds);

}
