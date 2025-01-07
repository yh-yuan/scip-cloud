package scip.base.controller;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import scip.base.ActionResult;
import scip.base.UserInfo;
import scip.base.entity.AdvancedQueryEntity;
import scip.base.model.advancedquery.AdvancedQueryListVO;
import scip.base.model.advancedquery.AdvancedQuerySchemeForm;
import scip.base.service.AdvancedQueryService;
import scip.base.vo.ListVO;
import scip.constant.MsgCode;
import scip.exception.DataException;
import scip.util.JsonUtil;
import scip.util.JsonUtilEx;
import scip.util.UserProvider;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;

/**
 * 高级查询方案管理
 *
 * @author scip
 * @version V1.0.0
 * @copyright scip
 *
 */
@Api(tags = "高级查询方案管理", value = "AdvancedQuery")
@RestController
@RequestMapping("/AdvancedQuery")
public class AdvancedQueryController {

	@Autowired
	private AdvancedQueryService queryService;
	@Autowired
	private UserProvider userProvider;

	/**
	 * 新建
	 *
	 * @param advancedQuerySchemeForm 实体对象
	 * @return
	 */
	@ApiOperation("新建方案")
	@PostMapping
	public ActionResult create(@RequestBody @Valid AdvancedQuerySchemeForm advancedQuerySchemeForm) {
		AdvancedQueryEntity entity = JsonUtil.getJsonToBean(advancedQuerySchemeForm, AdvancedQueryEntity.class);
		queryService.create(entity);
		return ActionResult.success(MsgCode.SU001.get());
	}

	/**
	 * 新建
	 *
	 * @param advancedQuerySchemeForm 实体对象
	 * @return
	 */
	@ApiOperation("修改方案")
	@PostMapping("/Update/{id}")
	public ActionResult update(@PathVariable("id") String id, @RequestBody @Valid AdvancedQuerySchemeForm advancedQuerySchemeForm) {
		AdvancedQueryEntity entity = JsonUtil.getJsonToBean(advancedQuerySchemeForm, AdvancedQueryEntity.class);
		entity.setId(id);
		queryService.updateById(entity);
		return ActionResult.success(MsgCode.SU004.get());
	}

	/**
	 * 删除
	 *
	 * @param id 主键值
	 * @return ignore
	 */
	@ApiOperation("删除方案")
	@GetMapping("/Delete/{id}")
	public ActionResult delete(@PathVariable("id") String id) {
		UserInfo userInfo = userProvider.get();
		AdvancedQueryEntity entity = queryService.getInfo(id,userInfo.getUserId());
		if (entity != null) {
			queryService.removeById(entity);
			return ActionResult.success(MsgCode.SU003.get());
		}
		return ActionResult.fail(MsgCode.FA003.get());
	}

	/**
	 * 列表
	 *
	 * @param moduleId 功能主键
	 * @return ignore
	 */
	@ApiOperation("方案列表")
	@GetMapping("/{moduleId}/List")
	public ActionResult<ListVO<AdvancedQueryListVO>> list(@PathVariable("moduleId") String moduleId) {
		UserInfo userInfo = userProvider.get();
		List<AdvancedQueryEntity> data = queryService.getList(moduleId,userInfo);
		List<AdvancedQueryListVO> list = JsonUtil.getJsonToList(data, AdvancedQueryListVO.class);
		ListVO<AdvancedQueryListVO> vo = new ListVO<>();
		vo.setList(list);
		return ActionResult.success(vo);
	}
	/**
	 * 信息
	 *
	 * @param id 主键值
	 * @return ignore
	 * @throws DataException ignore
	 */
	@ApiOperation("获取方案信息")
	@GetMapping("/{id}")
	public ActionResult<AdvancedQuerySchemeForm> info(@PathVariable("id") String id) throws DataException {
		UserInfo userInfo = userProvider.get();
		AdvancedQueryEntity entity = queryService.getInfo(id,userInfo.getUserId());
		AdvancedQuerySchemeForm vo = JsonUtilEx.getJsonToBeanEx(entity, AdvancedQuerySchemeForm.class);
		return ActionResult.success(vo);
	}

}
