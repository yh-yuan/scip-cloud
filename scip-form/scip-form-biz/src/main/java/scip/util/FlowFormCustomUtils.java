package scip.util;

import cn.hutool.core.util.ObjectUtil;
import lombok.extern.slf4j.Slf4j;
import scip.base.DataSourceApi;
import scip.base.UserInfo;
import scip.database.model.entity.DbLinkEntity;
import scip.database.util.ConnUtil;
import scip.database.util.DynamicDataSourceUtil;
import scip.entity.FlowFormEntity;
import scip.exception.DataException;
import scip.exception.WorkFlowException;
import scip.mapper.FlowFormDataMapper;
import scip.model.flow.DataModel;
import scip.model.visualJson.FieLdsModel;
import scip.model.visualJson.FormCloumnUtil;
import scip.model.visualJson.FormDataModel;
import scip.model.visualJson.TableModel;
import scip.model.visualJson.analysis.FormAllModel;
import scip.model.visualJson.analysis.FormEnum;
import scip.model.visualJson.analysis.FormMastTableModel;
import scip.model.visualJson.analysis.RecursionForm;
import scip.permission.UserApi;
import scip.permission.entity.UserEntity;
import lombok.Cleanup;
import org.mybatis.dynamic.sql.BasicColumn;
import org.mybatis.dynamic.sql.SqlBuilder;
import org.mybatis.dynamic.sql.SqlTable;
import org.mybatis.dynamic.sql.render.RenderingStrategies;
import org.mybatis.dynamic.sql.select.render.SelectStatementProvider;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.io.*;
import java.sql.Clob;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.*;
import java.util.stream.Collectors;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import java.sql.Clob;
import java.sql.SQLException;
import java.util.List;
/**
 * 自定义流程表单处理
 *
 * @author scip
 * @version V1.0.0
 * @copyright scip
 *
 */
@Slf4j
@Component
public class FlowFormCustomUtils {
    @Autowired
    private DataSourceApi dblinkApi;
    @Autowired
    private UserProvider userProvider;
    @Autowired
    private UserApi userApi;
    @Autowired
    private FlowFormDataUtil flowDataUtil;
    @Autowired
    private FlowFormDataMapper flowFormDataMapper;
    @Autowired
    private FormInfoUtils formInfoUtils;
    @Autowired
    private FormCheckUtils formCheckUtils;

    public void create(FlowFormEntity flowFormEntity, String id, Map<String, Object> map, UserEntity delegateUser) throws WorkFlowException {
        FormDataModel formData = JsonUtil.getJsonToBean(flowFormEntity.getPropertyJson(), FormDataModel.class);
        List<FieLdsModel> list = JsonUtil.getJsonToList(formData.getFields(), FieLdsModel.class);
        List<TableModel> tableModels = JsonUtil.getJsonToList(flowFormEntity.getTableJson(), TableModel.class);
        DbLinkEntity linkEntity = StringUtil.isNotEmpty(flowFormEntity.getDbLinkId()) ? dblinkApi.getInfo(flowFormEntity.getDbLinkId()) : null;
        //是否开启并发锁
        Boolean concurrency = false;
        Integer primaryKeyPolicy = formData.getPrimaryKeyPolicy();
        if (formData.getConcurrencyLock()) {
            //初始化version值
            map.put("f_version", 0);
            concurrency = true;
        }
        //单行唯一校验
        String b = formCheckUtils.checkForm(list, map, linkEntity, tableModels, primaryKeyPolicy, null);
        if (StringUtil.isNotEmpty(b)) {
            throw new WorkFlowException(b + "不能重复");
        }
        String mainId = id;
        UserEntity userEntity;
        UserInfo userInfo = userProvider.get();
        if (delegateUser != null) {
            delegateUser.setId(userInfo.getUserId());
            userEntity = delegateUser;
        } else {
            userEntity = JsonUtil.getJsonToBean(userApi.getInfo(userInfo.getUserId()).getData(), UserEntity.class);
        }
        DataModel dataModel = DataModel.builder().dataNewMap(map).fieLdsModelList(list).tableModelList(tableModels).mainId(mainId).link(linkEntity).userEntity(userEntity).concurrencyLock(concurrency).primaryKeyPolicy(primaryKeyPolicy).build();
        flowDataUtil.create(dataModel);
    }

    public void update(FlowFormEntity flowFormEntity, String id, Map<String, Object> map) throws WorkFlowException, SQLException, DataException {
        FormDataModel formData = JsonUtil.getJsonToBean(flowFormEntity.getPropertyJson(), FormDataModel.class);
        List<TableModel> tableModels = JsonUtil.getJsonToList(flowFormEntity.getTableJson(), TableModel.class);
        TableModel mainT = tableModels.stream().filter(t -> t.getTypeId().equals("1")).findFirst().orElse(null);
        DbLinkEntity linkEntity = StringUtil.isNotEmpty(flowFormEntity.getDbLinkId()) ? dblinkApi.getInfo(flowFormEntity.getDbLinkId()) : null;
        List<FieLdsModel> list = JsonUtil.getJsonToList(formData.getFields(), FieLdsModel.class);
        //是否开启并发锁
        Boolean isConcurrencyLock = false;
        Integer primaryKeyPolicy = formData.getPrimaryKeyPolicy();
        if (formData.getConcurrencyLock()) {
            if (map.get("f_version") == null) {
                map.put("f_version", 0);
            } else {
                boolean version = flowDataUtil.getVersion(mainT.getTable(), linkEntity, map, id, primaryKeyPolicy);
                if (!version) {
                    throw new WorkFlowException("当前表单原数据已被调整，请重新进入该页面编辑并提交数据");
                } else {
                    Integer vs = Integer.valueOf(String.valueOf(map.get("f_version")));
                    map.put("f_version", vs + 1);
                }
            }
            isConcurrencyLock = true;
        }

        String b = formCheckUtils.checkForm(list, map, linkEntity, tableModels, primaryKeyPolicy, id);
        if (StringUtil.isNotEmpty(b)) {
            throw new WorkFlowException(b + "不能重复");
        }
        UserInfo userInfo = userProvider.get();
        UserEntity userEntity = JsonUtil.getJsonToBean(userApi.getInfo(userInfo.getUserId()).getData(), UserEntity.class);
        DataModel dataModel = DataModel.builder().dataNewMap(map).fieLdsModelList(list).tableModelList(tableModels).mainId(id).link(linkEntity).userEntity(userEntity).concurrencyLock(isConcurrencyLock).primaryKeyPolicy(primaryKeyPolicy).build();
        flowDataUtil.update(dataModel);
    }

    public void saveOrUpdate(FlowFormEntity flowFormEntity, String id, Map<String, Object> map, UserEntity delegateUser) throws WorkFlowException, SQLException, DataException {
        FormDataModel formData = JsonUtil.getJsonToBean(flowFormEntity.getPropertyJson(), FormDataModel.class);
        List<TableModel> tableModels = JsonUtil.getJsonToList(flowFormEntity.getTableJson(), TableModel.class);
        TableModel mainT = tableModels.stream().filter(t -> t.getTypeId().equals("1")).findFirst().orElse(null);
        DbLinkEntity linkEntity = StringUtil.isNotEmpty(flowFormEntity.getDbLinkId()) ? dblinkApi.getInfo(flowFormEntity.getDbLinkId()) : null;
        Integer primaryKeyPolicy = formData.getPrimaryKeyPolicy();
        SqlTable sqlTable = SqlTable.of(mainT.getTable());
        long count = formCheckUtils.getCount(id, sqlTable, mainT, linkEntity, primaryKeyPolicy);
        if (count > 0) {
            this.update(flowFormEntity, id, map);
        } else {
            this.create(flowFormEntity, id, map, delegateUser);
        }
    }

    public Map<String, Object> info(FlowFormEntity flowFormEntity, String id) {
        Map<String, Object> allDataMap = new HashMap<>();

        FormDataModel formData = JsonUtil.getJsonToBean(flowFormEntity.getPropertyJson(), FormDataModel.class);
        //是否开启并发锁
        String version = "";
        if (formData.getConcurrencyLock()) {
            //查询
            version = "f_version";
        }

        Integer primaryKeyPolicy = formData.getPrimaryKeyPolicy();
        boolean isSnowFlake = primaryKeyPolicy == 1;

        List<FieLdsModel> list = JsonUtil.getJsonToList(formData.getFields(), FieLdsModel.class);
        List<TableModel> tableModelList = JsonUtil.getJsonToList(flowFormEntity.getTableJson(), TableModel.class);
        RecursionForm recursionForm = new RecursionForm();
        recursionForm.setList(list);
        recursionForm.setTableModelList(tableModelList);
        List<FormAllModel> formAllModel = new ArrayList<>();

        FormCloumnUtil.recursionForm(recursionForm, formAllModel);
        //form的属性
        List<FormAllModel> mast = formAllModel.stream().filter(t -> FormEnum.mast.getMessage().equals(t.getScipKey())).collect(Collectors.toList());
        List<FormAllModel> table = formAllModel.stream().filter(t -> FormEnum.table.getMessage().equals(t.getScipKey())).collect(Collectors.toList());
        List<FormAllModel> mastTable = formAllModel.stream().filter(t -> FormEnum.mastTable.getMessage().equals(t.getScipKey())).collect(Collectors.toList());

        TableModel mainTable = tableModelList.stream().filter(t -> t.getTypeId().equals("1")).findFirst().orElse(null);

        DbLinkEntity linkEntity = dblinkApi.getInfo(flowFormEntity.getDbLinkId());
        try {
            DynamicDataSourceUtil.switchToDataSource(linkEntity);
            @Cleanup Connection conn = ConnUtil.getConnOrDefault(linkEntity);
            //获取主键
            String pKeyName = flowDataUtil.getKey(conn, mainTable.getTable(), primaryKeyPolicy);
            //主表所有数据
            SqlTable mainSqlTable = SqlTable.of(mainTable.getTable());
            SelectStatementProvider render = SqlBuilder.select(mainSqlTable.allColumns()).from(mainSqlTable).where(mainSqlTable.column(pKeyName), SqlBuilder.isEqualTo(id)).build().render(RenderingStrategies.MYBATIS3);
            Map<String, Object> mainAllMap = flowFormDataMapper.selectOneMappedRow(render);
            if (mainAllMap == null) {
                return new HashMap<>();
            }
            mainAllMap=exchangeClob(mainAllMap);
            //主表
            List<String> mainTableFields = mast.stream().filter(m -> StringUtil.isNotEmpty(m.getFormColumnModel().getFieLdsModel().getVModel()))
                    .map(s -> s.getFormColumnModel().getFieLdsModel().getVModel()).collect(Collectors.toList());
            if (StringUtil.isNotEmpty(version)) {
                mainTableFields.add(version);
            }
            mainTableFields.add(pKeyName);
            List<BasicColumn> mainTableBasicColumn = mainTableFields.stream().map(m -> SqlTable.of(mainTable.getTable()).column(m)).collect(Collectors.toList());
            SelectStatementProvider mainRender = SqlBuilder.select(mainTableBasicColumn).from(mainSqlTable).where(mainSqlTable.column(pKeyName), SqlBuilder.isEqualTo(id)).build().render(RenderingStrategies.MYBATIS3);
            Map<String, Object> mainMap = flowFormDataMapper.selectOneMappedRow(mainRender);
            mainMap=  exchangeClob(mainAllMap);
            if (ObjectUtil.isNotEmpty(mainMap)) {
                 //todo 验证主键是否加入formData返回
                mainMap.put("id",  mainMap.getOrDefault(mainMap,""));
                //转换主表里的数据
                List<FieLdsModel> mainFieldList = mast.stream().filter(m -> StringUtil.isNotEmpty(m.getFormColumnModel().getFieLdsModel().getVModel()))
                        .map(t -> t.getFormColumnModel().getFieLdsModel()).collect(Collectors.toList());
                mainMap = formInfoUtils.swapDataInfoType(mainFieldList, mainMap);
                allDataMap.putAll(mainMap);
            }

            //列表子表
            Map<String, List<FormMastTableModel>> groupByTableNames = mastTable.stream().map(mt -> mt.getFormMastTableModel()).collect(Collectors.groupingBy(ma -> ma.getTable()));
            Iterator<Map.Entry<String, List<FormMastTableModel>>> entryIterator = groupByTableNames.entrySet().iterator();
            while (entryIterator.hasNext()) {
                Map.Entry<String, List<FormMastTableModel>> next = entryIterator.next();
                String childTableName = next.getKey();
                List<FormMastTableModel> childMastTableList = next.getValue();
                TableModel childTableModel = tableModelList.stream().filter(t -> t.getTable().equals(childTableName)).findFirst().orElse(null);
                SqlTable mastSqlTable = SqlTable.of(childTableName);
                List<BasicColumn> mastTableBasicColumn = childMastTableList.stream().filter(m -> StringUtil.isNotEmpty(m.getField())).map(m -> mastSqlTable.column(m.getField())).collect(Collectors.toList());
                String relation = isSnowFlake ? childTableModel.getRelationField().toLowerCase() : "f_flowtaskid";
                String relationValue = String.valueOf(FormPublicUtils.mapKeyToLower(mainAllMap).get(relation));
                SelectStatementProvider mastRender = SqlBuilder.select(mastTableBasicColumn).from(mastSqlTable).where(mastSqlTable.column(childTableModel.getTableField()), SqlBuilder.isEqualTo(relationValue)).build().render(RenderingStrategies.MYBATIS3);
                Map<String, Object> soloDataMap = flowFormDataMapper.selectOneMappedRow(mastRender);
                if (ObjectUtil.isNotEmpty(soloDataMap)) {
                    Map<String, Object> renameKeyMap = new HashMap<>();
                    for (Map.Entry entry : soloDataMap.entrySet()) {
                        FormMastTableModel model = childMastTableList.stream().filter(child -> child.getField().equalsIgnoreCase(String.valueOf(entry.getKey()))).findFirst().orElse(null);
                        renameKeyMap.put(model.getVModel(), entry.getValue());
                    }
                    List<FieLdsModel> columnChildFields = childMastTableList.stream().map(cl -> cl.getMastTable().getFieLdsModel()).collect(Collectors.toList());
                    renameKeyMap = formInfoUtils.swapDataInfoType(columnChildFields, renameKeyMap);
                    allDataMap.putAll(renameKeyMap);
                }
            }

            //设计子表
            Map<String, Object> finalMainAllMap1= mainAllMap;
            table.stream().map(t -> t.getChildList()).forEach(
                    t1 -> {
                        String childTableName = t1.getTableName();
                        TableModel tableModel = tableModelList.stream().filter(tm -> tm.getTable().equals(childTableName)).findFirst().orElse(null);
                        SqlTable childSqlTable = SqlTable.of(childTableName);
                        List<BasicColumn> childFields = t1.getChildList().stream().filter(t2 -> StringUtil.isNotEmpty(t2.getFieLdsModel().getVModel()))
                                .map(t2 -> childSqlTable.column(t2.getFieLdsModel().getVModel())).collect(Collectors.toList());
                        String relation = isSnowFlake ? tableModel.getRelationField().toLowerCase() : "f_flowtaskid";
                        String relationValue = String.valueOf(FormPublicUtils.mapKeyToLower(finalMainAllMap1).get(relation));
                        SelectStatementProvider childRender = SqlBuilder.select(childFields).from(childSqlTable).where(childSqlTable.column(tableModel.getTableField()), SqlBuilder.isEqualTo(relationValue)).build().render(RenderingStrategies.MYBATIS3);
                        try {
                            List<Map<String, Object>> childMapList = flowFormDataMapper.selectManyMappedRows(childRender);
                            if (ObjectUtil.isNotEmpty(childMapList)) {
                                List<FieLdsModel> childFieldModels = t1.getChildList().stream().map(t2 -> t2.getFieLdsModel()).collect(Collectors.toList());
                                childMapList = childMapList.stream().map(c1 -> {
                                    try {
                                        return formInfoUtils.swapDataInfoType(childFieldModels, c1);
                                    } catch (Exception e) {
                                        e.printStackTrace();
                                    }
                                    return c1;
                                }).collect(Collectors.toList());
                                Map<String, Object> childMap = new HashMap<>(1);
                                childMap.put(t1.getTableModel(), childMapList);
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
        return allDataMap;
    }
    public  static   Map<String, Object>  exchangeClob (Map<String, Object> mainAllMap) throws SQLException, IOException {
        Map<String, Object>  finalMainAllMap=new HashMap<>();
        //DM clob 处理
        // 遍历 Map 的每一个 entry
        for (Map.Entry<String, Object> entry : mainAllMap.entrySet()) {
            String key = entry.getKey();
            Object value = entry.getValue();

            // 检查 value 是否为 Clob 类型
            if (value instanceof Clob) {
                // value 是 Clob 类型
                Clob clobValue = (Clob) value;

                // 在这里处理 Clob 对象，例如转换为字符串
                String clobContent = convertClobToJsonString(clobValue);

                // 你可以将转换后的字符串重新放入 map 中，覆盖原来的 Clob 对象
                finalMainAllMap.put(key, clobContent);
            }
            // 如果 value 不是 Clob 类型，你可以在这里处理其他类型的数据
            else {
                finalMainAllMap.put(key,value);
            }
        }
        return finalMainAllMap;
    }
    public static String convertClobToJsonString(Clob clob) throws SQLException, IOException {
        InputStream inputStream=  getClobInputStream(clob);
        BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream));
        StringBuilder clobContentBuilder = new StringBuilder();
        String line;
        while ((line = reader.readLine()) != null) {
            clobContentBuilder.append(line);
        }
        reader.close();
        String clobContent = clobContentBuilder.toString();

        try {
            // 解析 JSON 字符串为 Java 对象列表
            List<JSONObject> dataList = JSON.parseArray(clobContent, JSONObject.class);
            // 将 Java 对象列表转换回 JSON 字符串
            return JSON.toJSONString(dataList);
        }catch (Exception ex){
        }
        return clobContent;
    }
    public static InputStream getClobInputStream(Clob clob) throws IOException, SQLException {
        // Read the content of Clob into a string.
        Reader reader = clob.getCharacterStream();
        StringBuilder sb = new StringBuilder();
        char[] buffer = new char[1024];
        int read;
        while ((read = reader.read(buffer)) != -1) {
            sb.append(buffer, 0, read);
        }
        reader.close();

        // Convert the string to a byte array using the desired charset.
        byte[] bytes = sb.toString().getBytes("UTF-8");

        // Create an InputStream from the byte array.
        return new ByteArrayInputStream(bytes);
    }
}
