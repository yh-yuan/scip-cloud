package scip.base.controller;

import cn.hutool.core.util.ObjectUtil;
import com.google.common.base.CaseFormat;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import scip.base.ActionResult;
import scip.base.Pagination;
import scip.base.VisualdevApi;
import scip.base.entity.ModuleDataAuthorizeLinkEntity;
import scip.base.entity.ModuleEntity;
import scip.base.entity.VisualdevEntity;
import scip.base.model.dbtable.vo.DbFieldVO;
import scip.base.model.module.PropertyJsonModel;
import scip.base.model.moduledataauthorize.DataAuthorizeLinkForm;
import scip.base.model.moduledataauthorize.DataAuthorizeTableNameVO;
import scip.base.service.DbTableService;
import scip.base.service.ModuleDataAuthorizeLinkDataService;
import scip.base.service.ModuleService;
import scip.base.vo.PaginationVO;
import scip.database.model.dbfield.DbFieldModel;
import scip.model.visualJson.TableModel;
import scip.util.*;
import scip.util.context.SpringContext;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 数据权限字段管理 数据连接
 *
 * @author scip
 * @version V1.0.0
 * @copyright scip
 *
 */
@Api(tags = "数据权限字段管理数据连接" , value = "ModuleDataAuthorizeLink")
@RestController
@RequestMapping("/ModuleDataAuthorizeLink")
public class ModuleDataAuthorizeLinkController {

	@Autowired
	private ModuleDataAuthorizeLinkDataService linkDataService;
	@Autowired
	private ModuleService moduleService;
	@Autowired
	private DbTableService dbTableService;
	@Autowired
	private VisualdevApi visualdevApi;

	@ApiOperation("保存编辑数据连接")
	@PostMapping("/saveLinkData")
	public ActionResult saveLinkData(@RequestBody @Valid DataAuthorizeLinkForm linkForm) {
		ModuleDataAuthorizeLinkEntity linkDataEntity = JsonUtil.getJsonToBean(linkForm, ModuleDataAuthorizeLinkEntity.class);
		if (StringUtil.isEmpty(linkDataEntity.getId())) {
			linkDataEntity.setId(RandomUtil.uuId());
			linkDataService.save(linkDataEntity);
			return ActionResult.success("保存成功");
		} else {
			linkDataService.updateById(linkDataEntity);
			return ActionResult.success("更新成功");
		}
	}

	@ApiOperation("获取表名")
	@GetMapping("/getVisualTables/{menuId}/{type}")
	public ActionResult<DataAuthorizeTableNameVO> getVisualTables(@PathVariable("menuId") String menuId, @PathVariable("type") String type) {
		ModuleEntity info = moduleService.getInfo(menuId);
		DataAuthorizeTableNameVO vo = null;
		if (ObjectUtil.isNotNull(info)) {
			PropertyJsonModel model = JsonUtil.getJsonToBean(info.getPropertyJson(), PropertyJsonModel.class);
			if (model == null) {
				model = new PropertyJsonModel();
			}
			//功能
			if (info.getType() == 3) {
				// 得到bean
				VisualdevEntity visualdevEntity = visualdevApi.getInfo(model.getModuleId());
				if (visualdevEntity != null) {
					List<TableModel> tables = JsonUtil.getJsonToList(visualdevEntity.getVisualTables(), TableModel.class);
					List<String> collect = tables.stream().map(t -> t.getTable()).collect(Collectors.toList());
					vo = DataAuthorizeTableNameVO.builder().linkTables(collect).linkId(visualdevEntity.getDbLinkId()).build();
				}
			} else {
				ModuleDataAuthorizeLinkEntity linkDataEntity = linkDataService.getLinkDataEntityByMenuId(menuId,type);
				String linkTables = linkDataEntity.getLinkTables();
				List<String> tables = StringUtil.isNotEmpty(linkTables) ? Arrays.asList(linkTables.split(",")) : new ArrayList<>();
				vo = DataAuthorizeTableNameVO.builder().linkTables(tables).linkId(linkDataEntity.getLinkId()).build();
			}
		}
		return ActionResult.success(vo);
	}

	@ApiOperation("数据连接信息")
	@GetMapping("/getInfo/{menudId}/{type}")
	public ActionResult getInfo(@PathVariable("menudId") String menudId,@PathVariable("type") String type) {
		ModuleDataAuthorizeLinkEntity linkDataEntity = linkDataService.getLinkDataEntityByMenuId(menudId,type);
		DataAuthorizeLinkForm linkForm = JsonUtil.getJsonToBean(linkDataEntity, DataAuthorizeLinkForm.class);
		return ActionResult.success(linkForm);
	}

	@ApiOperation("表名获取数据表字段")
	@GetMapping("/{linkId}/Tables/{tableName}/Fields/{menuType}/{dataType}")
	public ActionResult getTableInfoByTableName(@PathVariable("linkId") String linkId, @PathVariable("tableName") String tableName, @PathVariable("menuType") Integer menuType,@PathVariable("dataType") Integer dataType, Pagination pagination) throws Exception {
		List<DbFieldModel> data = dbTableService.getFieldList(linkId, tableName);
		List<DbFieldVO> vos = JsonUtil.getJsonToList(data, DbFieldVO.class);
		if (StringUtil.isNotEmpty(pagination.getKeyword())) {
			vos = vos.stream().filter(vo -> {
				boolean ensure;
				String fieldName = vo.getFieldName();
				fieldName = Optional.ofNullable(fieldName).orElse("");
				ensure = fieldName.contains(pagination.getKeyword()) || vo.getField().contains(pagination.getKeyword());
				return ensure;
			}).collect(Collectors.toList());
		}
		if (menuType==2 && dataType!=3){
			for (DbFieldVO vo : vos){
				String name = vo.getField().toLowerCase().replaceAll("f_", "");
				vo.setField(CaseFormat.LOWER_UNDERSCORE.to(CaseFormat.LOWER_CAMEL, name));
			}
		}
		List listPage = PageUtil.getListPage((int) pagination.getCurrentPage(), (int) pagination.getPageSize(), vos);
		PaginationVO paginationVO = JsonUtil.getJsonToBean(pagination, PaginationVO.class);
		paginationVO.setTotal(vos.size());
		return ActionResult.page(listPage,paginationVO);
	}
}

