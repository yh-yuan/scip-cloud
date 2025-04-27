package scip.engine.fallback;

import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import scip.base.ActionResult;
import scip.base.UserInfo;
import scip.engine.FlowTaskApi;
import scip.engine.entity.*;
import scip.engine.model.FlowAuditWithUserInfo;
import scip.engine.model.flowengine.FlowAppPageModel;
import scip.engine.model.flowengine.FlowModel;
import scip.engine.model.flowengine.FlowPagination;
import scip.engine.model.flowtask.FlowRevokeModel;
import scip.engine.model.flowtask.FlowTaskListModel;
import scip.engine.model.flowtask.FlowTaskOperatorListModel;
import scip.exception.WorkFlowException;

import java.util.ArrayList;
import java.util.List;

/**
 * api接口
 *
 * @author scip
 * @version V1.0.0
 * @copyright scip
 *
 */
@Component
public class FlowTaskApiFallback implements FlowTaskApi {

	@Override
	public List<FlowTaskListModel> getWaitListByFlowTask(FlowTaskEntity flowTaskEntity) {
		return new ArrayList<>();
	}

	@Override
	public List<FlowTaskEntity> getWaitList() {
		return new ArrayList<>();
	}

	@Override
	public List<FlowTaskListModel> getTrialList() {
		return new ArrayList<>();
	}

	@Override
	public List<FlowTaskListModel> getAllWaitList() {
		return new ArrayList<>();
	}

	@Override
	public List<FlowTaskEntity> getOrderStaList(String idAll) {
		return new ArrayList<>();
	}

	@Override
	public List<FlowTaskEntity> getTaskList(String[] ids) {
		return new ArrayList<>();
	}

	@Override
	public void revoke(FlowRevokeModel flowRevokeModel) {

	}

	@Override
	public List<FlowTaskNodeEntity> getList(String id) {
		return new ArrayList<>();
	}

	@Override
	public FlowTaskNodeEntity getInfo(String id) {
		return null;
	}

	@Override
	public List<FlowDelegateEntity> getDelegateList() {
		return new ArrayList<>();
	}

	@Override
	public FlowAppPageModel getListAll(FlowPagination pagination) {
		return new FlowAppPageModel();
	}

	@Override
	public List<FlowTemplateJsonEntity> getMainList(List<String> templaIdList) {
		return new ArrayList<>();
	}

	@Override
	public List<FlowTemplateJsonEntity> getTemplateJsonList(List<String> templaJsonIdList) {
		return new ArrayList<>();
	}

	@Override
	public FlowTemplateJsonEntity getFlowTemplateJsonEntity(String id) {
		return new FlowTemplateJsonEntity();
	}

	@Override
	public FlowTemplateEntity getFlowTemplateEntity(String id) {
		return new FlowTemplateEntity();
	}

	@Override
	public ActionResult<FlowTaskEntity> getInfoSubmit(String id) {
		return null;
	}

	@Override
	public void deleteFlowTask(FlowTaskEntity taskEntity) {
	}

	@Override
	public ActionResult saveFlowModel(@RequestBody FlowModel flowModel) throws WorkFlowException {
		return ActionResult.success();
	}

	@Override
	public ActionResult startFlowModel(@RequestBody FlowModel flowModel) throws WorkFlowException {
		return ActionResult.success();
	}

	@Override
	public FlowTemplateJsonEntity getFlowIdByFlowCode(String flowCode) {
		return new FlowTemplateJsonEntity();
	}

	@Override
	public 	FlowTaskOperatorListModel getFlowTaskOperatorList(String id)  {
		return null;
	}

	@Override
	public FlowTaskEntity getFlowTaskById(@PathVariable("id") String id) {
		return null;
	}

	@Override
	public void stopFlowTask(@PathVariable("id") String id) {
	}

	@Override
	public void updateFlowTaskById(@RequestBody FlowTaskEntity entity) {
	}

	@Override
	public List<FlowTaskOperatorEntity> getFlowTaskOperatorListByTaskId (@PathVariable("taskId") String taskId) {
		return null;
	}

	@Override
	public ActionResult audit(@PathVariable("id") String id, @RequestBody FlowAuditWithUserInfo flowModel) throws WorkFlowException {
		return null;
	}

	@Override
	public List<FlowTaskNodeEntity> getFlowTaskNodeListByTaskId (String taskId){
		return null;
	}

	@Override
	public FlowTaskNodeEntity getFlowTaskNodeByNodeId (String nodeId) {
		return null;
	}

	@Override
	public ActionResult reject(@PathVariable("id") String id, @RequestBody FlowAuditWithUserInfo flowModel) throws WorkFlowException{
		return null;
	}

	@Override
	public List<FlowTaskCurrentNode> getFlowTaskNodeList(List<String> taskIds) {
		return null;
	}


	@Override
	public List<FlowTaskCurrentNode> getFlowTaskCurrentNodeList(List<String> taskIds) {
		return new ArrayList<>();
	}

	@Override
	public List<FlowTaskCurrentNode> getFlowTaskNodeListWithoutUserId(List<String> taskIds) {
		return null;
	}

	@Override
	public List<FlowTaskCurrentNode> getCurrentNodeName(List<String> taskIds) {
		return null;
	}
}
