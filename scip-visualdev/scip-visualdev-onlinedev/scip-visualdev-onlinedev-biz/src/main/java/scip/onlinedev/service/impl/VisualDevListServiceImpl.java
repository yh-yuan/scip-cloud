package scip.onlinedev.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import lombok.extern.slf4j.Slf4j;
import scip.base.DataSourceApi;
import scip.base.UserInfo;
import scip.base.model.ColumnDataModel;
import scip.engine.FlowTaskApi;
import scip.entity.FlowFormEntity;
import scip.exception.WorkFlowException;
import scip.form.FlowFormApi;
import scip.model.visualJson.FormDataModel;
import scip.base.model.Template6.ColumnListField;
import scip.base.model.VisualDevJsonModel;
import scip.base.model.advancedquery.OnlineDynamicSqlModel;
import scip.database.model.entity.DbLinkEntity;
import scip.database.model.superQuery.ConditionJsonModel;
import scip.database.model.superQuery.SuperQueryJsonModel;
import scip.database.util.ConnUtil;
import scip.database.util.DynamicDataSourceUtil;
import scip.engine.entity.FlowTaskEntity;
import scip.model.visualJson.FieLdsModel;
import scip.model.visualJson.TableModel;
import scip.model.visualJson.config.ConfigModel;
import scip.onlinedev.entity.VisualdevModelDataEntity;
import scip.onlinedev.mapper.VisualdevModelDataMapper;
import scip.onlinedev.mapper.VsiaulDevDataMapper;
import scip.onlinedev.model.OnlineDevListModel.VisualColumnSearchVO;
import scip.onlinedev.model.PaginationModel;
import scip.onlinedev.service.VisualDevListService;
import scip.onlinedev.util.AutoFeildsUtil;
import scip.onlinedev.util.OnlineDevDbUtil;
import scip.onlinedev.util.onlineDevUtil.*;
import scip.permission.AuthorizeApi;
import scip.permission.model.authorize.AuthorizeConditionModel;
import scip.permission.util.AuthorizeUtil;
import scip.util.*;
import scip.util.visiual.ScipKeyConsts;
import lombok.Cleanup;
import org.mybatis.dynamic.sql.*;
import org.mybatis.dynamic.sql.render.RenderingStrategies;
import org.mybatis.dynamic.sql.select.QueryExpressionDSL;
import org.mybatis.dynamic.sql.select.SelectModel;
import org.mybatis.dynamic.sql.select.join.EqualTo;
import org.mybatis.dynamic.sql.select.render.SelectStatementProvider;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.*;
import java.util.stream.Collectors;

/**
 *
 * 在线开发列表
 * @author scip
 * @version V1.0.0
 * @copyright scip
 *
 */
@Slf4j
@Service
public class VisualDevListServiceImpl extends ServiceImpl<VisualdevModelDataMapper, VisualdevModelDataEntity> implements VisualDevListService {
	@Autowired
	private DataSourceApi dataSourceApi;
	@Autowired
	private FlowTaskApi flowTaskApi;
	@Autowired
	private UserProvider userProvider;
	@Autowired
	private OnlineSwapDataUtils onlineSwapDataUtils;
	@Autowired
	private FlowFormDataUtil flowDataUtil;
	@Autowired
	private AuthorizeApi authorizeApi;
	@Autowired
	private AutoFeildsUtil autoFeildsUtil;
	@Autowired
	private VsiaulDevDataMapper flowFormDataMapper;
	@Autowired
	private OnlineDevDbUtil onlineDevDbUtil;
	@Autowired
	private FlowFormApi flowFormApi;
	@Autowired
	private AuthorizeUtil authorizeUtil;

	@Override
	public List<Map<String, Object>> getDataList(VisualDevJsonModel visualDevJsonModel, PaginationModel paginationModel) throws WorkFlowException {
		//当前用户信息
		UserInfo userInfo = userProvider.get();
		List<Map<String, Object>> realList;
		// 提取可视化开发模型中的列数据和表单数据
		ColumnDataModel columnDataModel = visualDevJsonModel.getColumnData();
		FormDataModel formDataModel = visualDevJsonModel.getFormData();
		// 将表单字段数据转换为列表
		List<FieLdsModel> fieLdsModels = JsonUtil.getJsonToList(formDataModel.getFields(), FieLdsModel.class);
		List<TableModel> visualTables = visualDevJsonModel.getVisualTables();
		// 获取主表信息
		TableModel mainTable = visualTables.stream().filter(vi -> vi.getTypeId().equals("1")).findFirst().orElse(null);
		List<VisualColumnSearchVO> searchVOList = new ArrayList<>();
		List<VisualColumnSearchVO> searchVOS = new ArrayList<>();
		//封装查询条件
		if (StringUtil.isNotEmpty(paginationModel.getQueryJson())){
			Map<String, Object> keyJsonMap = JsonUtil.stringToMap(paginationModel.getQueryJson());
			Object statusObject = keyJsonMap.getOrDefault("F_TabStatus", null);
			if(statusObject != null) {
				String status = statusObject.toString();
				if (status != null && status.equals("0")) {
					keyJsonMap.put("F_CreatorUserId", userInfo.getUserId());
				}
			}
			searchVOList= JsonUtil.getJsonToList(columnDataModel.getSearchList(),VisualColumnSearchVO.class);
			List<VisualColumnSearchVO> visualColumnSearchVOs = getSpecial(paginationModel.getMenuId());
			searchVOList.addAll(visualColumnSearchVOs);
			searchVOList =	searchVOList.stream().map(searchVO->{
				searchVO.setValue(keyJsonMap.get(searchVO.getVModel()));
				return searchVO;
			}).filter(vo->vo.getValue()!=null).collect(Collectors.toList());
			//左侧树查询
			boolean b =false;
			if (columnDataModel.getTreeRelation()!=null){
				b = keyJsonMap.keySet().stream().anyMatch(t -> t.equalsIgnoreCase(String.valueOf(columnDataModel.getTreeRelation())));
			}
			if (b && keyJsonMap.size()>searchVOList.size()){
				String relation =String.valueOf(columnDataModel.getTreeRelation());
				String treeDataSource = columnDataModel.getTreeDataSource();
				VisualColumnSearchVO vo =new VisualColumnSearchVO();
				//从列表控件中 赋予左侧树查询条件属性
				FieLdsModel fieLdsModel =autoFeildsUtil.getTreeRelationSearch(fieLdsModels,relation);
				vo.setConfig(Objects.nonNull(fieLdsModel) ? fieLdsModel.getConfig() : null);
				Boolean multiple = fieLdsModel.getMultiple();
				if (treeDataSource.equals("organize")){
					vo.setSearchType("1");
				}else {
					vo.setSearchType(multiple ? "2" :"1");
				}
				vo.setVModel(relation);
				vo.setValue(keyJsonMap.get(relation));
				searchVOList.add(vo);
			}
		}
		//递归处理控件
		List<FieLdsModel> fields = new ArrayList<>();
		OnlinePublicUtils.recursionFields(fields, fieLdsModels);
		visualDevJsonModel.setFormListModels(fields);
		//判断有无表
		if (visualTables.size()>0){

			//菜单id
			String moduleId = paginationModel.getMenuId();
			// 构建查询条件列表
			for (VisualColumnSearchVO vo : searchVOList){
				String vModel = vo.getVModel();
				if (vModel.startsWith("tableField")){
					vo.setField(vModel.substring(vModel.lastIndexOf("-")+1));
					vo.setTable(vo.getConfig().getRelationTable());
				} else if (vModel.contains("scip_")){
					String fieldName = vModel.substring(vModel.lastIndexOf("scip_" )).replace("scip_", "" );
					String tableName = vModel.substring(vModel.indexOf("_" ) + 1, vModel.lastIndexOf("_scip" ));
					vo.setTable(tableName);
					vo.setField(fieldName);
				} else {
					vo.setField(vModel);
					vo.setTable(mainTable.getTable());
				}
				searchVOS.add(vo);
			}
			// 根据表和查询条件获取数据列表
			realList = this.getListWithTable(visualDevJsonModel,paginationModel,userInfo,moduleId,searchVOS,null);
		}else{
			// 如果没有表格，直接获取数据
			realList =this.getWithoutTableData(visualDevJsonModel.getId());
			realList = this.getList(realList, searchVOS, paginationModel);
		}
		// 如果列表为空，直接返回
		if (realList.size()<1){
			return realList;
		}
		//编辑表格(行内编辑)
		boolean inlineEdit = columnDataModel.getType()!=null && columnDataModel.getType() == 4;

		//数据转换
		realList = onlineSwapDataUtils.getSwapList(realList, fields,visualDevJsonModel.getId(),inlineEdit,new ArrayList<>());

			//添加流程状态
		if(visualDevJsonModel.isFlowEnable()){
			FlowFormEntity info = flowFormApi.getById(visualDevJsonModel.getId());
			if (StringUtil.isEmpty(info.getFlowId())){
				throw new WorkFlowException("该功能未配置流程不可用!");
			}
					List<String> ids = realList.stream().map(i->i.get("id").toString()).collect(Collectors.toList());
					List<FlowTaskEntity> tasks = flowTaskApi.getTaskList(ids.toArray(new String[]{}));
					realList.stream().forEach(m->{
						String id = m.get("id").toString();
						m.put("flowState","");
						tasks.forEach(i->{
							if(i.getId().equals(id) || i.getProcessId().equals(id)){
								m.put("flowState", i.getStatus());
							}
						});
					});
		}
		// 处理主键策略，为每条数据添加或替换主键字段值
//		try {
//			Integer primaryKeyPolicy = formDataModel.getPrimaryKeyPolicy();
//			@Cleanup Connection connection = DynamicDataSourceUtil.getCurrentConnection();
//			String pkeyId = onlineDevDbUtil.getKey(connection, mainTable, primaryKeyPolicy);
//			realList.forEach(map -> {
//				// 尝试获取键名
//				Object value = map.getOrDefault(pkeyId, null);
//				if (value != null) {
//					map.put("id", value);
//				} else {
//					for (String key : map.keySet()) {
//						if (key.equalsIgnoreCase(pkeyId)) {
//							map.put("id", map.get(key));
//							break;
//						}
//					}
//				}
//			});
//		} catch (SQLException sqlException) {
//			sqlException.printStackTrace();
//		}
		return realList;
	}

	@Override
	public List<Map<String, Object>> getList(List<Map<String, Object>> noSwapDataList, List<VisualColumnSearchVO> searchVOList, PaginationModel paginationModel) {
		if (searchVOList.size() > 0) {
			//条件查询
			noSwapDataList = OnlineDevListUtils.getNoSwapList(noSwapDataList, searchVOList);
		}
		//排序
		if (noSwapDataList.size() > 0) {
			if (StringUtil.isNotEmpty(paginationModel.getSidx())) {
				//排序处理
				noSwapDataList.sort((o1, o2) -> {
					Map<String, Object> i1 = o1;
					Map<String, Object> i2 = o2;
					String s1 = String.valueOf(i1.get(paginationModel.getSidx()));
					String s2 = String.valueOf(i2.get(paginationModel.getSidx()));
					if ("desc".equalsIgnoreCase(paginationModel.getSort())) {
						return s2.compareTo(s1);
					} else {
						return s1.compareTo(s2);
					}
				});
			}

			long total = noSwapDataList.size();

			//数据分页
			noSwapDataList = PageUtil.getListPage((int) paginationModel.getCurrentPage(), (int) paginationModel.getPageSize(), noSwapDataList);
			noSwapDataList = paginationModel.setData(noSwapDataList, total);
		}
		return noSwapDataList;
	}

	@Override
	public List<Map<String,Object>> getWithoutTableData(String modelId) {
		QueryWrapper<VisualdevModelDataEntity> queryWrapper = new QueryWrapper<>();
		queryWrapper.lambda().eq(VisualdevModelDataEntity::getVisualDevId, modelId);
		List<VisualdevModelDataEntity> list = this.list(queryWrapper);
		List<Map<String,Object>> dataVoList = list.parallelStream().map(t -> {
			Map<String,Object> dataMap= JsonUtil.stringToMap(t.getData());
			dataMap.put("id",t.getId());
			return dataMap;
		}).collect(Collectors.toList());
		return dataVoList;
	}

	@Override
	public List<Map<String, Object>> getListWithTable(VisualDevJsonModel visualDevJsonModel, PaginationModel paginationModel,
																										UserInfo userInfo,String moduleId,List<VisualColumnSearchVO> searchVOList,List<String> columnPropList) {

		ColumnDataModel columnDataModel = visualDevJsonModel.getColumnData();
		List<Map<String,Object>> dataList = new ArrayList<>();

		//数据源
		DbLinkEntity linkEntity = dataSourceApi.getInfo(visualDevJsonModel.getDbLinkId());
	try {
		DynamicDataSourceUtil.switchToDataSource(linkEntity);
		@Cleanup Connection connection = ConnUtil.getConnOrDefault(linkEntity);
		List<TableModel> tableModelList = visualDevJsonModel.getVisualTables();

		//主表
		TableModel mainTable = tableModelList.stream().filter(t -> t.getTypeId().equals("1")).findFirst().orElse(null);

		List<ColumnListField> modelList = JsonUtil.getJsonToList(columnDataModel.getColumnList(), ColumnListField.class);

		FormDataModel formData = visualDevJsonModel.getFormData();
		List<FieLdsModel> jsonToList = JsonUtil.getJsonToList(formData.getFields(), FieLdsModel.class);
		//递归处理控件
		List<FieLdsModel> allFieLds = new ArrayList<>();
		OnlinePublicUtils.recursionFields(allFieLds, jsonToList);
		//列表中区别子表正则
		String reg = "^[scip_]\\S*_scip\\S*";

		//所有字段
		List<String> collect = columnPropList!=null ? columnPropList : modelList.stream().map(mode -> mode.getProp()).collect(Collectors.toList());

		Map<String,String> tableFieldAndTableName = new HashMap<>(8);
		Map<String,String> tableNameAndTableField = new HashMap<>(8);
		allFieLds.stream().filter(f->f.getConfig().getScipKey().equals(ScipKeyConsts.CHILD_TABLE)).forEach(f->{
			tableFieldAndTableName.put(f.getVModel(),f.getConfig().getTableName());
			tableNameAndTableField.put(f.getConfig().getTableName(),f.getVModel());
		});

		Integer primaryKeyPolicy = formData.getPrimaryKeyPolicy();
		String pkeyId = flowDataUtil.getKey(connection, mainTable.getTable(),primaryKeyPolicy);

		List<OnlineDynamicSqlModel> sqlModelList = new ArrayList<>();
		//根据表字段创建sqltable
		for (TableModel model : tableModelList){
			OnlineDynamicSqlModel sqlModel = new OnlineDynamicSqlModel();
			sqlModel.setSqlTable(SqlTable.of(model.getTable()));
			sqlModel.setTableName(model.getTable());
			if (model.getTypeId().equals("1")){
				sqlModel.setMain(true);
			} else {
				sqlModel.setForeign(model.getTableField());
				sqlModel.setRelationKey(model.getRelationField());
				sqlModel.setMain(false);
			}
			sqlModelList.add(sqlModel);
		}

		OnlineProductSqlUtils.getColumnListSql(sqlModelList, visualDevJsonModel, collect, linkEntity);
		//主表
		OnlineDynamicSqlModel mainSqlModel = sqlModelList.stream().filter(OnlineDynamicSqlModel::isMain).findFirst().orElse(null);
		//非主表
		List<OnlineDynamicSqlModel> dycList = sqlModelList.stream().filter(dyc -> !dyc.isMain()).collect(Collectors.toList());
		List<BasicColumn> sqlColumns = new ArrayList<>();
		for (OnlineDynamicSqlModel dynamicSqlModel : sqlModelList) {
			List<BasicColumn> basicColumns = Optional.ofNullable(dynamicSqlModel.getColumns()).orElse(new ArrayList<>());
			sqlColumns.addAll(basicColumns);
		}
		QueryExpressionDSL<SelectModel> from = SqlBuilder.select(sqlColumns).from(mainSqlModel.getSqlTable());

		if (dycList.size()>0){
			for (OnlineDynamicSqlModel sqlModel : dycList){
				String relationKey = primaryKeyPolicy == 2 ? pkeyId : sqlModel.getRelationKey();
				from.leftJoin(sqlModel.getSqlTable()).on(sqlModel.getSqlTable().column(sqlModel.getForeign()), new EqualTo(mainSqlModel.getSqlTable().column(relationKey)));
			}
		}
		QueryExpressionDSL<SelectModel>.QueryExpressionWhereBuilder where = from.where();
		if (searchVOList.size()>0){
			//查询条件sql
			OnlineProductSqlUtils.getConditionSql(where, linkEntity, searchVOList, sqlModelList);
		}

		//数据权限
		if (columnDataModel.getUseDataPermission() != null && columnDataModel.getUseDataPermission()){
			//数据权限
			if (!userInfo.getIsAdministrator()) {
				AuthorizeConditionModel conditionModel = new AuthorizeConditionModel();
				conditionModel.setTableName(null);
				conditionModel.setModuleId(moduleId);
				conditionModel.setFormS(where);
				conditionModel.setSqlModelList(sqlModelList);
				QueryExpressionDSL<SelectModel>.QueryExpressionWhereBuilder conditionSql
						= authorizeUtil.getConditionSql(conditionModel);
				if (conditionSql == null){
					//未分配方案不显示数据
					return new ArrayList<>();
				}
				where = conditionSql;
			}
		}

		//高级查询
		String matchLogic = "";
		List<ConditionJsonModel> superQueryList = new ArrayList<>();
		if (StringUtil.isNotEmpty(paginationModel.getSuperQueryJson())){
			SuperQueryJsonModel superQueryJsonModel = JsonUtil.getJsonToBean(paginationModel.getSuperQueryJson(),SuperQueryJsonModel.class);
			matchLogic = superQueryJsonModel.getMatchLogic();
			superQueryList = JsonUtil.getJsonToList(superQueryJsonModel.getConditionJson(), ConditionJsonModel.class);
			superQueryList.stream().forEach(sup->{
				FieLdsModel fieLdsModel = JsonUtil.getJsonToBean(sup.getAttr(), FieLdsModel.class);
				sup.setTableName(fieLdsModel.getConfig().getRelationTable());
				String field = sup.getField();
				String mastKey = fieLdsModel.getConfig().getScipKey();
				if (field.toLowerCase().contains("tablefield")){
					String substring = field.substring(field.lastIndexOf("-") + 1);
					String tableField = field.substring(0,field.indexOf("-"));
					sup.setField(substring);
					sup.setTableName(tableFieldAndTableName.get(tableField));
				} else if (StringUtil.isEmpty(sup.getTableName())){
					sup.setTableName(mainTable.getTable());
				}

				if(mastKey.equals(ScipKeyConsts.CHECKBOX) ||  mastKey.equals(ScipKeyConsts.ADDRESS)
						|| mastKey.equals(ScipKeyConsts.CASCADER) || mastKey.equals(ScipKeyConsts.COMSELECT)){
					 fieLdsModel.setMultiple(true);
				}
				if (fieLdsModel.getMultiple() && StringUtil.isEmpty(sup.getFieldValue())){
					sup.setFieldValue("[]");
				}
			});
			 OnlineProductSqlUtils.getSuperSql(where,superQueryList,matchLogic,sqlModelList);
		}

		//排序
		String sort = StringUtil.isNotEmpty(paginationModel.getSort()) ? paginationModel.getSort() : "ASC" ;
		String sidx= StringUtil.isNotEmpty(paginationModel.getSidx()) ?  paginationModel.getSidx() : pkeyId;
		String sortTableName;
		String sortField;
		if (sidx.matches(reg)){
			sortField = sidx.substring(sidx.lastIndexOf("scip_" )).replace("scip_", "" );
			sortTableName = sidx.substring(sidx.indexOf("_" ) + 1, sidx.lastIndexOf("_scip" ));
		} else {
			sortTableName = mainTable.getTable();
			sortField = sidx;
		}
		SqlColumn<Object> sortCol = SqlTable.of(sortTableName).column(sortField);
		SortSpecification sortSpecification = SqlBuilder.sortColumn(sortTableName, sortCol);
		if (sort.equalsIgnoreCase("ASC")){
			where.orderBy(sortSpecification);
		} else {
			where.orderBy(sortSpecification.descending());
		}

//		 2024/10/15 注释由于oracle groupby无效
//		 GROUP BY
//			base_tenant.f_id
//		> ORA-00979: not a GROUP BY expression
		String databaseProductName = connection.getMetaData().getDatabaseProductName().trim();
	//	if (databaseProductName.contains("SQL Server") || databaseProductName.contains("DM DBMS")){
		if (databaseProductName.contains("SQL Server")) {
			List<BasicColumn> groupBySqlTable = OnlineProductSqlUtils.getGroupBySqlTable(sqlModelList, visualDevJsonModel, collect);
			groupBySqlTable.add(SqlTable.of(mainTable.getTable()).column(pkeyId));
			where.groupBy(groupBySqlTable);
		} else {
			where.groupBy(SqlTable.of(mainTable.getTable()).column(pkeyId));
		}

		// 1导出全部 0导出当前页 null 列表分页
		if (paginationModel.getDataType() == null){
			PageHelper.startPage((int) paginationModel.getCurrentPage(), (int) paginationModel.getPageSize(), true);
		}else if ("0".equals(paginationModel.getDataType())){
			//where.limit(paginationModel.getPageSize()).offset((paginationModel.getCurrentPage()-1) * paginationModel.getPageSize());
			PageHelper.startPage((int) paginationModel.getCurrentPage(), (int) paginationModel.getPageSize(), false);
		}

		SelectStatementProvider render = where.build().render(RenderingStrategies.MYBATIS3);
		System.out.println("查询数据sql: " + render.getSelectStatement());
		log.info("查询数据sql: " + render.getSelectStatement());
		dataList = flowFormDataMapper.selectManyMappedRows(render);

		String finalPkeyId = pkeyId;
		// 2024/10/15修改 finalPkeyId是小写无法匹配大写字段
//		List<String> idStringList = dataList.stream().map(m -> m.get(finalPkeyId).toString()).distinct().collect(Collectors.toList());
		List<String> idStringList =dataList.stream().map(m->{
	      Object value=  m.get(finalPkeyId);
	      if (Objects.isNull(value)) {
			  m.get(finalPkeyId.toUpperCase());
		  }
			return  Objects.isNull(value)?"": value.toString();
		}).distinct().collect(Collectors.toList());;
		if (idStringList.size()>0){
			//处理子表
			List<String> tableFields = collect.stream().filter(c -> c.toLowerCase().contains("tablefield")).collect(Collectors.toList());
			List<TableModel> childTableModels = tableModelList.stream().filter(t -> t.getTypeId().equals("0")).collect(Collectors.toList());

			Map<String, List<String>> tableMap = tableFields.stream().collect(Collectors.groupingBy(t -> t.substring(0, t.lastIndexOf("-"))));
			for (TableModel tableModel : childTableModels){
				String table = tableModel.getTable();
				String tableField = tableNameAndTableField.get(table);
				String fogID = tableModel.getTableField();
				List<String> childFields = tableMap.get(tableField);
			if (childFields!=null){
				OnlineDynamicSqlModel onlineDynamicSqlModel = sqlModelList.stream().filter(s -> s.getTableName().equalsIgnoreCase(table)).findFirst().orElse(null);
				SqlTable childSqlTable = onlineDynamicSqlModel.getSqlTable();
				List<BasicColumn> childSqlColumns = new ArrayList<>();
				for (String c : childFields){
					String childT = c.substring(0, c.lastIndexOf("-"));
					String childF = c.substring(c.lastIndexOf("-")+ 1);
					childSqlColumns.add(childSqlTable.column(childF));
				}
				childSqlColumns.add(childSqlTable.column(fogID));
				QueryExpressionDSL<SelectModel>.QueryExpressionWhereBuilder childWhere = SqlBuilder.select(childSqlColumns).from(childSqlTable).where();
				childWhere.and(childSqlTable.column(fogID),SqlBuilder.isIn(idStringList));
				if (superQueryList.size()>0){
					List<ConditionJsonModel> childSuperQueryList = superQueryList.stream().filter(sup -> sup.getTableName().equals(table)).collect(Collectors.toList());
					OnlineProductSqlUtils.getSuperSql(childWhere,childSuperQueryList, matchLogic,sqlModelList);
				}
				if (searchVOList.size()>0){
					List<VisualColumnSearchVO> childSearchList = searchVOList.stream().filter(se -> se.getTable().equals(table)).collect(Collectors.toList());
					OnlineProductSqlUtils.getConditionSql(childWhere, linkEntity, childSearchList, sqlModelList);
				}
				//子表数据权限
				if (columnDataModel.getUseDataPermission()!=null && columnDataModel.getUseDataPermission()) {
					AuthorizeConditionModel conditionModel = new AuthorizeConditionModel();
					conditionModel.setTableName(table);
					conditionModel.setModuleId(moduleId);
					conditionModel.setFormS(childWhere);
					conditionModel.setSqlModelList(sqlModelList);
					QueryExpressionDSL<SelectModel>.QueryExpressionWhereBuilder conditionSql = authorizeUtil.getConditionSql(conditionModel);
					if (conditionSql!= null){
						childWhere = conditionSql;
					}
				}

				SelectStatementProvider childRender = childWhere.build().render(RenderingStrategies.MYBATIS3);
				List<Map<String, Object>> mapList = flowFormDataMapper.selectManyMappedRows(childRender);
				Map<String, List<Map<String, Object>>> idMap = mapList.stream().collect(Collectors.groupingBy(m -> m.get(fogID).toString()));

				for (Map<String,Object> m : dataList){
					String s = m.get(pkeyId).toString();
					Map<String,Object> valueMap = new HashMap<>();
					valueMap.put(tableField,idMap.get(s));
					m.putAll(valueMap);
				}
			}
			}
		}else {
			return new ArrayList<>();
		}
			dataList.stream().forEach(data ->  {
				data.put("id",String.valueOf(data.get(finalPkeyId)));
			});

			PageInfo pageInfo = new PageInfo(dataList);
			paginationModel.setTotal(pageInfo.getTotal());
			paginationModel.setCurrentPage(pageInfo.getPageNum());

		} catch (Exception e) {
		    log.error(e.getMessage());
			e.printStackTrace();
		} finally {
		DynamicDataSourceUtil.clearSwitchDataSource();
	}
		return dataList;
	}

	@Override
	public List<Map<String, Object>> getRelationFormList(VisualDevJsonModel visualDevJsonModel, PaginationModel paginationModel) {
		FormDataModel formData = visualDevJsonModel.getFormData();
		List<String> collect= Arrays.asList(paginationModel.getColumnOptions().split(","));
		List<FieLdsModel> fieLdsModels = JsonUtil.getJsonToList(formData.getFields(), FieLdsModel.class);

		List<FieLdsModel> mainFieldModelList = new ArrayList<>();


		List<Map<String, Object>> noSwapDataList = new ArrayList<>();
		List<VisualColumnSearchVO> searchVOList = new ArrayList<>();
		//列表中区别子表正则
		String reg = "^[scip_]\\S*_scip\\S*";
		//查询的关键字
		String keyword = paginationModel.getKeyword();
		//判断有无表
		if (visualDevJsonModel.getVisualTables().size()>0){
			try{
				List<TableModel> tableModelList = JsonUtil.getJsonToList(visualDevJsonModel.getVisualTables(),TableModel.class);


				OnlinePublicUtils.recursionFields(mainFieldModelList, fieLdsModels);

				//主表
				TableModel mainTable = tableModelList.stream().filter(t -> t.getTypeId().equals("1")).findFirst().orElse(null);

				DbLinkEntity linkEntity = dataSourceApi.getInfo(visualDevJsonModel.getDbLinkId());

				List<OnlineDynamicSqlModel> sqlModelList = new ArrayList<>();
				//根据表字段创建sqltable
				for (TableModel model : tableModelList){
					OnlineDynamicSqlModel sqlModel = new OnlineDynamicSqlModel();
					sqlModel.setSqlTable(SqlTable.of(model.getTable()));
					sqlModel.setTableName(model.getTable());
					if (model.getTypeId().equals("1")){
						sqlModel.setMain(true);
					} else {
						sqlModel.setForeign(model.getTableField());
						sqlModel.setRelationKey(model.getRelationField());
						sqlModel.setMain(false);
					}
					sqlModelList.add(sqlModel);
				}

				//判断是否分页
				Boolean isPage = paginationModel.getPageSize()>500 ? false : true;
				OnlineProductSqlUtils.getColumnListSql(sqlModelList, visualDevJsonModel, collect, linkEntity);
				DynamicDataSourceUtil.switchToDataSource(linkEntity);
				@Cleanup Connection connection = ConnUtil.getConnOrDefault(linkEntity);
				//主表
				OnlineDynamicSqlModel mainSqlModel = sqlModelList.stream().filter(OnlineDynamicSqlModel::isMain).findFirst().orElse(null);
				//非主表
				List<OnlineDynamicSqlModel> dycList = sqlModelList.stream().filter(dyc -> !dyc.isMain()).collect(Collectors.toList());
				List<BasicColumn> sqlColumns = new ArrayList<>();
				for (OnlineDynamicSqlModel dynamicSqlModel : sqlModelList) {
					List<BasicColumn> basicColumns = Optional.ofNullable(dynamicSqlModel.getColumns()).orElse(new ArrayList<>());
					sqlColumns.addAll(basicColumns);
				}
				QueryExpressionDSL<SelectModel> from = SqlBuilder.select(sqlColumns).from(mainSqlModel.getSqlTable());

				if (dycList.size()>0){
					for (OnlineDynamicSqlModel sqlModel : dycList){
						from.leftJoin(sqlModel.getSqlTable()).on(sqlModel.getSqlTable().column(sqlModel.getForeign()), new EqualTo(mainSqlModel.getSqlTable().column(sqlModel.getRelationKey())));
					}
				}
				QueryExpressionDSL<SelectModel>.QueryExpressionWhereBuilder where = from.where();

				//第一种 有关键字查询并且分页的查询
				if (StringUtil.isNotEmpty(keyword) && isPage) {
					//只取 单行 多行可输入的值
					for (FieLdsModel fieldsModel : mainFieldModelList){
						if (fieldsModel.getVModel()!=null){
							boolean b = collect.stream().anyMatch(c ->
									fieldsModel.getVModel().equalsIgnoreCase(c)
											&& (fieldsModel.getConfig().getScipKey().equals(ScipKeyConsts.COM_INPUT)
											|| fieldsModel.getConfig().getScipKey().equals(ScipKeyConsts.TEXTAREA)));
							//组装为查询条件
							if (b){
								VisualColumnSearchVO vo =new VisualColumnSearchVO();
								vo.setSearchType("2");
								vo.setVModel(fieldsModel.getVModel());
								vo.setValue(keyword);
								vo.setConfig(fieldsModel.getConfig());
								Boolean multiple = fieldsModel.getMultiple();
								vo.setMultiple(multiple);
								searchVOList.add(vo);
							}
						}
					}
					if (searchVOList.size()>0){
							OnlineProductSqlUtils.getConditionSql(where,linkEntity,searchVOList,sqlModelList);
					}
				}

				String pkeyId = flowDataUtil.getKey(connection, mainTable.getTable(),visualDevJsonModel.getFormData().getPrimaryKeyPolicy());
				//排序
				String sort = StringUtil.isNotEmpty(paginationModel.getSort()) ? paginationModel.getSort() : "ASC" ;
				String sidx= StringUtil.isNotEmpty(paginationModel.getSidx()) ?  paginationModel.getSidx() : pkeyId;
				String sortTableName;
				String sortField;
				if (sidx.matches(reg)){
					sortField = sidx.substring(sidx.lastIndexOf("scip_" )).replace("scip_", "" );
					sortTableName = sidx.substring(sidx.indexOf("_" ) + 1, sidx.lastIndexOf("_scip" ));
				} else {
					sortTableName = mainTable.getTable();
					sortField = sidx;
				}
				SqlColumn<Object> sortCol = SqlTable.of(sortTableName).column(sortField);
				if (sort.equalsIgnoreCase("ASC")){
					where.orderBy(sortCol);
				} else {
					where.orderBy(sortCol.descending());
				}

				String databaseProductName = connection.getMetaData().getDatabaseProductName().trim();
				if (databaseProductName.contains("SQL Server") || databaseProductName.contains("DM DBMS")){
					List<BasicColumn> groupBySqlTable = OnlineProductSqlUtils.getGroupBySqlTable(sqlModelList, visualDevJsonModel, collect);
					groupBySqlTable.add(SqlTable.of(mainTable.getTable()).column(pkeyId));
					where.groupBy(groupBySqlTable);
				} else {
					where.groupBy(SqlTable.of(mainTable.getTable()).column(pkeyId));
				}

				//是否导出全部数据(是否分页)
				PageHelper.startPage((int) paginationModel.getCurrentPage(), (int) paginationModel.getPageSize());
//				where.limit(paginationModel.getPageSize()).offset((paginationModel.getCurrentPage()-1) * paginationModel.getPageSize());
				SelectStatementProvider render = where.build().render(RenderingStrategies.MYBATIS3);
				List<Map<String,Object>> dataList = flowFormDataMapper.selectManyMappedRows(render);

				noSwapDataList = dataList.stream().map(data ->  {
					data.put("id",String.valueOf(data.get(pkeyId)));
					return data;
				}).collect(Collectors.toList());

				//第二种 有关键字不分页
				if (StringUtil.isNotEmpty(keyword) && !isPage){
					for (FieLdsModel fieldsModel : mainFieldModelList){
						if (fieldsModel.getVModel()!=null){
							boolean b = collect.stream().anyMatch(c ->
									fieldsModel.getVModel().equalsIgnoreCase(c)
							);
							//组装为查询条件
							if (b){
								VisualColumnSearchVO vo =new VisualColumnSearchVO();
								vo.setSearchType("2");
								vo.setVModel(fieldsModel.getVModel());
								vo.setValue(keyword);
								vo.setConfig(fieldsModel.getConfig());
								Boolean multiple = fieldsModel.getMultiple();
								vo.setMultiple(multiple);
								searchVOList.add(vo);
							}
						}
					}
					noSwapDataList = onlineSwapDataUtils.getSwapList(noSwapDataList, mainFieldModelList,visualDevJsonModel.getId(),false,new ArrayList<>());

					noSwapDataList= RelationFormUtils.getRelationListByKeyword(noSwapDataList, searchVOList);
				}else {
					noSwapDataList = onlineSwapDataUtils.getSwapList(noSwapDataList, mainFieldModelList,visualDevJsonModel.getId(),false,new ArrayList<>());
				}
			} catch (Exception e) {
				e.printStackTrace();
			} finally {
				DynamicDataSourceUtil.clearSwitchDataSource();
			}
		}
		if (noSwapDataList.size()<1){
			return new ArrayList<>();
		}
		return noSwapDataList;
	}

	private List<VisualColumnSearchVO> getSpecial(String moduleId) {
		List<VisualColumnSearchVO> visualColumnSearchVOs = new ArrayList<>();
		ConfigModel configModel = new ConfigModel();
		configModel.setLabel("标签");
		configModel.setShowLabel(false);
		configModel.setTag("el-input");
		configModel.setTagIcon("icon-jk icon-jk-generator-input");
		configModel.setRequired(true);
		configModel.setUnique(false);
		configModel.setLayout("colFormItem");
		configModel.setSpan(12);
		VisualColumnSearchVO visualColumnSearchVO = new VisualColumnSearchVO();
		visualColumnSearchVO.setSearchType("2");
		visualColumnSearchVO.setVModel("F_TabStatus");
		visualColumnSearchVO.setValue("");
		visualColumnSearchVO.setConfig(configModel);
		visualColumnSearchVOs.add(visualColumnSearchVO);
		ConfigModel configModelUserId = new ConfigModel();
		configModelUserId.setLabel("标签");
		configModelUserId.setShowLabel(false);
		configModelUserId.setTag("el-input");
		configModelUserId.setTagIcon("icon-jk icon-jk-generator-input");
		configModelUserId.setRequired(true);
		configModelUserId.setUnique(false);
		configModelUserId.setLayout("colFormItem");
		configModelUserId.setSpan(12);
		VisualColumnSearchVO visualColumnSearchVOUserId = new VisualColumnSearchVO();
		visualColumnSearchVOUserId.setSearchType("2");
		visualColumnSearchVOUserId.setVModel("F_CreatorUserId");
		visualColumnSearchVOUserId.setValue("");
		visualColumnSearchVOUserId.setConfig(configModel);
		visualColumnSearchVOs.add(visualColumnSearchVOUserId);
		return visualColumnSearchVOs;
	}

}
