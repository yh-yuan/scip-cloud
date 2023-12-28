package scip.base.service.impl;


import com.alibaba.fastjson.JSONArray;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import scip.base.util.VisualDevTableCre;
import scip.database.util.TenantDataSourceUtil;
import scip.form.FlowFormApi;
import scip.model.form.VisualTableModel;
import scip.model.visualJson.FormCloumnUtil;
import scip.model.visualJson.FormDataModel;
import scip.base.util.ConcurrencyVisualUtils;
import scip.model.visualJson.TableModel;
import scip.exception.WorkFlowException;
import scip.model.visualJson.analysis.FormAllModel;
import scip.model.visualJson.analysis.RecursionForm;
import scip.model.visualJson.FieLdsModel;
import scip.util.*;
import scip.base.mapper.VisualdevMapper;
import scip.base.service.VisualdevService;
import scip.base.entity.VisualdevEntity;
import scip.base.model.PaginationVisualdev;
import scip.util.visiual.ScipKeyConsts;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 可视化开发功能表
 *
 * @author scip
 * @version V1.0.0
 * @copyright scip
 *
 */
@Service
public class VisualdevServiceImpl extends ServiceImpl<VisualdevMapper, VisualdevEntity> implements VisualdevService {

	@Autowired
	private ConcurrencyVisualUtils concurrencyVisualUtils;
	@Autowired
	private UserProvider userProvider;
	@Autowired
	private VisualDevTableCre visualDevTableCre;
	@Autowired
	private FlowFormApi flowFormApi;

	@Override
	public List<VisualdevEntity> getList(PaginationVisualdev paginationVisualdev) {
		// 定义变量判断是否需要使用修改时间倒序
		boolean flag = false;
		QueryWrapper<VisualdevEntity> queryWrapper = new QueryWrapper<>();
		if (!StringUtil.isEmpty(paginationVisualdev.getKeyword())) {
			flag = true;
			queryWrapper.lambda().like(VisualdevEntity::getFullName, paginationVisualdev.getKeyword());
		}
		queryWrapper.lambda().eq(VisualdevEntity::getType, paginationVisualdev.getType());
		if (StringUtil.isNotEmpty(paginationVisualdev.getCategory())) {
			flag = true;
			queryWrapper.lambda().eq(VisualdevEntity::getCategory, paginationVisualdev.getCategory());
		}
		// 排序
		queryWrapper.lambda().orderByAsc(VisualdevEntity::getSortCode).orderByDesc(VisualdevEntity::getCreatorTime);
		if (flag) {
			queryWrapper.lambda().orderByDesc(VisualdevEntity::getLastModifyTime);
		}
		Page<VisualdevEntity> page = new Page<>(paginationVisualdev.getCurrentPage(), paginationVisualdev.getPageSize());
		IPage<VisualdevEntity> userPage = this.page(page, queryWrapper);
		return paginationVisualdev.setData(userPage.getRecords(), page.getTotal());
	}


	@Override
	public List<VisualdevEntity> getList() {
		QueryWrapper<VisualdevEntity> queryWrapper = new QueryWrapper<>();
		queryWrapper.lambda().orderByAsc(VisualdevEntity::getSortCode).orderByDesc(VisualdevEntity::getCreatorTime);
		return this.list(queryWrapper);
	}

	@Override
	public VisualdevEntity getInfo(String id) {
		QueryWrapper<VisualdevEntity> queryWrapper = new QueryWrapper<>();
		queryWrapper.lambda().eq(VisualdevEntity::getId, id);
		return this.getOne(queryWrapper);
	}


	@Override
	public Boolean create(VisualdevEntity entity) {
		if (StringUtil.isEmpty(entity.getId())) {
			entity.setId(RandomUtil.uuId());
		}

		FormDataModel formDataModel = JsonUtil.getJsonToBean(entity.getFormData(), FormDataModel.class);
		if (formDataModel != null) {
			//是否开启安全锁
			Boolean concurrencyLock = formDataModel.getConcurrencyLock();
			int primaryKeyPolicy = formDataModel.getPrimaryKeyPolicy();

			//判断是否要创表
			List<TableModel> tableModels = JsonUtil.getJsonToList(entity.getVisualTables(), TableModel.class);

			//有表
			if (tableModels.size() > 0) {
				List<TableModel> visualTables = JsonUtil.getJsonToList(entity.getVisualTables(), TableModel.class);
				TableModel mainTable = visualTables.stream().filter(f -> f.getTypeId().equals("1" )).findFirst().orElse(null);
				//在主表创建锁字段
				try {
					if (concurrencyLock) {
						concurrencyVisualUtils.createVersion(mainTable.getTable(), entity.getDbLinkId());
					}
					if (primaryKeyPolicy == 2) {
						concurrencyVisualUtils.createFlowTaskId(mainTable.getTable(), entity.getDbLinkId());
					}
				} catch (Exception e) {
					e.printStackTrace();
					System.out.println("创建锁字段失败" );
					e.printStackTrace();
				}
			}
		}
		entity.setCreatorUser(userProvider.get().getUserId());
		entity.setSortCode(RandomUtil.parses());
		return this.save(entity);
	}

	@Override
	public boolean update(String id, VisualdevEntity entity) throws WorkFlowException {
		entity.setId(id);
		entity.setLastModifyUser(userProvider.get().getUserId());
		return this.updateById(entity);
	}

	@Override
	public void delete(VisualdevEntity entity) throws WorkFlowException {
		if (entity != null) {
			//删除表单
			flowFormApi.remobeById(entity.getId());
			List<String> ids = new ArrayList<>();
			ids.add(entity.getId());
			this.removeByIds(ids);
		}
	}

	@Override
	public Integer getObjByEncode(String encode, Integer type) {
		QueryWrapper<VisualdevEntity> visualWrapper = new QueryWrapper<>();
		visualWrapper.lambda().eq(VisualdevEntity::getEnCode, encode).eq(VisualdevEntity::getType, type);
		Integer count = (int) this.count(visualWrapper);
		return count;
	}

	@Override
	public Integer getCountByName(String name, Integer type) {
		QueryWrapper<VisualdevEntity> visualWrapper = new QueryWrapper<>();
		visualWrapper.lambda().eq(VisualdevEntity::getFullName, name).eq(VisualdevEntity::getType, type);
		Integer count = (int) this.count(visualWrapper);
		return count;
	}

	@Override
	public void createTable(VisualdevEntity entity) throws WorkFlowException {
		boolean isTenant = TenantDataSourceUtil.isTenantColumn();
		FormDataModel formDataModel = JsonUtil.getJsonToBean(entity.getFormData(), FormDataModel.class);
		//是否开启安全锁
		Boolean concurrencyLock = formDataModel.getConcurrencyLock();
		int primaryKeyPolicy = formDataModel.getPrimaryKeyPolicy();

		Map<String, Object> formMap = JsonUtil.stringToMap(entity.getFormData());
		List<FieLdsModel> list = JsonUtil.getJsonToList(formMap.get("fields" ), FieLdsModel.class);
		JSONArray formJsonArray = JsonUtil.getJsonToJsonArray(String.valueOf(formMap.get("fields" )));
		List<TableModel> visualTables = JsonUtil.getJsonToList(entity.getVisualTables(), TableModel.class);

		List<FormAllModel> formAllModel = new ArrayList<>();
		RecursionForm recursionForm = new RecursionForm();
		recursionForm.setTableModelList(visualTables);
		recursionForm.setList(list);
		FormCloumnUtil.recursionForm(recursionForm, formAllModel);

		String tableName = "mt" + RandomUtil.uuId();

		String dbLinkId = entity.getDbLinkId();
		VisualTableModel model = new VisualTableModel(formJsonArray, formAllModel, tableName, dbLinkId, entity.getFullName(), concurrencyLock, primaryKeyPolicy);
		List<TableModel> tableModelList = visualDevTableCre.tableList(model);

		if (formDataModel != null) {
			try {
				TableModel mainTable = visualTables.stream().filter(f -> f.getTypeId().equals("1" )).findFirst().orElse(null);
				if (concurrencyLock) {
					//在主表创建锁字段
					concurrencyVisualUtils.createVersion(mainTable.getTable(), entity.getDbLinkId());
				}
				if (formDataModel.getPrimaryKeyPolicy() == 2) {
					concurrencyVisualUtils.createFlowTaskId(mainTable.getTable(), entity.getDbLinkId());
				}
				if (isTenant) {
					for (TableModel tableModel : visualTables) {
						concurrencyVisualUtils.createTenantId(tableModel.getTable(), entity.getDbLinkId());
					}
				}
			} catch (Exception e) {
				e.printStackTrace();
			}
		}
		formMap.put("fields" , formJsonArray);
		//更新
		entity.setFormData(JsonUtil.getObjectToString(formMap));
		entity.setVisualTables(JsonUtil.getObjectToString(tableModelList));
	}

	@Override
	public Map<String, String> getTableNameToKey(String modelId) {
		Map<String, String> childKeyMap = new HashMap<>();
		VisualdevEntity info = this.getInfo(modelId);
		FormDataModel formDataModel = JsonUtil.getJsonToBean(info.getFormData(), FormDataModel.class);
		List<FieLdsModel> fieLdsModels = JsonUtil.getJsonToList(formDataModel.getFields(), FieLdsModel.class);
		List<FieLdsModel> childFields = fieLdsModels.stream().filter(f -> ScipKeyConsts.CHILD_TABLE.equals(f.getConfig().getScipKey())).collect(Collectors.toList());
		childFields.stream().forEach(c ->
				childKeyMap.put(c.getConfig().getTableName().toLowerCase(), c.getVModel())
		);
		return childKeyMap;
	}
}
