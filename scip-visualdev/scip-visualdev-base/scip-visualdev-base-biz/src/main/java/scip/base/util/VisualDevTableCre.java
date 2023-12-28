package scip.base.util;

import scip.base.DataModelApi;
import scip.base.DataSourceApi;
import scip.config.ConfigValueUtil;
import scip.database.util.TenantDataSourceUtil;
import scip.model.form.VisualTableModel;
import scip.util.visiual.ScipKeyConsts;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import scip.database.constant.DbFieldConst;
import scip.database.model.dbfield.DbFieldModel;
import scip.database.model.dbtable.DbTableFieldModel;
import scip.database.model.entity.DbLinkEntity;
import scip.database.source.DbBase;
import scip.database.util.DataSourceUtil;
import scip.exception.WorkFlowException;
import scip.model.visualJson.*;
import scip.model.visualJson.analysis.*;
import scip.util.JsonUtil;
import scip.util.RandomUtil;
import scip.util.StringUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.stream.Collectors;

/**
 * @author ：scip
 * @version V1.0.0
 * @copyright 上海建科
 *
 */
@Slf4j
@Component
public class VisualDevTableCre {
    private static String relationField = "f_id";
    private static String tableField = "f_foreignId";
    @Autowired
    private DataSourceUtil dataSourceUtil;
    @Autowired
    private ConfigValueUtil configValueUtil;
    @Autowired
    private DataSourceApi dataSourceApi;
    @Autowired
    private DataModelApi dataModelApi;

    /**
     * 表单赋值tableName
     *
     * @param jsonArray
     * @param tableModels
     */
    private void fieldsTableName(JSONArray jsonArray, List<TableModel> tableModels) {
        for (int i = 0; i < jsonArray.size(); i++) {
            JSONObject jsonObject = (JSONObject) jsonArray.get(i);
            String scipkey = jsonObject.getJSONObject("__config__").getString("scipKey");
            if (FormEnum.card.getMessage().equals(scipkey) || FormEnum.row.getMessage().equals(scipkey) || FormEnum.tab.getMessage().equals(scipkey) || FormEnum.collapse.getMessage().equals(scipkey) || StringUtil.isEmpty(scipkey)) {
                JSONArray childArray = jsonObject.getJSONObject("__config__").getJSONArray("children");
                this.fieldsTableName(childArray, tableModels);
                jsonObject.getJSONObject("__config__").put("children", childArray);
            } else if (FormEnum.table.getMessage().equals(scipkey)) {
                JSONArray childrenList = new JSONArray();
                JSONArray children = jsonObject.getJSONObject("__config__").getJSONArray("children");
                String tableModel = "";
                for (int k = 0; k < children.size(); k++) {
                    JSONObject childrenObject = (JSONObject) children.get(k);
                    this.fieldsModel(childrenObject, tableModels);
                    if (StringUtil.isEmpty(tableModel)) {
                        tableModel = childrenObject.getJSONObject("__config__").getString("relationTable");
                    }
                    childrenList.add(childrenObject);
                }
                jsonObject.getJSONObject("__config__").put("tableName", tableModel);
                jsonObject.getJSONObject("__config__").put("children", childrenList);
            } else {
                this.fieldsModel(jsonObject, tableModels);
            }
        }
    }

    /**
     * 赋值table
     *
     * @param jsonObject
     * @param tableModels
     */
    private TableModel fieldsModel(JSONObject jsonObject, List<TableModel> tableModels) {
        String vModel = jsonObject.getString("__vModel__");
        String relationField = StringUtil.isNotEmpty(jsonObject.getString("relationField")) ? jsonObject.getString("relationField") : "";
        String scipkey = jsonObject.getJSONObject("__config__").getString("scipKey");
        TableModel tableName = tableModels.stream().filter(t -> "1".equals(t.getTypeId())).findFirst().orElse(null);
        if (tableName != null) {
            jsonObject.getJSONObject("__config__").put("tableName", tableName.getTable());
        }
        List<TableModel> childTableAll = tableModels.stream().filter(t -> "0".equals(t.getTypeId())).collect(Collectors.toList());
        TableModel childTableaa = childTableAll.stream().filter(t -> t.getFields().stream().filter(k -> k.getField().equals(vModel)).count() > 0).findFirst().orElse(null);
        if (childTableaa != null) {
            jsonObject.getJSONObject("__config__").put("relationTable", childTableaa.getTable());
        }
        if (FormEnum.relationFormAttr.getMessage().equals(scipkey) || FormEnum.popupAttr.getMessage().equals(scipkey)) {
            if (StringUtil.isNotEmpty(relationField)) {
                Boolean isSubTable = jsonObject.getJSONObject("__config__").getBooleanValue("isSubTable");
                String model = relationField.split("_scipTable_")[0];
                jsonObject.put("relationField", model + "_scipTable_" + tableName.getTable() + (isSubTable ? "0" : "1"));
            }
        }
        return childTableaa;
    }

    /**
     * 创建表
     *
     * @return
     */
    public List<TableModel> tableList(VisualTableModel visualTableModel) throws WorkFlowException {
        //是否启用租户
        boolean isTenant = TenantDataSourceUtil.isTenantColumn();
        JSONArray jsonArray = visualTableModel.getJsonArray();
        List<FormAllModel> formAllModel = visualTableModel.getFormAllModel();
        String table = visualTableModel.getTable();
        String linkId = visualTableModel.getLinkId();
        String fullName = visualTableModel.getFullName();
        int primaryKey = visualTableModel.getPrimaryKey();
        List<TableModel> tableModelList = new LinkedList<>();
        Map<String, String> tableNameList = new HashMap<>();
        DbLinkEntity dbLink = dataSourceApi.getInfo(linkId);
        String type = dbLink != null ? dbLink.getDbType() : dataSourceUtil.getDbType();
        boolean isUpperCase = (DbBase.DM.equals(type) || DbBase.ORACLE.equals(type));
        boolean isLowerCase = (DbBase.POSTGRE_SQL.equals(type) || DbBase.KINGBASE_ES.equals(type));
        table = tableName(table, isUpperCase, isLowerCase);
        relationField = tableName(relationField, isUpperCase, isLowerCase);
        tableField = tableName(tableField, isUpperCase, isLowerCase);
        try {
            List<DbFieldModel> fieldList = new ArrayList<>();
            Map<String, List<DbFieldModel>> tableListAll = new HashMap<>();
            for (FormAllModel model : formAllModel) {
                if (FormEnum.mast.getMessage().equals(model.getScipKey())) {
                    FieLdsModel fieLdsModel = model.getFormColumnModel().getFieLdsModel();
                    this.fieldList(fieLdsModel, table, fieldList);
                } else if (FormEnum.table.getMessage().equals(model.getScipKey())) {
                    String tableName = "ct" + RandomUtil.uuId();
                    FormColumnTableModel fieLdsModel = model.getChildList();
                    List<DbFieldModel> tableList = new ArrayList<>();
                    String tableModel = fieLdsModel.getTableModel();
                    List<FieLdsModel> fieldsList = fieLdsModel.getChildList().stream().map(t -> t.getFieLdsModel()).collect(Collectors.toList());
                    for (FieLdsModel tableFieLdsModel : fieldsList) {
                        this.fieldList(tableFieLdsModel, tableName, tableList);
                    }
                    this.dbTableField(tableList, true, primaryKey);
                    tableNameList.put(tableModel, tableName);
                    tableListAll.put(tableModel, tableList);
                }
            }
            List<String> field = new ArrayList<>();
            field.add("f_version");
            field.add("f_flowtaskid");
            if (isTenant){
                field.add(configValueUtil.getMultiTenantColumn());
            }
            List<String> label = new ArrayList<>();
            label.add("乐观锁");
            label.add("流程任务主键");
            if (isTenant){
                label.add("租户id");
            }

            for (int i = 0; i < field.size(); i++) {
                String model = field.get(i);
                String dataType = "f_version".equals(model) ? "int" : "varchar";
                String comment = label.get(i);
                DbFieldModel fieldForm = new DbFieldModel();
                fieldForm.setNullSign(DbFieldConst.NULL);
                fieldForm.setDataType(dataType);
                fieldForm.setLength("255");
                fieldForm.setIsPrimaryKey(false);
                fieldForm.setField(model);
                fieldForm.setComment(comment);
                fieldForm.setIsAutoIncrement(false);
                fieldList.add(fieldForm);
            }
            this.dbTableField(fieldList, false, primaryKey);
            List<DbTableFieldModel> dbTableList = new ArrayList<>();
            //创建子表
            for (String key : tableListAll.keySet()) {
                String tableName = tableName(tableNameList.get(key), isUpperCase, isLowerCase);
                List<DbFieldModel> datableList = tableListAll.get(key);
                this.tableModel(tableModelList, datableList, tableName, table, true);
                if (isTenant){
                    DbFieldModel dbFieldModel = new DbFieldModel();
                    dbFieldModel.setNullSign(DbFieldConst.NULL);
                    dbFieldModel.setDataType("varchar");
                    dbFieldModel.setLength("255");
                    dbFieldModel.setIsPrimaryKey(false);
                    dbFieldModel.setField(configValueUtil.getMultiTenantColumn());
                    dbFieldModel.setComment("租户id");
                    dbFieldModel.setIsAutoIncrement(false);
                    datableList.add(dbFieldModel);
                }
                DbTableFieldModel dbTable = this.dbTable(linkId, tableName, datableList, true, fullName);
                dbTableList.add(dbTable);
            }
            this.tableModel(tableModelList, fieldList, table, table, false);
            DbTableFieldModel dbTable = this.dbTable(linkId, table, fieldList, false, fullName);
            dbTableList.add(dbTable);
            dataModelApi.createTable(dbTableList);
            this.fieldsTableName(jsonArray, tableModelList);
        } catch (Exception e) {
            e.printStackTrace();
            log.error("表新增错误:{}", e.getMessage());
            throw new WorkFlowException("表新增错误:" + e.getMessage());
        }
        return tableModelList;
    }

    /**
     * 表名
     *
     * @param tableName
     * @param isUpperCase
     * @param isLowerCase
     * @return
     */
    private String tableName(String tableName, boolean isUpperCase, boolean isLowerCase) {
        String resultName = isUpperCase ? tableName.toUpperCase() : isLowerCase ? tableName.toLowerCase() : tableName;
        return resultName;
    }

    /**
     * 获取表单字段
     *
     * @param fieLdsModel
     * @param tableList
     */
    private void fieldList(FieLdsModel fieLdsModel, String table, List<DbFieldModel> tableList) {
        String vmodel = fieLdsModel.getVModel();
        String lable = fieLdsModel.getConfig().getLabel();
        String scipkey = fieLdsModel.getConfig().getScipKey();
        fieLdsModel.getConfig().setTableName(table);
        if (StringUtil.isNotEmpty(vmodel)) {
            DbFieldModel fieldForm = new DbFieldModel();
            fieldForm.setNullSign(DbFieldConst.NULL);
            fieldForm.setDataType("varchar");
            fieldForm.setLength("255");
            fieldForm.setIsPrimaryKey(false);
            if (StringUtil.isNotEmpty(fieLdsModel.getVModel())) {
                List<String> text = new ArrayList() {{
                    add(ScipKeyConsts.UPLOADIMG);
                    add(ScipKeyConsts.UPLOADFZ);
                    add(ScipKeyConsts.ADDRESS);
                }};
                if (text.contains(scipkey)) {
                    fieldForm.setDataType("text");
                }
                if (scipkey.equals(ScipKeyConsts.EDITOR)){
                    fieldForm.setDataType("longtext");
                }
                List<String> date = new ArrayList() {{
                    add(ScipKeyConsts.MODIFYTIME);
                    add(ScipKeyConsts.CREATETIME);
                    add(ScipKeyConsts.DATE);
                }};
                if (date.contains(scipkey)) {
                    fieldForm.setDataType("datetime");
                }
                if (ScipKeyConsts.NUM_INPUT.equals(scipkey)) {
                    fieldForm.setDataType("decimal");
                    fieldForm.setLength("65,0");
                }
                fieldForm.setField(vmodel);
                fieldForm.setComment(lable);
                tableList.add(fieldForm);
            }
        }
    }

    /**
     * 创建主外键字段
     *
     * @param tableList
     * @param isforeign
     */
    private void dbTableField(List<DbFieldModel> tableList, boolean isforeign, int primaryKey) {
        boolean uuid = primaryKey == 1;
        DbFieldModel tableKey = new DbFieldModel();
        tableKey.setNullSign(DbFieldConst.NOT_NULL);
        tableKey.setDataType(!uuid ? "int" : "varchar");
        tableKey.setLength("50");
        tableKey.setIsPrimaryKey(true);
        tableKey.setField(relationField);
        tableKey.setIsAutoIncrement(!uuid);
        tableKey.setComment("主键");
        tableList.add(tableKey);
        if (isforeign) {
            DbFieldModel tableForeignKey = new DbFieldModel();
            tableForeignKey.setNullSign(DbFieldConst.NULL);
            tableForeignKey.setDataType("varchar");
            tableForeignKey.setLength("50");
            tableForeignKey.setIsPrimaryKey(false);
            tableForeignKey.setField(tableField);
            tableForeignKey.setComment("外键");
            tableList.add(tableForeignKey);
        }
    }

    /**
     * 组装字段list
     *
     * @param tableModelList
     * @param dbtable
     * @param table
     * @param mastTable
     * @param isforeign
     */
    private void tableModel(List<TableModel> tableModelList, List<DbFieldModel> dbtable, String table, String mastTable, boolean isforeign) {
        TableModel tableModel = new TableModel();
        tableModel.setRelationField(isforeign ? relationField : "");
        tableModel.setRelationTable(isforeign ? mastTable : "");
        tableModel.setTable(table);
        tableModel.setComment(isforeign ? "子表" : "主表");
        tableModel.setTableField(isforeign ? tableField : "");
        tableModel.setTypeId(isforeign ? "0" : "1");
        tableModel.setFields(JsonUtil.getJsonToList(dbtable, TableFields.class));
        tableModelList.add(tableModel);
    }

    /**
     * 组装创表字段
     *
     * @param linkId
     * @param tableName
     * @param tableFieldList
     * @param isforeign
     * @return
     */
    private DbTableFieldModel dbTable(String linkId, String tableName, List<DbFieldModel> tableFieldList, boolean isforeign, String fullName) {
        DbTableFieldModel dbTable = new DbTableFieldModel();
        dbTable.setDbLinkId(linkId);
        dbTable.setTable(tableName);
        dbTable.setDbFieldModelList(tableFieldList);
        String s = isforeign ? "子表" : "主表";
        if (fullName.contains("&")) {//自动生成表备注的时候带&符号创建不成功问题
            fullName=fullName.replace("&", " ");
        }
        dbTable.setComment(String.format("%s-%s", fullName, s));
        return dbTable;
    }
}
