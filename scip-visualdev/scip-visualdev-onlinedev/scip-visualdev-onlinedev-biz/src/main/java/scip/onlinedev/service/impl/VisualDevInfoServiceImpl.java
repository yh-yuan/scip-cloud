package scip.onlinedev.service.impl;

import cn.hutool.core.util.ObjectUtil;
import scip.base.DataSourceApi;
import scip.base.entity.VisualdevEntity;
import scip.database.util.ConnUtil;
import scip.database.util.DynamicDataSourceUtil;
import scip.model.visualJson.FormCloumnUtil;
import scip.model.visualJson.FormDataModel;
import scip.model.visualJson.TableModel;
import scip.database.model.entity.DbLinkEntity;
import scip.model.visualJson.analysis.*;
import scip.onlinedev.mapper.VsiaulDevDataMapper;
import scip.onlinedev.model.VisualdevModelDataInfoVO;
import scip.model.visualJson.FieLdsModel;
import scip.model.visualJson.props.PropsBeanModel;
import scip.onlinedev.service.VisualDevInfoService;
import scip.onlinedev.util.onlineDevUtil.OnlineDevInfoUtils;
import scip.onlinedev.util.onlineDevUtil.OnlinePublicUtils;
import scip.onlinedev.util.onlineDevUtil.OnlineSwapDataUtils;
import scip.util.FlowFormDataUtil;
import scip.util.JsonUtil;
import scip.util.JsonUtilEx;
import scip.util.StringUtil;
import lombok.Cleanup;
import org.mybatis.dynamic.sql.BasicColumn;
import org.mybatis.dynamic.sql.SqlBuilder;
import org.mybatis.dynamic.sql.SqlTable;
import org.mybatis.dynamic.sql.render.RenderingStrategies;
import org.mybatis.dynamic.sql.select.render.SelectStatementProvider;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.sql.Connection;
import java.util.*;
import java.util.stream.Collectors;


/**
 *
 *
 * @author scip
 * @version V1.0.0
 * @copyright scip
 *
 */
@Service
public class VisualDevInfoServiceImpl implements VisualDevInfoService {

	@Autowired
	private DataSourceApi dataSourceApi;
	@Autowired
	private OnlineDevInfoUtils onlineDevInfoUtils;
	@Autowired
	private VsiaulDevDataMapper visualDataMapper;
	@Autowired
	private OnlineSwapDataUtils onlineSwapDataUtils;
	@Autowired
	private FlowFormDataUtil flowDataUtil;

	@Override
	public VisualdevModelDataInfoVO getEditDataInfo(String id, VisualdevEntity visualdevEntity) {
		VisualdevModelDataInfoVO vo = new VisualdevModelDataInfoVO();
		Map<String,Object> allDataMap = new HashMap<>();

		FormDataModel formData = JsonUtil.getJsonToBean(visualdevEntity.getFormData(), FormDataModel.class);
		//是否开启并发锁
		String version = "";
		if (formData.getConcurrencyLock()){
			//查询
			version = "f_version";
		}

		Integer primaryKeyPolicy = formData.getPrimaryKeyPolicy();
		boolean isSnowFlake = primaryKeyPolicy==1;

		List<FieLdsModel> list = JsonUtil.getJsonToList(formData.getFields(), FieLdsModel.class);
		List<TableModel> tableModelList = JsonUtil.getJsonToList(visualdevEntity.getVisualTables(),TableModel.class);
		RecursionForm recursionForm =new RecursionForm();
		recursionForm.setList(list);
		recursionForm.setTableModelList(tableModelList);
		List<FormAllModel> formAllModel = new ArrayList<>();
		FormCloumnUtil.recursionForm(recursionForm, formAllModel);
		//form的属性
		List<FormAllModel> mast = formAllModel.stream().filter(t -> FormEnum.mast.getMessage().equals(t.getScipKey())).collect(Collectors.toList());
		List<FormAllModel> table = formAllModel.stream().filter(t -> FormEnum.table.getMessage().equals(t.getScipKey())).collect(Collectors.toList());
		List<FormAllModel> mastTable = formAllModel.stream().filter(t-> FormEnum.mastTable.getMessage().equals(t.getScipKey())).collect(Collectors.toList());

		TableModel mainTable = tableModelList.stream().filter(t -> t.getTypeId().equals("1")).findFirst().orElse(null);

		DbLinkEntity linkEntity = dataSourceApi.getInfo(visualdevEntity.getDbLinkId());
		try {
			@Cleanup Connection conn = ConnUtil.getConnOrDefault(linkEntity);
			DynamicDataSourceUtil.switchToDataSource(linkEntity);
			//获取主键
			String pKeyName = flowDataUtil.getKey(conn, mainTable.getTable(),primaryKeyPolicy);
			//主表所有数据
			SqlTable mainSqlTable = SqlTable.of(mainTable.getTable());
			SelectStatementProvider render = SqlBuilder.select(mainSqlTable.allColumns()).from(mainSqlTable).where(mainSqlTable.column(pKeyName), SqlBuilder.isEqualTo(id)).build().render(RenderingStrategies.MYBATIS3);
			Map<String, Object> mainAllMap = visualDataMapper.selectOneMappedRow(render);
			if (mainAllMap.size() == 0){
				return vo;
			}
			//主表
			List<String> mainTableFields = mast.stream().filter(m -> StringUtil.isNotEmpty(m.getFormColumnModel().getFieLdsModel().getVModel()))
					.map(s -> s.getFormColumnModel().getFieLdsModel().getVModel()).collect(Collectors.toList());
			if (StringUtil.isNotEmpty(version)){
				mainTableFields.add(version);
			}
			List<BasicColumn> mainTableBasicColumn = mainTableFields.stream().map(m -> SqlTable.of(mainTable.getTable()).column(m)).collect(Collectors.toList());
			SelectStatementProvider mainRender = SqlBuilder.select(mainTableBasicColumn).from(mainSqlTable).where(mainSqlTable.column(pKeyName), SqlBuilder.isEqualTo(id)).build().render(RenderingStrategies.MYBATIS3);
			Map<String, Object> mainMap = visualDataMapper.selectOneMappedRow(mainRender);
			if (ObjectUtil.isNotEmpty(mainMap)){
				//转换主表里的数据
				List<FieLdsModel> mainFieldList = mast.stream().filter(m -> StringUtil.isNotEmpty(m.getFormColumnModel().getFieLdsModel().getVModel()))
						.map(t -> t.getFormColumnModel().getFieLdsModel()).collect(Collectors.toList());
				mainMap = onlineDevInfoUtils.swapDataInfoType(mainFieldList, mainMap);
				allDataMap.putAll(mainMap);

			}

			//列表子表
			Map<String, List<FormMastTableModel>> groupByTableNames = mastTable.stream().map(mt -> mt.getFormMastTableModel()).collect(Collectors.groupingBy(ma -> ma.getTable()));
			Iterator<Map.Entry<String, List<FormMastTableModel>>> entryIterator = groupByTableNames.entrySet().iterator();
			while (entryIterator.hasNext()){
				Map.Entry<String, List<FormMastTableModel>> next = entryIterator.next();
				String childTableName =  next.getKey();
				List<FormMastTableModel> childMastTableList = next.getValue();
				TableModel childTableModel = tableModelList.stream().filter(t -> t.getTable().equals(childTableName)).findFirst().orElse(null);
				SqlTable mastSqlTable = SqlTable.of(childTableName);
				List<BasicColumn> mastTableBasicColumn = childMastTableList.stream().filter(m -> StringUtil.isNotEmpty(m.getField())).map(m -> mastSqlTable.column(m.getField())).collect(Collectors.toList());
				String relation = isSnowFlake ? childTableModel.getRelationField().toLowerCase() : "f_flowtaskid";
				String relationValue = String.valueOf(OnlinePublicUtils.mapKeyToLower(mainAllMap).get(relation));
				SelectStatementProvider mastRender = SqlBuilder.select(mastTableBasicColumn).from(mastSqlTable).where(mastSqlTable.column(childTableModel.getTableField()), SqlBuilder.isEqualTo(relationValue)).build().render(RenderingStrategies.MYBATIS3);
				Map<String, Object> soloDataMap = visualDataMapper.selectOneMappedRow(mastRender);
				if (ObjectUtil.isNotEmpty(soloDataMap)){
					Map<String, Object> renameKeyMap = new HashMap<>();
					for (Map.Entry entry : soloDataMap.entrySet()){
						FormMastTableModel model = childMastTableList.stream().filter(child -> child.getField().equalsIgnoreCase(String.valueOf(entry.getKey()))).findFirst().orElse(null);
						renameKeyMap.put(model.getVModel(),entry.getValue());
					}
					List<FieLdsModel> columnChildFields = childMastTableList.stream().map(cl -> cl.getMastTable().getFieLdsModel()).collect(Collectors.toList());
					renameKeyMap =onlineDevInfoUtils.swapDataInfoType(columnChildFields,renameKeyMap);
					allDataMap.putAll(renameKeyMap);
				}
			}

			//设计子表
			table.stream().map(t->t.getChildList()).forEach(
					t1->{
						 String childTableName = t1.getTableName();
						TableModel tableModel = tableModelList.stream().filter(tm -> tm.getTable().equals(childTableName)).findFirst().orElse(null);
						SqlTable childSqlTable = SqlTable.of(childTableName);
						List<BasicColumn> childFields = t1.getChildList().stream().filter(t2 -> StringUtil.isNotEmpty(t2.getFieLdsModel().getVModel()))
								.map(t2 ->childSqlTable.column(t2.getFieLdsModel().getVModel())).collect(Collectors.toList());
						String relation = isSnowFlake ? tableModel.getRelationField().toLowerCase() : "f_flowtaskid";
						String relationValue = String.valueOf(OnlinePublicUtils.mapKeyToLower(mainAllMap).get(relation));
						SelectStatementProvider childRender = SqlBuilder.select(childFields).from(childSqlTable).where(childSqlTable.column(tableModel.getTableField()), SqlBuilder.isEqualTo(relationValue)).build().render(RenderingStrategies.MYBATIS3);
						try {
							List<Map<String, Object>> childMapList = visualDataMapper.selectManyMappedRows(childRender);
							if (ObjectUtil.isNotEmpty(childMapList)){
								List<FieLdsModel> childFieldModels = t1.getChildList().stream().map(t2 -> t2.getFieLdsModel()).collect(Collectors.toList());
								childMapList=childMapList.stream().map(c1-> {
									try {
										return onlineDevInfoUtils.swapDataInfoType(childFieldModels,c1);
									} catch (Exception e) {
										e.printStackTrace();
									}
									return c1;
								}).collect(Collectors.toList());
								Map<String, Object> childMap = new HashMap<>(1);
								childMap.put(t1.getTableModel(),childMapList);
								allDataMap.putAll(childMap);
							}
						} catch (Exception e) {
							e.printStackTrace();
						}
					}
			);
		} catch (Exception e) {
			e.printStackTrace();
		} finally {
			DynamicDataSourceUtil.clearSwitchDataSource();
		}
		vo.setId(id);
		vo.setData(JsonUtilEx.getObjectToString(allDataMap));
		return vo;
	}

	@Override
	public VisualdevModelDataInfoVO getDetailsDataInfo(String id, VisualdevEntity visualdevEntity) {
		VisualdevModelDataInfoVO vo = new VisualdevModelDataInfoVO();
		Map<String,Object> allDataMap = new HashMap<>();
		FormDataModel formData = JsonUtil.getJsonToBean(visualdevEntity.getFormData(), FormDataModel.class);
		List<FieLdsModel> list = JsonUtil.getJsonToList(formData.getFields(), FieLdsModel.class);
		List<TableModel> tableModelList = JsonUtil.getJsonToList(visualdevEntity.getVisualTables(),TableModel.class);
		RecursionForm recursionForm =new RecursionForm();
		recursionForm.setList(list);
		recursionForm.setTableModelList(tableModelList);
		List<FormAllModel> formAllModel = new ArrayList<>();
		FormCloumnUtil.recursionForm(recursionForm, formAllModel);
		//form的属性
		List<FormAllModel> mast = formAllModel.stream().filter(t -> FormEnum.mast.getMessage().equals(t.getScipKey())).collect(Collectors.toList());
		List<FormAllModel> table = formAllModel.stream().filter(t -> FormEnum.table.getMessage().equals(t.getScipKey())).collect(Collectors.toList());
		List<FormAllModel> mastTable = formAllModel.stream().filter(t-> FormEnum.mastTable.getMessage().equals(t.getScipKey())).collect(Collectors.toList());
		List<FormModel> codeList = formAllModel.stream().filter(t -> t.getScipKey().equals(FormEnum.BARCODE.getMessage())
																|| t.getScipKey().equals(FormEnum.QR_CODE.getMessage())).map(formModel -> formModel.getFormModel()).collect(Collectors.toList());

		TableModel mainTable = tableModelList.stream().filter(t -> t.getTypeId().equals("1")).findFirst().orElse(null);
		boolean isSnowFlake = formData.getPrimaryKeyPolicy() == 1;
		DbLinkEntity linkEntity = dataSourceApi.getInfo(visualdevEntity.getDbLinkId());
		try {
			DynamicDataSourceUtil.switchToDataSource(linkEntity);
			@Cleanup Connection conn = ConnUtil.getConnOrDefault(linkEntity);
			//获取主键
			String pKeyName = flowDataUtil.getKey(conn, mainTable.getTable(),formData.getPrimaryKeyPolicy());
			//主表所有数据
			SqlTable mainSqlTable = SqlTable.of(mainTable.getTable());
			SelectStatementProvider render = SqlBuilder.select(mainSqlTable.allColumns()).from(mainSqlTable).where(mainSqlTable.column(pKeyName), SqlBuilder.isEqualTo(id)).build().render(RenderingStrategies.MYBATIS3);
			Map<String, Object> mainAllMap = visualDataMapper.selectOneMappedRow(render);
			if (mainAllMap.size() == 0){
				return vo;
			}
			//主表
			List<String> mainTableFields = mast.stream().filter(m -> StringUtil.isNotEmpty(m.getFormColumnModel().getFieLdsModel().getVModel()))
					.map(s -> s.getFormColumnModel().getFieLdsModel().getVModel()).collect(Collectors.toList());
			List<BasicColumn> mainTableBasicColumn = mainTableFields.stream().map(m -> SqlTable.of(mainTable.getTable()).column(m)).collect(Collectors.toList());
			SelectStatementProvider mainRender = SqlBuilder.select(mainTableBasicColumn).from(mainSqlTable).where(mainSqlTable.column(pKeyName), SqlBuilder.isEqualTo(id)).build().render(RenderingStrategies.MYBATIS3);
			List<Map<String, Object>> mapList = visualDataMapper.selectManyMappedRows(mainRender);

			//转换主表里的数据
			List<FieLdsModel> mainFieldList = mast.stream().filter(m -> StringUtil.isNotEmpty(m.getFormColumnModel().getFieLdsModel().getVModel()))
					.map(t -> t.getFormColumnModel().getFieLdsModel()).collect(Collectors.toList());
			mainFieldList=	mainFieldList.stream().map(fieLdsModel -> {
				if(ObjectUtil.isNotEmpty(fieLdsModel.getProps())){
					if (ObjectUtil.isNotEmpty(fieLdsModel.getProps().getProps())){
						PropsBeanModel propsBeanModel = JsonUtil.getJsonToBean(fieLdsModel.getProps().getProps(), PropsBeanModel.class);
						fieLdsModel.getProps().setPropsModel(propsBeanModel);
					}
				}
				return fieLdsModel;
			}).collect(Collectors.toList());
			if (ObjectUtil.isNotEmpty(mapList) && mapList.size()>0){

				mapList=onlineSwapDataUtils.getSwapList(mapList,mainFieldList,visualdevEntity.getId(),false,codeList);
				if (mapList.size()>0){
					allDataMap.putAll(mapList.get(0));
				}
			}

			//列表子表
			Map<String, List<FormMastTableModel>> groupByTableNames = mastTable.stream().map(mt -> mt.getFormMastTableModel()).collect(Collectors.groupingBy(ma -> ma.getTable()));
			Iterator<Map.Entry<String, List<FormMastTableModel>>> entryIterator = groupByTableNames.entrySet().iterator();
			while (entryIterator.hasNext()){
				Map.Entry<String, List<FormMastTableModel>> next = entryIterator.next();
				String childTableName =  next.getKey();
				List<FormMastTableModel> childMastTableList = next.getValue();
				TableModel childTableModel = tableModelList.stream().filter(t -> t.getTable().equals(childTableName)).findFirst().orElse(null);
				SqlTable mastSqlTable = SqlTable.of(childTableName);
				List<BasicColumn> mastFields =childMastTableList.stream().filter(m -> StringUtil.isNotEmpty(m.getField())).map(m ->mastSqlTable.column(m.getField())).collect(Collectors.toList());
				String relation = isSnowFlake ? childTableModel.getRelationField().toLowerCase() : "f_flowtaskid";
				String relationValue = String.valueOf(OnlinePublicUtils.mapKeyToLower(mainAllMap).get(relation));

				SelectStatementProvider mastRender = SqlBuilder.select(mastFields).from(mastSqlTable).where(mastSqlTable.column(childTableModel.getTableField()), SqlBuilder.isEqualTo(relationValue)).build().render(RenderingStrategies.MYBATIS3);
				Map<String, Object> soloDataMap = visualDataMapper.selectOneMappedRow(mastRender);
				if (ObjectUtil.isNotEmpty(soloDataMap)){
					Map<String, Object> renameKeyMap = new HashMap<>();
					for (Map.Entry entry : soloDataMap.entrySet()){
						FormMastTableModel model = childMastTableList.stream().filter(child -> child.getField().equalsIgnoreCase(String.valueOf(entry.getKey()))).findFirst().orElse(null);
						renameKeyMap.put(model.getVModel(),entry.getValue());
					}
					List<FieLdsModel> columnChildFields = childMastTableList.stream().map(cl -> cl.getMastTable().getFieLdsModel()).collect(Collectors.toList());
					columnChildFields=	columnChildFields.stream().map(fieLdsModel -> {
						if(ObjectUtil.isNotEmpty(fieLdsModel.getProps())){
							if (ObjectUtil.isNotEmpty(fieLdsModel.getProps().getProps())){
								PropsBeanModel propsBeanModel = JsonUtil.getJsonToBean(fieLdsModel.getProps().getProps(), PropsBeanModel.class);
								fieLdsModel.getProps().setPropsModel(propsBeanModel);
							}
						}
						return fieLdsModel;
					}).collect(Collectors.toList());
					List<Map<String,Object>> mapList1 = new ArrayList<>();
					mapList1.add(renameKeyMap);
					mapList1=onlineSwapDataUtils.getSwapList(mapList1,columnChildFields,visualdevEntity.getId(),false,codeList);
					allDataMap.putAll(mapList1.get(0));
				}
			}

			//设计子表
			table.stream().map(t->t.getChildList()).forEach(
					t1->{
						String childTableName = t1.getTableName();
						TableModel tableModel = tableModelList.stream().filter(tm -> tm.getTable().equals(childTableName)).findFirst().orElse(null);
						SqlTable childSqlTable = SqlTable.of(childTableName);
						List<BasicColumn> childColumnList = t1.getChildList().stream().filter(t2->StringUtil.isNotEmpty(t2.getFieLdsModel().getVModel())).map(t2 ->childSqlTable.column(t2.getFieLdsModel().getVModel())).collect(Collectors.toList());
						String relation = isSnowFlake ? tableModel.getRelationField().toLowerCase() : "f_flowtaskid";
						String relationValue = String.valueOf(OnlinePublicUtils.mapKeyToLower(mainAllMap).get(relation));

						SelectStatementProvider childRender = SqlBuilder.select(childColumnList).from(childSqlTable).where(childSqlTable.column(tableModel.getTableField()), SqlBuilder.isEqualTo(relationValue)).build().render(RenderingStrategies.MYBATIS3);
						try {
							List<Map<String, Object>> childMapList = visualDataMapper.selectManyMappedRows(childRender);
							if (ObjectUtil.isNotEmpty(childMapList)){
								List<FieLdsModel> childFieldModels = t1.getChildList().stream().map(t2 -> t2.getFieLdsModel()).collect(Collectors.toList());
								childMapList = onlineSwapDataUtils.getSwapList(childMapList,childFieldModels,visualdevEntity.getId(),false,codeList);
								Map<String, Object> childMap = new HashMap<>(1);
								childMap.put(t1.getTableModel(),childMapList);
								allDataMap.putAll(childMap);
							}
						} catch (Exception e) {
							e.printStackTrace();
						}
					}
			);
		} catch (Exception e) {
			e.printStackTrace();
		} finally {
			DynamicDataSourceUtil.clearSwitchDataSource();
		}
		vo.setId(id);
		vo.setData(JsonUtilEx.getObjectToString(allDataMap));
		return vo;
	}
}
