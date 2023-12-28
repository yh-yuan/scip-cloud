package scip.onlinedev.util.onlineDevUtil;

import cn.hutool.core.util.ObjectUtil;
import com.alibaba.fastjson.JSONArray;
import scip.base.model.VisualDevJsonModel;
import scip.base.model.advancedquery.OnlineDynamicSqlModel;
import scip.database.model.superQuery.ConditionJsonModel;
import scip.database.util.ConnUtil;
import scip.exception.DataException;
import scip.model.visualJson.TableModel;
import scip.database.model.entity.DbLinkEntity;
import scip.onlinedev.model.OnlineDevListModel.*;
import scip.permission.OrganizeApi;
import scip.permission.UserApi;
import scip.permission.UserRelationApi;
import scip.permission.constant.PermissionConst;
import scip.permission.entity.UserEntity;
import scip.permission.entity.UserRelationEntity;
import scip.util.FlowFormDataUtil;
import scip.util.JsonUtil;
import scip.util.StringUtil;
import scip.util.context.SpringContext;
import scip.util.visiual.ScipKeyConsts;
import lombok.Cleanup;
import org.mybatis.dynamic.sql.*;
import org.mybatis.dynamic.sql.select.QueryExpressionDSL;
import org.mybatis.dynamic.sql.select.SelectModel;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.*;
import java.util.stream.Collectors;

/**
 *
 *  生成在线sql语句
 * @author scip
 * @version V1.0.0
 * @copyright scip
 *
 */
public class OnlineProductSqlUtils {
	private static FlowFormDataUtil flowDataUtil = SpringContext.getBean(FlowFormDataUtil.class);
	private static UserApi userApi = SpringContext.getBean(UserApi.class);
	private static UserRelationApi userRelationApi = SpringContext.getBean(UserRelationApi.class);
	private static OrganizeApi organizeApi= SpringContext.getBean(OrganizeApi.class);
	/**
	 * 生成列表查询sql
	 *
	 * @param sqlModels
	 * @param visualDevJsonModel
	 * @param columnFieldList
	 * @param linkEntity
	 * @return
	 */
	public static void getColumnListSql(List<OnlineDynamicSqlModel> sqlModels, VisualDevJsonModel visualDevJsonModel,
																			List<String> columnFieldList, DbLinkEntity linkEntity) {
		List<OnlineColumnFieldModel> childFieldList;
		try {
			columnFieldList=columnFieldList.stream().distinct().collect(Collectors.toList());

			@Cleanup Connection conn = ConnUtil.getConnOrDefault(linkEntity);
			List<TableModel> tableModelList = visualDevJsonModel.getVisualTables();
			//主表
			TableModel mainTable = tableModelList.stream().filter(model -> model.getTypeId().equals("1" )).findFirst().orElse(null);
			//获取主键
			Integer primaryKeyPolicy = visualDevJsonModel.getFormData().getPrimaryKeyPolicy();
			String pKeyName = flowDataUtil.getKey(conn, mainTable.getTable(),primaryKeyPolicy);
			//列表中区别子表正则
			String reg = "^[scip_]\\S*_scip\\S*";

			//列表主表字段
			List<String> mainTableFields = columnFieldList.stream().filter(s -> !s.matches(reg) && !s.toLowerCase().contains("tablefield")).collect(Collectors.toList());
			mainTableFields.add(pKeyName);
			if (visualDevJsonModel.getFormData().getConcurrencyLock()){
				mainTableFields.add("f_version");
			}

			//列表子表字段
			 childFieldList = columnFieldList.stream().filter(s -> s.matches(reg)).map(child -> {
				OnlineColumnFieldModel fieldModel = new OnlineColumnFieldModel();
				String s1 = child.substring(child.lastIndexOf("scip_" )).replace("scip_", "" );
				String s2 = child.substring(child.indexOf("_" ) + 1, child.lastIndexOf("_scip" ));
				fieldModel.setTableName(s2);
				fieldModel.setField(s1);
				fieldModel.setOriginallyField(child);
				return fieldModel;
			}).collect(Collectors.toList());

			//取列表用到的表
			List<String> ColumnTableNameList = childFieldList.stream().map(t -> t.getTableName().toLowerCase()).collect(Collectors.toList());
			List<TableModel> tableModelList1 = tableModelList.stream().filter(t -> ColumnTableNameList.contains(t.getTable().toLowerCase())).collect(Collectors.toList());
			List<OnlineColumnChildFieldModel> classifyFieldList = new ArrayList<>(10);
			for (TableModel t : tableModelList1) {
				OnlineColumnChildFieldModel childFieldModel = new OnlineColumnChildFieldModel();
				childFieldModel.setTable(t.getTable());
				childFieldModel.setRelationField(t.getRelationField());
				childFieldModel.setTableField(t.getTableField());
				classifyFieldList.add(childFieldModel);
			}

			for (OnlineDynamicSqlModel dycModel : sqlModels){
				if (dycModel.isMain()){
					List<BasicColumn> mainSqlColumns = mainTableFields.stream().map(m -> dycModel.getSqlTable().column(m)).collect(Collectors.toList());
					dycModel.setColumns(mainSqlColumns);
				}else {
					if (classifyFieldList.size() > 0) {
						Map<String, List<OnlineColumnFieldModel>> mastTableCols = childFieldList.stream().collect(Collectors.groupingBy(OnlineColumnFieldModel::getTableName));
						List<OnlineColumnFieldModel> onlineColumnFieldModels = Optional.ofNullable(mastTableCols.get(dycModel.getTableName())).orElse(new ArrayList<>())	;
							SqlTable mastSqlTable = dycModel.getSqlTable();
							List<BasicColumn> mastSqlCols = onlineColumnFieldModels.stream().map(m -> mastSqlTable.column(m.getField()).as(m.getOriginallyField())).collect(Collectors.toList());
							dycModel.setColumns(mastSqlCols);
					}
				}
			}
		} catch (SQLException sqlException) {
			sqlException.printStackTrace();
		} catch (DataException e) {
			e.printStackTrace();
		}
	}


	public static List<BasicColumn> getGroupBySqlTable(List<OnlineDynamicSqlModel> sqlModels, VisualDevJsonModel visualDevJsonModel, List<String> columnFieldList){
		List<OnlineColumnFieldModel> childFieldList;
		List<BasicColumn> basicColumns = new ArrayList<>();
		try {
			columnFieldList=columnFieldList.stream().distinct().collect(Collectors.toList());

			List<TableModel> tableModelList = visualDevJsonModel.getVisualTables();

			//列表中区别子表正则
			String reg = "^[scip_]\\S*_scip\\S*";

			//列表主表字段
			List<String> mainTableFields = columnFieldList.stream().filter(s -> !s.matches(reg) && !s.toLowerCase().contains("tablefield")).collect(Collectors.toList());

			if (visualDevJsonModel.getFormData().getConcurrencyLock()){
				mainTableFields.add("f_version");
			}

			//列表子表字段
			childFieldList = columnFieldList.stream().filter(s -> s.matches(reg)).map(child -> {
				OnlineColumnFieldModel fieldModel = new OnlineColumnFieldModel();
				String s1 = child.substring(child.lastIndexOf("scip_" )).replace("scip_", "" );
				String s2 = child.substring(child.indexOf("_" ) + 1, child.lastIndexOf("_scip" ));
				fieldModel.setTableName(s2);
				fieldModel.setField(s1);
				fieldModel.setOriginallyField(child);
				return fieldModel;
			}).collect(Collectors.toList());

			//取列表用到的表
			List<String> ColumnTableNameList = childFieldList.stream().map(t -> t.getTableName().toLowerCase()).collect(Collectors.toList());
			List<TableModel> tableModelList1 = tableModelList.stream().filter(t -> ColumnTableNameList.contains(t.getTable().toLowerCase())).collect(Collectors.toList());
			List<OnlineColumnChildFieldModel> classifyFieldList = new ArrayList<>(10);
			for (TableModel t : tableModelList1) {
				OnlineColumnChildFieldModel childFieldModel = new OnlineColumnChildFieldModel();
				childFieldModel.setTable(t.getTable());
				childFieldModel.setRelationField(t.getRelationField());
				childFieldModel.setTableField(t.getTableField());
				classifyFieldList.add(childFieldModel);
			}

			for (OnlineDynamicSqlModel dycModel : sqlModels){
				if (dycModel.isMain()){
					List<BasicColumn> mainSqlColumns = mainTableFields.stream().map(m -> dycModel.getSqlTable().column(m)).collect(Collectors.toList());
					basicColumns.addAll(mainSqlColumns);
				}else {
					if (classifyFieldList.size() > 0) {
						Map<String, List<OnlineColumnFieldModel>> mastTableCols = childFieldList.stream().collect(Collectors.groupingBy(OnlineColumnFieldModel::getTableName));
						List<OnlineColumnFieldModel> onlineColumnFieldModels = Optional.ofNullable(mastTableCols.get(dycModel.getTableName())).orElse(new ArrayList<>())	;
						SqlTable mastSqlTable = dycModel.getSqlTable();
						List<BasicColumn> mastSqlCols = onlineColumnFieldModels.stream().map(m -> mastSqlTable.column(m.getField())).collect(Collectors.toList());
						basicColumns.addAll(mastSqlCols);
					}
				}
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		return basicColumns;
	}

	/**
	 *
	 */
	public static void getConditionSql(QueryExpressionDSL<SelectModel>.QueryExpressionWhereBuilder form, DbLinkEntity linkEntity, List<VisualColumnSearchVO> searchVOList, List<OnlineDynamicSqlModel> sqlModelList) {

		for (int k = 0; k < searchVOList.size(); k++) {
			VisualColumnSearchVO vo = searchVOList.get(k);
			String scipKey = "scipkey";
			if (Objects.nonNull(vo.getConfig())){
				scipKey = vo.getConfig().getScipKey();
			}
			String tableName = vo.getTable();
			OnlineDynamicSqlModel sqlModel = sqlModelList.stream().filter(sql -> sql.getTableName().equals(tableName)).findFirst().orElse(null);
			SqlTable sqlTable = sqlModel.getSqlTable();
			String searchType = vo.getSearchType();
			String vModel = vo.getField();
			String value = String.valueOf(vo.getValue());
			String format;

			Boolean isMultiple = vo.getMultiple() != null ? vo.getMultiple() : false;
			if (isMultiple || ScipKeyConsts.CHECKBOX.equals(scipKey) || ScipKeyConsts.CASCADER.equals(scipKey)
					|| ScipKeyConsts.CURRORGANIZE.equals(scipKey)  || ScipKeyConsts.ADDRESS.equals(scipKey) || ScipKeyConsts.CUSTOMUSERSELECT.equals(scipKey)
			) {
				searchType = "2";
				if (value.contains("[")){
					List<String> mutipleList = JsonUtil.getJsonToList(value, String.class);
					value = mutipleList.get(mutipleList.size()-1);
				}
			}
			if(ScipKeyConsts.COM_INPUT.equals(scipKey) || ScipKeyConsts.TEXTAREA.equals(scipKey)){
				if ("3".equals(searchType)){
					searchType = "2";
				}
			}
			if ("1".equals(searchType)) {
				form.and(sqlTable.column(vModel), SqlBuilder.isEqualTo(value));
			} else if ("2".equals(searchType)) {
				List<AndOrCriteriaGroup> groupList = new ArrayList<>();
				SqlColumn<Object> sqlColumn = sqlTable.column(vModel);
				if (ScipKeyConsts.CUSTOMUSERSELECT.equals(scipKey)){
					// 分组 组织 岗位 角色 用户
					String userValue = value.substring(0,value.indexOf("--"));
					UserEntity userEntity = userApi.getInfoById(userValue);
					if (userEntity != null) {
						String idValue;
						//在用户关系表中取出
						List<UserRelationEntity> groupRel = Optional.ofNullable(userRelationApi.getList(userValue, PermissionConst.GROUP)).orElse(new ArrayList<>()) ;
						List<UserRelationEntity> orgRel = Optional.ofNullable(userRelationApi.getList(userValue, PermissionConst.ORGANIZE)).orElse(new ArrayList<>());
						List<UserRelationEntity> posRel = Optional.ofNullable(userRelationApi.getList(userValue, PermissionConst.POSITION)).orElse(new ArrayList<>());
						List<UserRelationEntity> roleRel = Optional.ofNullable(userRelationApi.getList(userValue, PermissionConst.ROLE)).orElse(new ArrayList<>());
						if (groupRel.size() > 0) {
							for (UserRelationEntity split : groupRel) {
								idValue = "%" + split.getObjectId() + "%";
								groupList.add(SqlBuilder.or(sqlColumn, SqlBuilder.isLike(idValue)));
							}
						}
						if (StringUtil.isNotEmpty(userEntity.getOrganizeId())) {
							//向上递归 查出所有上级组织
							List<String> allUpOrgIDs = organizeApi.upWardRecursion(userEntity.getOrganizeId());
							for (String orgID : allUpOrgIDs) {
								idValue = "%" + orgID + "%";
								groupList.add(SqlBuilder.or(sqlColumn, SqlBuilder.isLike(idValue)));
							}
						}
						if (posRel.size() > 0) {
							for (UserRelationEntity split : posRel){
								idValue = "%" + split.getObjectId() + "%";
								groupList.add(SqlBuilder.or(sqlColumn, SqlBuilder.isLike(idValue)));
							}
						}
						if (roleRel.size() > 0) {
							for (UserRelationEntity split : roleRel){
								idValue = "%" + split.getObjectId() + "%";
								groupList.add(SqlBuilder.or(sqlColumn, SqlBuilder.isLike(idValue)));
							}
						}
					}
				}
				value = "%" + value + "%";
				if (groupList.size() > 0) {
					form.and(sqlColumn, SqlBuilder.isLike(value),groupList);
				} else {
					form.and(sqlColumn, SqlBuilder.isLike(value));
				}
			} else if ("3".equals(searchType)) {
				switch (scipKey) {
					case ScipKeyConsts.MODIFYTIME:
					case ScipKeyConsts.CREATETIME:
					case ScipKeyConsts.DATE:
						JSONArray timeStampArray = (JSONArray) vo.getValue();
						Long o1 = (Long) timeStampArray.get(0);
						Long o2 = (Long) timeStampArray.get(1);
						format = StringUtil.isEmpty(vo.getFormat()) ? "yyyy-MM-dd HH:mm:ss" : vo.getFormat();
						//时间戳转string格式
						String startTime = OnlinePublicUtils.getDateByFormat(o1, format);
						String endTime = OnlinePublicUtils.getDateByFormat(o2, format);
						//处理时间查询条件范围
						if (!"yyyy-MM-dd HH:mm:ss".equals(format) || vo.getFormat()==null){
							endTime = endTime.substring(0, 10);
						}
						String firstTimeDate = OnlineDatabaseUtils.getTimeFormat(startTime);
						String lastTimeDate = OnlineDatabaseUtils.getLastTimeFormat(endTime);
						form.and(sqlTable.column(vModel), SqlBuilder.isBetween(firstTimeDate).and(lastTimeDate));
//						if (isOracle) {
//							sql.append("AND " + tableName + "." + vModel + " between to_date(" + "?,'yyyy-mm-dd hh24:mi:ss'" + ") AND to_date(" + "?,'yyyy-mm-dd hh24:mi:ss')" );
//						} else {
//							sql.append("AND " + tableName + "." + vModel + " between " + "?" + "AND " + "?" );
//						}
						break;
					case ScipKeyConsts.TIME:
						List<String> stringList = JsonUtil.getJsonToList(value, String.class);
						format = "HH:mm:ss";
						form.and(sqlTable.column(vModel), SqlBuilder.isBetween(stringList.get(0)).and(stringList.get(1)));
//						if (isOracle) {
//							sql.append("AND " + tableName + "." + vModel + " between to_date(" + "?,'" + format + "'" + ") AND to_date(" + "?,'" + format + "')" );
//						} else {
//							sql.append("AND " + tableName + "." + vModel + " between " + "?" + "AND " + "?" );
//						}
//						objList.add(stringList.get(0));
//						objList.add(stringList.get(1));
						break;
					case ScipKeyConsts.NUM_INPUT:
					case ScipKeyConsts.CALCULATE:
						Float firstValue = null;
						Float secondValue = null;
						JSONArray objects = (JSONArray) vo.getValue();
						for (int i = 0; i < objects.size(); i++) {
							Object n = objects.get(i);
							if (ObjectUtil.isNotEmpty(n)) {
								if (i == 0) {
									firstValue = Float.parseFloat(String.valueOf(n));
								} else {
									secondValue = Float.parseFloat(String.valueOf(n));
								}
							}
						}
						if (firstValue != null) {
							form.and(sqlTable.column(vModel), SqlBuilder.isGreaterThanOrEqualTo(firstValue));
						}
						if (secondValue != null) {
							form.and(sqlTable.column(vModel), SqlBuilder.isLessThanOrEqualTo(secondValue));
						}
						break;
					default:
						break;
				}
			}
		}
	}

	/**
	 * 高级查询哦
	 * @param where
	 * @param superQueryList
	 * @param matchLogic
	 * @return
	 */
	public static void getSuperSql(QueryExpressionDSL<SelectModel>.QueryExpressionWhereBuilder where, List<ConditionJsonModel> superQueryList, String matchLogic, List<OnlineDynamicSqlModel> sqlModelList){
		String reg = "^[scip_]\\S*_scip\\S*";
		superQueryList.stream().filter(condition->condition.getField().matches(reg)).forEach(su->{
					su.setTableName(su.getField().substring(su.getField().indexOf("_" ) + 1, su.getField().lastIndexOf("_scip" )));
					su.setField(su.getField().substring(su.getField().lastIndexOf("scip_" )).replace("scip_", "" ));
				}
		);
		SqlColumn<Object> firstColumn = null;
		VisitableCondition firstCondition = null;
		List<AndOrCriteriaGroup> groupList = new ArrayList<>();
		for (int i =0; i< superQueryList.size(); i++){
			ConditionJsonModel conditionJsonModel = superQueryList.get(i);
			String fieldValue =conditionJsonModel.getFieldValue();
			String symbol = getSymbol(conditionJsonModel.getSymbol());
			boolean isEmpty = StringUtil.isEmpty(fieldValue) || "[]".equals(fieldValue);
			String tableName = conditionJsonModel.getTableName();
			OnlineDynamicSqlModel onlineDynamicSqlModel = sqlModelList.stream().filter(sql -> sql.getTableName().equals(tableName)).findFirst().orElse(null);
			SqlTable sqlTable = onlineDynamicSqlModel.getSqlTable();
			String scipKey = conditionJsonModel.getScipKey();
			SqlColumn<Object> sqlColumn = sqlTable.column(conditionJsonModel.getField());

			if (scipKey.equals(ScipKeyConsts.DATE) || scipKey.equals(ScipKeyConsts.CREATETIME) || scipKey.equals(ScipKeyConsts.MODIFYTIME)){
				String format = "yyyy-MM-dd HH:mm:ss" ;
				if (fieldValue!=null){
					Long o1 = Long.valueOf(fieldValue);
					String startTime = OnlinePublicUtils.getDateByFormat(o1, format);
					fieldValue = startTime;
				}
			}else if (scipKey.equals(ScipKeyConsts.CURRORGANIZE)){
				if (fieldValue!=null){
					List<String> jsonToList = JsonUtil.getJsonToList(fieldValue, String.class);
					fieldValue = jsonToList.get(jsonToList.size()-1);
				}
			}
			if (isEmpty){
				if (symbol.equals("not like")){
					symbol = "<>";
				} else if (symbol.equals("like")){
					symbol = "=";
				}
			}
			boolean isNull = false;
			boolean isAppend = false;
			if (isEmpty){
				if (symbol.equals("not like") || symbol.equals("<>")){
					isAppend = true;
					isNull = false;
				} else if (symbol.equals("like")||symbol.equals("=")){
					isAppend = true;
					isNull = true;
				}
			} else {
				if (symbol.equals("not like") || symbol.equals("<>")){
					isAppend = true;
					isNull = true;
				}
			}

			VisitableCondition condition = getVisitableCondition(symbol, fieldValue);

			if (i==0){
				firstColumn = sqlColumn;
				firstCondition = condition;
			} else {
				AndOrCriteriaGroup andOr;
				if (matchLogic.equalsIgnoreCase("and")){
					andOr = SqlBuilder.and(sqlColumn, condition);
				}else {
					andOr = SqlBuilder.or(sqlColumn, condition);
				}
				groupList.add(andOr);
			}

			if (isAppend){
				VisitableCondition appendCondition;
				AndOrCriteriaGroup group;
				if (isNull){
					appendCondition =	SqlBuilder.isNull();
				} else {
					appendCondition = SqlBuilder.isNotNull();
				}
				if (isEmpty && symbol.equals("<>")){
					group = SqlBuilder.and(sqlColumn, appendCondition);
				} else {
					group = SqlBuilder.or(sqlColumn, appendCondition);
				}
				groupList.add(group);
			}
		}
		if (groupList.size()>0){
			where.and(firstColumn,firstCondition,groupList);
		}else {
			where.and(firstColumn,firstCondition);
		}
	}

	private static VisitableCondition getVisitableCondition(String symbol,String fieldValue){
		VisitableCondition visitableCondition = null;
		switch (symbol){
			case "<>":
				visitableCondition =SqlBuilder.isNotEqualTo(fieldValue);
				break;
			case "=":
				visitableCondition =SqlBuilder.isEqualTo(fieldValue);
				break;
			case "not like":
				fieldValue = "%" + fieldValue + "%";
				visitableCondition =SqlBuilder.isNotLike(fieldValue);
				break;
			case "like":
				fieldValue = "%" + fieldValue + "%";
				visitableCondition = SqlBuilder.isLike(fieldValue);
				break;
			case ">":
				visitableCondition = SqlBuilder.isGreaterThan(fieldValue);
				break;
			case ">=":
				visitableCondition = SqlBuilder.isGreaterThanOrEqualTo(fieldValue);
				break;
			case "<":
				visitableCondition = SqlBuilder.isLessThan(fieldValue);
				break;
			case "<=":
				visitableCondition = SqlBuilder.isLessThanOrEqualTo(fieldValue);
				break;
			default:
				break;
		}
		return visitableCondition;
	}

	private static String getSymbol(String symbol){
		if ("==".equals(symbol)){
			return "=";
		}else if ("notLike".equals(symbol)){
			return "not like";
		}else {
			return symbol;
		}
	}

}
