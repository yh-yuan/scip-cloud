package scip.base.service.impl;

import com.alibaba.fastjson.JSONArray;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import scip.base.entity.DictionaryDataEntity;
import scip.base.entity.DictionaryTypeEntity;
import scip.base.entity.OperatorRecordEntity;
import scip.base.entity.PrintDevEntity;
import scip.base.mapper.PrintDevMapper;
import scip.base.model.printdev.PaginationPrint;
import scip.base.model.printdev.PrintDevTreeModel;
import scip.base.model.printdev.PrintTableTreeModel;
import scip.base.model.printdev.vo.PrintDevVO;
import scip.base.service.*;
import scip.base.util.PrintDevUtil;
import scip.config.ConfigValueUtil;
import scip.constant.MsgCode;
import scip.database.model.dbfield.JdbcColumnModel;
import scip.database.model.dto.PrepSqlDTO;
import scip.database.model.entity.DbLinkEntity;
import scip.database.util.DataSourceUtil;
import scip.database.util.JdbcUtil;
import scip.exception.DataException;
import scip.permission.UserApi;
import scip.permission.entity.UserEntity;
import scip.util.JsonUtil;
import scip.util.StringUtil;
import scip.util.UserProvider;
import scip.util.treeutil.SumTree;
import scip.util.treeutil.newtreeutil.TreeDotUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.sql.Connection;
import java.util.*;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.function.Function;

/**
 * 打印模板-服务实现类
 *
 * @author scip YY
 * @version V1.0.0
 * @copyright 上海建科
 *
 */
@Service
public class PrintDevServiceImpl extends ServiceImpl<PrintDevMapper, PrintDevEntity> implements IPrintDevService {

    @Autowired
    private DictionaryDataService dictionaryDataService;
    @Autowired
    private DictionaryTypeService dictionaryTypeService;
    @Autowired
    private UserApi userApi;
    @Autowired
    private UserProvider userProvider;
    @Autowired
    private ConfigValueUtil configValueUtil;
    @Autowired
    private DataSourceUtil dataSourceUtil;
    @Autowired
    private DbLinkService dbLinkService;
    @Autowired
    private DbTableService dbTableService;
    @Autowired
    private PrintDevMapper printDevMapper;

    @Override
    public List<PrintDevEntity> getList(PaginationPrint paginationPrint) {
        QueryWrapper<PrintDevEntity> queryWrapper = new QueryWrapper<>();
        if (StringUtil.isNotEmpty(paginationPrint.getKeyword())) {
            queryWrapper.lambda().and(
                    t-> t.like(PrintDevEntity::getFullName, paginationPrint.getKeyword()).or().like(PrintDevEntity::getEnCode, paginationPrint.getKeyword())
            );
        }
        if (StringUtil.isNotEmpty(paginationPrint.getCategory())) {
            queryWrapper.lambda().eq(PrintDevEntity::getCategory, paginationPrint.getCategory());
        }
        queryWrapper.lambda().orderByAsc(PrintDevEntity::getSortCode).orderByDesc(PrintDevEntity::getCreatorTime);
        Page<PrintDevEntity> page = new Page<>(paginationPrint.getCurrentPage(), paginationPrint.getPageSize());
        IPage<PrintDevEntity> iPage = this.page(page, queryWrapper);
        return paginationPrint.setData(iPage.getRecords(), page.getTotal());
    }

    @Override
    public List<PrintDevVO> getTreeModel() throws Exception {
        QueryWrapper<PrintDevEntity> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().orderByAsc(PrintDevEntity::getSortCode).orderByDesc(PrintDevEntity::getCreatorTime);
        return setTreeModel(this.list(queryWrapper));
    }

    @Override
    public List<PrintDevVO> getTreeModel(Integer type) throws Exception {
        QueryWrapper<PrintDevEntity> query = new QueryWrapper<>();
        query.lambda().eq(PrintDevEntity::getType, type).orderByAsc(PrintDevEntity::getSortCode).orderByDesc(PrintDevEntity::getCreatorTime);
        List<PrintDevEntity> printEntityList = this.list(query);
        return setTreeModel(printEntityList);
    }

    private List<PrintDevVO> setTreeModel(List<PrintDevEntity> printEntityList) throws Exception {
        String encode = "printDev";
        //数据字典缺失
        DictionaryTypeEntity DictionaryType = dictionaryTypeService.getInfoByEnCode(encode);
        if(DictionaryType == null){
            throw new Exception(MsgCode.PRI002.get());
        }
        List<DictionaryDataEntity> dicDataList = dictionaryDataService.
                getList(DictionaryType.getId());
        List<PrintDevTreeModel> modelAll = new LinkedList<>();
        //设置树形主节点（不显示没有子集的）
        for (DictionaryDataEntity dicEntity : dicDataList) {
            PrintDevTreeModel model = new PrintDevTreeModel();
            model.setFullName(dicEntity.getFullName());
            model.setId(dicEntity.getId());
            Long num = printEntityList.stream().filter(t -> t.getCategory().equals(dicEntity.getEnCode())).count();
            //编码底下存在的子节点总数
            if (num > 0) {
                model.setNum(Integer.parseInt(num.toString()));
                modelAll.add(model);
            }
        }
        List<String> userId = new ArrayList<>();
        printEntityList.forEach(t -> {
            userId.add(t.getCreatorUserId());
            if (StringUtil.isNotEmpty(t.getLastModifyUserId())) {
                userId.add(t.getLastModifyUserId());
            }
        });
        List<UserEntity> userList = userApi.getUserName(userId);
        //设置子节点分支
        for (PrintDevEntity printEntity : printEntityList) {
            DictionaryDataEntity dicDataEntity = dicDataList.stream()
                    .filter(t -> t.getEnCode().equals(printEntity.getCategory())).findFirst().orElse(null);
            //如果字典存在则装入容器
            PrintDevTreeModel model = JsonUtil.getJsonToBean(printEntity, PrintDevTreeModel.class);
            if (dicDataEntity != null) {
                //创建者
                UserEntity creatorUser = userList.stream().filter(t -> t.getId().equals(model.getCreatorUser())).findFirst().orElse(null);
                model.setCreatorUser(creatorUser != null ? creatorUser.getRealName() + "/" + creatorUser.getAccount() : "");
                //修改人
                UserEntity lastmodifyuser = userList.stream().filter(t -> t.getId().equals(model.getLastModifyUser())).findFirst().orElse(null);
                model.setLastModifyUser(lastmodifyuser != null ? lastmodifyuser.getRealName() + "/" + lastmodifyuser.getAccount() : "");

                model.setParentId(dicDataEntity.getId());
                modelAll.add(model);
            }
        }
        List<SumTree<PrintDevTreeModel>> trees = TreeDotUtils.convertListToTreeDot(modelAll);
        List<PrintDevVO> list = JsonUtil.getJsonToList(trees, PrintDevVO.class);
        return list;
    }

    @Override
    public Boolean checkNameExist(String fullName, String id) {
        QueryWrapper<PrintDevEntity> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().eq(PrintDevEntity::getFullName, fullName);
        if (!StringUtil.isEmpty(id)) {
            queryWrapper.lambda().ne(PrintDevEntity::getId, id);
        }
        return this.count(queryWrapper) > 0 ? true : false;
    }

    @Override
    public List<OperatorRecordEntity> getFlowTaskOperatorRecordList(String taskId) {
        List<OperatorRecordEntity> operatorRecordList = null;
        try {
            // TODO 不同库之间的表名大小写问题
            String sql = "SELECT * FROM flow_taskoperatorrecord WHERE F_TaskId = ? ORDER BY F_HandleTime";
            /*@Cleanup Connection conn = ConnUtil.getConn(dataSourceUtil);
            if(configValueUtil.isMultiTenancy()){
                if(DbTypeUtil.checkPostgre(dataSourceUtil)){
                    JdbcUtil.creUpDe(new PrepSqlDTO("SET SEARCH_path To " + userProvider.get().getTenantDbConnectionString() + "").withConn(dataSourceUtil, null));
                }
            }*/
            operatorRecordList = JdbcUtil.queryCustomMods(new PrepSqlDTO(sql, taskId).withConn(dataSourceUtil, null), OperatorRecordEntity.class);
            //已办人员
            List<UserEntity> userList = userApi.getList();
            operatorRecordList.forEach(or -> {
                or.setHandleTime(or.getHandleTimeOrigin().getTime());
                UserEntity userName = userList.stream().filter(t -> t.getId().equals(or.getHandleId())).findFirst().orElse(null);
                or.setUserName(userName != null ? userName.getRealName() + "/" + userName.getAccount() : "");
            });
        } catch (Exception e) {
            e.getMessage();
        }
        return operatorRecordList;
    }

    @Override
    public Map<String, Object> getDataBySql(String dbLinkId, String sqlTempLate) throws Exception {
        Map<String, Object> map = new TreeMap<>();
        MultiConsumer<Integer, List<List<JdbcColumnModel>>, DbLinkEntity>  consumer = (i, dataList, dbLinkEntity)->{
            if (i == 0) {
                //数据信息
                map.put("headTable", getDataMap(dataList));
            } else {
                //查询子表数据信息
                map.put("T" + i, getDataMap(dataList));
            }
        };
        sqlPrintCommon(dbLinkId, sqlTempLate, consumer);
        return map;
    }

    @FunctionalInterface
    private interface MultiConsumer<T, S, U>{
        void accept(T t, S s, U u);
    }

    @Override
    public List<SumTree<PrintTableTreeModel>> getPintTabFieldStruct(String dbLinkId, String sqlTempLate) throws Exception {
        List<PrintTableTreeModel> treeList = new ArrayList<>();
        MultiConsumer<Integer, List<List<JdbcColumnModel>>, DbLinkEntity>  consumer = (i, dataList, dbLinkEntity)->{
            PrintTableTreeModel printTable = new PrintTableTreeModel();
            Set<String> tableNameSet = new HashSet<>();
            String parentId;
            String headTable;
            if (i == 0) {
                parentId = "headTable";
                headTable = "主表:";
            } else {
                //查询子表 ==============
                parentId = "T" + i;
                headTable = parentId + ":";
            }
            printTable.setId(parentId);
            treeSetField(treeList, tableNameSet, dbLinkEntity, dataList.get(0), parentId);
            if(tableNameSet.size() > 0){
                printTable.setFullName(headTable + String.join("|", tableNameSet));
            }else {
                printTable.setFullName(headTable);
            }
            printTable.setParentId("struct");
            treeList.add(printTable);
        };
        sqlPrintCommon(dbLinkId, sqlTempLate, consumer);
        return TreeDotUtils.convertListToTreeDot(treeList);
    }


    private void sqlPrintCommon(String dbLinkId, String sqlTempLate, MultiConsumer<Integer, List<List<JdbcColumnModel>>, DbLinkEntity> consumer) throws Exception{
        DbLinkEntity dbLinkEntity = dbLinkService.getResource(dbLinkId);
        //转换json
        List<Map<String, Object>> sqlList = JsonUtil.getJsonToList(JSONArray.parseArray(sqlTempLate));
        // 遍历Sql语句
        for (int i = 0; i < sqlList.size(); i++) {
            List<List<JdbcColumnModel>> dataList;
            try {
                // 获取表字段信息集合
                String sql = sqlList.get(i).get("sql").toString();
                String addition = "SELECT major.* FROM\n" +
                        "\t(SELECT 1 AS tempColumn) AS temp\n" +
                        "LEFT JOIN \n" +
                        " \t({sql}) AS major\n" +
                        "ON \n" +
                        "\ttrue;";
                sql = addition.replace("{sql}", sql);
                dataList = JdbcUtil.queryJdbcColumns(new PrepSqlDTO(sql).withConn(dbLinkEntity)).setIsValue(true).get();
                if (dataList.size() == 0) {
                    dataList = (JdbcUtil.queryJdbcColumns(new PrepSqlDTO(sql).withConn(dbLinkEntity)).setIsValue(false).get());
                }
            } catch (DataException e) {
                throw new Exception(MsgCode.PRI005.get().replace("{index}", Integer.toString(i + 1)) + e.getMessage());
            }
            if (i == 0) {
                // 查询主表 ==============
                //获取表头信息(第一条且单条信息)
                if (dataList.size() > 1) {
                    throw new Exception(MsgCode.PRI003.get());
                } else if (dataList.size() == 0) {
                    throw new Exception(MsgCode.PRI004.get());
                }
            }
            consumer.accept(i, dataList, dbLinkEntity);
        }
    }

    public void treeSetField(List<PrintTableTreeModel> list, Set<String> tableNameSet, DbLinkEntity dbLinkEntity, List<JdbcColumnModel> dbJdbcModelList, String parentId) {
        for (Map<String, String> mapOne : getFieldMap(dbLinkEntity, dbJdbcModelList, tableNameSet)) {
            PrintTableTreeModel fieldModel = new PrintTableTreeModel();
            fieldModel.setId(mapOne.get("field"));
            fieldModel.setFullName(mapOne.get("fieldName"));
            fieldModel.setParentId(parentId);
            list.add(fieldModel);
        }
    }

    private List<Map<String, Object>> getDataMap(List<List<JdbcColumnModel>> dbJdbcModelList) {
        List<Map<String, Object>> mapList = new ArrayList<>();
        for (List<JdbcColumnModel> mods : dbJdbcModelList) {
            Map<String, Object> map = new HashMap<>(16);
            for (JdbcColumnModel mod : mods) {
                map.put(mod.getLabel(), mod.getValue());
            }
            mapList.add(map);
        }
        return mapList;
    }

    private List<Map<String, String>> getFieldMap(DbLinkEntity dbLinkEntity, List<JdbcColumnModel> dbJdbcModelList, Set<String> tableNameSet) {
        List<Map<String, String>> mapList = new ArrayList<>();
        for (JdbcColumnModel model : dbJdbcModelList) {
            // 获取表名
            Map<String, String> map = new HashMap<>();
            map.put("field", model.getLabel());
            // 部分数据库，无法从元数据中查出表名，比如Oracle
            if(StringUtil.isNotEmpty(model.getTable())){
                tableNameSet.add(model.getTable());
                String fieldComment = PrintDevUtil.compareGetColumnComment(dbLinkEntity, model.getTable(), model.getField());
                fieldComment = fieldComment != null ? fieldComment : "";
                map.put("fieldName", model.getField() + " (" + fieldComment + ")");
            }else {
                map.put("fieldName", model.getField());
            }
            mapList.add(map);
        }
        return mapList;
    }

    @Override
    public void creUpdateCheck(PrintDevEntity printDevEntity, Boolean fullNameCheck, Boolean encodeCheck) throws Exception{
        String fullName = printDevEntity.getFullName();
        String encode = printDevEntity.getEnCode();
        // 名称长度验证
        if(fullName.length() > 80){
            throw  new Exception(MsgCode.EXIST005.get());
        }
        QueryWrapper<PrintDevEntity> query = new QueryWrapper<>();
        //重名验证
        if(fullNameCheck){
            query.lambda().eq(PrintDevEntity::getFullName, fullName);
            if (printDevMapper.selectList(query).size() > 0) {
                throw  new Exception(MsgCode.EXIST003.get());
            }
        }
        //编码验证
        if(encodeCheck){
            query.clear();
            query.lambda().eq(PrintDevEntity::getEnCode, encode);
            if (printDevMapper.selectList(query).size() > 0) {
                throw  new Exception(MsgCode.EXIST002.get());
            }
        }
    }

}
