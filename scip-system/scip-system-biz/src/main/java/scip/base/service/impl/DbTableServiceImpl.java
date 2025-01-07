package scip.base.service.impl;

import scip.base.service.DbLinkService;
import scip.base.service.DbTableService;
import scip.base.util.dbutil.TableUtil;
import scip.constant.MsgCode;
import scip.database.model.dto.PrepSqlDTO;
import scip.database.model.entity.DbLinkEntity;
import scip.database.datatype.db.interfaces.DtInterface;
import scip.database.datatype.viewshow.ViewDataTypeEnum;
import scip.database.datatype.viewshow.constant.DtViewConst;
import scip.database.model.dbfield.DbFieldModel;
import scip.database.model.dbtable.DbTableFieldModel;
import scip.database.model.dto.DbConnDTO;
import scip.database.model.page.DbTableDataForm;
import scip.database.model.page.JdbcPageMod;
import scip.database.source.impl.DbPostgre;
import scip.database.sql.enums.base.SqlComEnum;
import scip.database.sql.util.SqlFastUtil;
import scip.database.sql.util.SqlFrameUtil;
import scip.database.util.*;
import scip.exception.DataException;
import scip.util.StringUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 数据管理
 *
 * @author scip
 * @version V1.0.0
 * @copyright 上海建科
 *
 */
@Slf4j
@Service
public class DbTableServiceImpl implements DbTableService {

    @Autowired
    private DbLinkService dblinkService;
    @Autowired
    private DbTableService dbTableService;

    @Override
    public List<DbTableFieldModel> getList(String dbLinkId) throws Exception {
        DbLinkEntity dbLinkEntity = dblinkService.getResource(dbLinkId);
        return SqlFastUtil.getTableList(dbLinkEntity);
    }

    @Override
    public DbTableFieldModel getTable(String dbLinkId, String table) throws Exception {
        DbLinkEntity dbLinkEntity = dblinkService.getResource(dbLinkId);
        return SqlFastUtil.getTable(dbLinkEntity, table);
    }

    @Override
    public List<DbFieldModel> getFieldList(String dbLinkId, String table) throws Exception {
        DbLinkEntity dbLinkEntity = dblinkService.getResource(dbLinkId);
        return SqlFastUtil.getFieldList(dbLinkEntity, table);
    }

    @Override
    public boolean isExistTable(String dbLinkId, String table) throws Exception {
        DbLinkEntity dbLinkEntity = dblinkService.getResource(dbLinkId);
        return SqlFastUtil.isExistTable(dbLinkEntity, table);
    }

    @Override
    public boolean dropExistsTable(String dbLinkId, String table) throws Exception {
        DbLinkEntity dbLinkEntity = dblinkService.getResource(dbLinkId);
        if(isExistTable(dbLinkId, table)){
            return SqlFastUtil.dropTable(dbLinkEntity, table);
        }
        return true;
    }

    @Override
    public List<Map<String, Object>> getData(DbTableDataForm dbTableDataForm, String dbLinkId, String table) throws Exception {
        DbLinkEntity dbLinkEntity = dblinkService.getResource(dbLinkId);
        JdbcPageMod result = new JdbcPageMod();
        String orderKey = dbTableDataForm.getField();
        if (dbLinkEntity != null) {
            List<Object> dataList = new ArrayList<>();
            if(DbTypeUtil.checkPostgre(dbLinkEntity)){
                table = DbPostgre.getTable(table);
                orderKey = DbPostgre.getTable(orderKey);
                String schema = dbLinkEntity.getDbSchema();
                if(StringUtil.isNotEmpty(schema)){
                    table = schema + "." + table;
                }
            }
            StringBuilder sql = new StringBuilder(SqlComEnum.SELECT_TABLE.getOutSql(table));
            //模糊查询
            if (!StringUtil.isEmpty(dbTableDataForm.getKeyword()) && !StringUtil.isEmpty(orderKey)) {
                sql.append(" where " + orderKey + " like ?");
                dataList.add("%" + SqlFrameUtil.keyWordTrim(dbTableDataForm.getKeyword()) + "%");
            }
            result = JdbcUtil.queryPage(
                    new PrepSqlDTO(sql.toString(), dataList).withConn(dbLinkEntity),
                    orderKey,
                    (int) dbTableDataForm.getCurrentPage(),
                    (int) dbTableDataForm.getPageSize())
                    .setIsLowerCase(true).setIsAlias(true).get();
        }
        dbTableDataForm.setTotal(result.getTotalRecord());
        return (List<Map<String, Object>>)result.getDataList();
    }

    @Override
    public int getSum(String dbLinkId,String table)throws Exception {
        return SqlFastUtil.getSum(dbLinkId, table);
    }

    /**=====================增删改========================**/

    @Override
    public void delete(String dbLinkId, String table) throws Exception {
        DbLinkEntity dbLinkEntity = dblinkService.getResource(dbLinkId);
        if (!sumExistFlag(dbLinkId, table)) {
            if (TableUtil.checkRepetition(table)) {
                throw new DataException("系统自带表,不允许被修改");
            }
        }else {
            throw new DataException("表已经被使用,不允许被编辑");
        }
        try {
            SqlFastUtil.dropTable(dbLinkEntity, table);
        }catch (Exception e){
            throw new DataException(e.getMessage());
        }
    }

    @Override
    public int createTable(DbTableFieldModel dbTableFieldModel) throws Exception {
        DbLinkEntity dbLinkEntity = dblinkService.getResource(dbTableFieldModel.getDbLinkId());
        // 数据库编码查询校验 (打印模板校验)
        String opeDb = dbLinkEntity.getDbType();
        String creDb =  dbTableFieldModel.getDbEncode();
        if(StringUtil.isNotEmpty(creDb)  && !creDb.equals(opeDb)){
            throw new DataException(MsgCode.DB008.get() + "：" + creDb +  " -> " + opeDb);
        }
        // 表重名判断
        if (isExistTable(dbTableFieldModel.getDbLinkId(), dbTableFieldModel.getTable())) {
            return 0;
        }
        // 表主键检验
        checkPrimary(dbTableFieldModel.getDbFieldModelList(), dbLinkEntity.getDbType());
        // 创建表
        SqlFastUtil.creTable(dbLinkEntity, dbTableFieldModel);
        return 1;
    }

    @Override
    public void update(DbTableFieldModel dbTableFieldModel) throws Exception {
        DbLinkEntity dbLinkEntity = dblinkService.getResource(dbTableFieldModel.getDbLinkId());
        if (!sumExistFlag(dbTableFieldModel.getDbLinkId(), dbTableFieldModel.getUpdateOldTable())) {
            if (TableUtil.checkRepetition(dbTableFieldModel.getUpdateNewTable())) {
                throw new DataException("系统自带表,不允许被修改");
            }
        }else {
            throw new DataException("表已经被使用,不允许被编辑");
        }
        //临时表名
        String oldTable = dbTableFieldModel.getUpdateOldTable();
        String signTableName = oldTable + "_" + TableUtil.getStringRandom(5);
        try{
            // 第一步：旧表改名（临时表名）(表名无法用?占位符的方式)
            SqlFastUtil.reTableName(dbLinkEntity, oldTable, signTableName);
            // 第二步：创建新表 (成功则删除旧表，失败则回滚)
            SqlFastUtil.creTable(dbLinkEntity, new DbTableFieldModel(
                    dbTableFieldModel.getUpdateNewTable(),
                    dbTableFieldModel.getComment(),
                    dbTableFieldModel.getDbFieldModelList()));
        }catch (Exception e){
            // 旧表改回原名(回滚conn.rollback()无法滚回ALTER语句等DDL操作语句)
            SqlFastUtil.reTableName(dbLinkEntity, signTableName, oldTable);
            throw e;
        }
//        getFieldList(dbLinkEntity.getId(),oldTable);
//        SqlFastUtil.batchInsert(dbLinkEntity,);
        // 第三步：删除旧表   20240923不删除旧表，保留记录
//        SqlFastUtil.dropTable(dbLinkEntity, signTableName);
    }

    @Override
    public void addField(DbTableFieldModel dbTableFieldModel) throws Exception {
        DbLinkEntity dbLinkEntity = dblinkService.getResource(dbTableFieldModel.getDbLinkId());
        SqlFastUtil.addField(dbLinkEntity, dbTableFieldModel.getUpdateNewTable(), dbTableFieldModel.getDbFieldModelList());
    }

    @Override
    public DbTableFieldModel getDbTableModel(String dbLinkId, String tableName)throws Exception {
        NotTenantPluginHolder.setNotSwitchFlag();
        DbTableFieldModel dbTableModel = getList(dbLinkId).stream().filter(m -> m.getTable().equals(tableName)).findFirst().orElse(null);
        if(dbTableModel != null){
            dbTableModel.setDbFieldModelList(getFieldList(dbLinkId, tableName));
            return dbTableModel;
        }else {
            throw new DataException("未找到此表：" + tableName);
        }
    }

    /**================复用代码==================**/

    /**
     * 检查主键
     * @param tableFieldList  表字段集合
     * @throws DataException ignore
     */
    private void checkPrimary(List<DbFieldModel> tableFieldList, String dbEncode) throws Exception {
        // 默认主键为字符串类型
        // 主键会自动添加"非空"限制，所以不用做判断。(为空不加语句，且数据库默认字段可为空)
        int autoIncrementNum = 0;
        for(DbFieldModel field : tableFieldList) {
            if(field.getIsAutoIncrement() != null && field.getIsAutoIncrement()){
                // 一张表最多只有一个自增主键，且此字段必须为primary key或者unique key。
                autoIncrementNum += 1;
                if(autoIncrementNum > 1){
                    throw new DataException("一张表最多只运行有一个自增主键");
                }
                if(!(field.getDataType().equals(DtViewConst.INT) || field.getDataType().equals(DtViewConst.BIGINT))){
                    throw new DataException("自增字段类型必须为数字类型");
                }
                if(!field.getIsPrimaryKey()){
                    throw new DataException("自增字段类型必须为主键");
                }
            }else {
                if (field.getIsPrimaryKey()) {
                    Method method = ViewDataTypeEnum.class.getMethod("getDt" + dbEncode + "Enum");
                    DtInterface primaryVarcharEnum = (DtInterface)(method.invoke(ViewDataTypeEnum.VARCHAR));
                    // 非自增时必须为字符串类型的雪花ID
                    if(!((field.getDataType().equals(DtViewConst.VARCHAR) || field.getDataType().equals(primaryVarcharEnum.getDataType())))){
                        throw new DataException("主键必须为\"字符串\"类型。");
                    }
                }
            }
        }
    }

    /**
     * 存在数据不可修改
     *
     * @param dbLinkId   连接id
     * @param tableName 表名
     * @return ignore
     * @throws DataException ignore
     */
    private Boolean sumExistFlag(String dbLinkId, String tableName) throws Exception {
        DbTableFieldModel table = getTable(dbLinkId, tableName);
        //表存在判断
        if (table != null) {
            Integer sum = table.getSum();
            if (sum != null) {
                log.debug("表的数据总数sum是：" + sum);

            } else {
                sum = dbTableService.getSum(dbLinkId, tableName);
                /*throw new DataException("数据库表总数出现异常，导致无法删除。");*/
            }
            if (sum != 0 && sum > 0) {
                return true;
            } else {
                log.debug("表的数据表信息：" + table);
                return false;
            }
        } else {
            throw new DataException("该表已被删除，或者不存在，请刷新页面后再尝试。");
        }
    }

}
