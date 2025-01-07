package scip.base.controller;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import scip.base.ActionResult;
import scip.base.ActionResultCode;
import scip.base.DataSourceApi;
import scip.base.UserInfo;

import scip.base.entity.DictionaryDataEntity;
import scip.base.model.dblink.*;
import scip.base.service.DbLinkService;
import scip.base.service.DictionaryDataService;
import scip.base.service.DictionaryTypeService;
import scip.base.vo.ListVO;
import scip.base.vo.PaginationVO;
import scip.config.ConfigValueUtil;
import scip.constant.MsgCode;
import scip.database.util.DataSourceUtil;
import scip.database.util.TenantDataSourceUtil;
import scip.exception.DataException;
import scip.database.model.entity.DbLinkEntity;
import scip.permission.UserApi;
import scip.permission.entity.UserEntity;
import scip.util.*;
import scip.util.data.DataSourceContextHolder;
import scip.util.enums.DictionaryDataEnum;
import scip.util.treeutil.SumTree;
import scip.util.treeutil.newtreeutil.TreeDotUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 数据连接
 *
 * @author scip
 * @version V1.0.0
 * @copyright scip
 */
@Api(tags = "数据连接", value = "DataSource")
@RestController
@RequestMapping("/DataSource")
public class DbLinkController implements DataSourceApi {

    @Autowired
    private DbLinkService dblinkService;
    @Autowired
    private UserApi userApi;
    @Autowired
    private DictionaryDataService dictionaryDataService;
    @Autowired
    private DictionaryTypeService dictionaryTypeService;
    @Autowired
    private DataSourceUtil dataSourceUtil;
    @Autowired
    private ConfigValueUtil configValueUtil;


    /**
     * 1:列表
     *
     * @return ignore
     */
    @GetMapping("/Selector")
    @ApiOperation("获取数据连接下拉框列表")
    public ActionResult<ListVO<DbLinkSelectorListVO>> selectorList(String type) {
        UserInfo userInfo = UserProvider.getUser();
        boolean isTenant = false;
        if (userInfo != null && StringUtil.isNotEmpty(userInfo.getTenantId())) {
            isTenant = true;
        }
        List<DbLinkModel> modelAll = new LinkedList<>();
        //将主节点添加到容器当中=======
        List<DbLinkEntity> data = dblinkService.getList();
        //连接中类型所对应的字典集合
        List<DictionaryDataEntity> dataEntityList = dictionaryDataService.getList(dictionaryTypeService.getInfoByEnCode(DictionaryDataEnum.SYSTEM_DBLINK.getDictionaryTypeId()).getId());
        for (DictionaryDataEntity entity : dataEntityList) {
            DbLinkModel model = new DbLinkModel();
            model.setFullName(entity.getFullName());
            model.setParentId("-1");
            model.setId(entity.getId());
            Long num = data.stream().filter(t -> t.getDbType().equals(entity.getEnCode())).count();
            model.setNum(num);
            if (num > 0) {
                modelAll.add(model);
            }
        }
        //字典里存在则添加到容器当中=======
        for (DbLinkEntity entity : data) {
            DbLinkModel model = JsonUtil.getJsonToBean(entity, DbLinkModel.class);
            DictionaryDataEntity dataEntity = dataEntityList.stream().filter(t -> t.getEnCode().equals(entity.getDbType())).findFirst().orElse(null);
            if (dataEntity != null) {
                model.setParentId(dataEntity.getId());
                modelAll.add(model);
            }
        }
        List<SumTree<DbLinkModel>> trees = TreeDotUtils.convertListToTreeDot(modelAll);
        List<DbLinkSelectorListVO> list = new ArrayList<>();
        // type不为空时不返回默认库
        if (type == null && !isTenant) {
            DbLinkSelectorListVO defaultDb = new DbLinkSelectorListVO();
            defaultDb.setFullName("");
            DbLinkListVO dbLink = new DbLinkListVO();
            dbLink.setFullName("默认数据库");
            dbLink.setId("0");
            dbLink.setDbType(dataSourceUtil.getDbType());
            defaultDb.setChildren(Collections.singletonList(dbLink));
            list.add(defaultDb);
        }
        list.addAll(JsonUtil.getJsonToList(trees, DbLinkSelectorListVO.class));
        ListVO<DbLinkSelectorListVO> vo = new ListVO<>();
        vo.setList(list);
        return ActionResult.success(vo);
    }

    /**
     * 2:列表
     *
     * @param page 关键字
     * @return ignore
     */
    @GetMapping
    @ApiOperation("获取数据连接列表")
    public ActionResult getList(PaginationDbLink page) {
        List<DbLinkEntity> data = dblinkService.getList(page);
        List<String> userId = data.stream().map(t -> t.getCreatorUserId()).collect(Collectors.toList());
        List<String> lastUserId = data.stream().map(t -> t.getLastModifyUserId()).collect(Collectors.toList());
        List<UserEntity> userEntities = userApi.getUserName(userId);
        List<UserEntity> lastUserIdEntities = userApi.getUserName(lastUserId);
        List<DictionaryDataEntity> typeList = dictionaryDataService.getList(dictionaryTypeService.getInfoByEnCode(DictionaryDataEnum.SYSTEM_DBLINK.getDictionaryTypeId()).getId());
        List<DbLinkListVO> jsonToList = JsonUtil.getJsonToList(data, DbLinkListVO.class);
        List<DbLinkListVO> dbLinkList = new ArrayList<>();
        for (DbLinkListVO vo : jsonToList) {
            if(vo.getDeleteMark()==null || vo.getDeleteMark()==0) {
                //存在类型的字典对象
                DictionaryDataEntity dataEntity = typeList.stream().filter(t -> t.getEnCode().equals(vo.getDbType())).findFirst().orElse(null);
                if (dataEntity != null) {
                    vo.setDbType(dataEntity.getFullName());
                } else {
                    vo.setDbType("");
                }
                //创建者
                UserEntity creatorUser = userEntities.stream().filter(t -> t.getId().equals(vo.getCreatorUser())).findFirst().orElse(null);
                vo.setCreatorUser(creatorUser != null ? creatorUser.getRealName() + "/" + creatorUser.getAccount() : vo.getCreatorUser());
                //修改人
                UserEntity lastModifyUser = lastUserIdEntities.stream().filter(t -> t.getId().equals(vo.getLastModifyUser())).findFirst().orElse(null);
                vo.setLastModifyUser(lastModifyUser != null ? lastModifyUser.getRealName() + "/" + lastModifyUser.getAccount() : vo.getLastModifyUser());
                dbLinkList.add(vo);
            }
        }
        PaginationVO paginationVO = JsonUtil.getJsonToBean(page, PaginationVO.class);
        return ActionResult.page(dbLinkList, paginationVO);
    }

    /**
     * 3:单条数据连接
     *
     * @param id 主键
     * @return ignore
     * @throws DataException ignore
     */
    @GetMapping("/{id}")
    @ApiOperation("获取数据连接")
    public ActionResult<DbLinkInfoVO> get(@PathVariable("id") String id) throws DataException {
        return ActionResult.success(new DbLinkInfoVO().getDbLinkInfoVO(dblinkService.getInfo(XSSEscape.escape(id))));
    }

    /**
     * 4:新建数据连接
     *
     * @param dbLinkCreUpForm 新建数据连接表单对象
     * @return ignore
     */
    @PostMapping
    @ApiOperation("添加数据连接")
    public ActionResult<String> create(@RequestBody @Valid DbLinkCreUpForm dbLinkCreUpForm) {
        DbLinkEntity entity = dbLinkCreUpForm.getDbLinkEntity(dbLinkCreUpForm);
        if (dblinkService.isExistByFullName(entity.getFullName(), entity.getId())) {
            return ActionResult.fail(MsgCode.EXIST001.get());
        }
        dblinkService.create(entity);

        dblinkService.syncZYVisualData(entity, 0);
        return ActionResult.success("创建成功");
    }

    /**
     * 5:更新数据连接
     *
     * @param id              主键
     * @param dbLinkCreUpForm dto实体
     * @return ignore
     */
    @PostMapping("/Update/{id}")
    @ApiOperation("修改数据连接")
    public ActionResult<String> update(@PathVariable("id") String id, @RequestBody @Valid DbLinkCreUpForm dbLinkCreUpForm) {
        id = XSSEscape.escape(id);
        DbLinkEntity entity = dbLinkCreUpForm.getDbLinkEntity(dbLinkCreUpForm);
        if (dblinkService.isExistByFullName(entity.getFullName(), id)) {
            return ActionResult.fail(MsgCode.EXIST001.get());
        }
        if (!dblinkService.update(id, entity)) {
            return ActionResult.fail(MsgCode.FA002.get());
        }
        dblinkService.syncZYVisualData(entity, 0);
        return ActionResult.success(MsgCode.SU004.get());
    }

    /**
     * 6:删除
     *
     * @param id 主键
     * @return ignore
     */
    @GetMapping("/Delete/{id}")
    @ApiOperation("删除数据连接")
    public ActionResult<String> delete(@PathVariable("id") String id) {
        DbLinkEntity entity = dblinkService.getInfo(id);
        if (entity != null) {
            dblinkService.delete(entity);
            dblinkService.syncZYVisualData(entity, 1);
            return ActionResult.success(MsgCode.SU003.get());
        }
        return ActionResult.fail(MsgCode.FA003.get());
    }

    /**
     * 7:测试连接
     *
     * @param dbLinkBaseForm 数据连接参数
     * @return ignore
     * @throws DataException ignore
     */
    @PostMapping("/Actions/Test")
    @ApiOperation("测试连接")
    public ActionResult<String> test(@RequestBody DbLinkBaseForm dbLinkBaseForm) throws Exception {
        boolean data = dblinkService.testDbConnection(dbLinkBaseForm.getDbLinkEntity(dbLinkBaseForm));
        if (data) {
            return ActionResult.success("连接成功");
        } else {
            return ActionResult.fail("连接失败");
        }
    }

    /**
     * 信息
     *
     * @param id 主键
     * @return
     */
    @Override
    @GetMapping("/{id}/info")
    @ApiOperation("获取数据连接")
    public DbLinkEntity getInfo(@PathVariable("id") String id) {
        DbLinkEntity entity = dblinkService.getInfo(id);
        String dbSchema = entity.getDbSchema();
        if(entity.getDbType().equals("DM")) {
            entity.setDbName(dbSchema);
        }
        return entity;
    }

    @Override
    @GetMapping("/info/{id}/{tenantId}")
    public Object getInfo(@PathVariable("id") String id, @PathVariable("tenantId") String tenantId) {
        // 判断是否为多租户
        if (configValueUtil.isMultiTenancy()) {
            // 判断是不是从外面直接请求
            if (StringUtil.isNotEmpty(tenantId)) {
                //切换成租户库
                try {
                    TenantDataSourceUtil.switchTenant(tenantId);
                } catch (Exception e) {
                    return ActionResult.fail(ActionResultCode.SessionOverdue.getMessage());
                }
            } else {
                UserInfo userInfo = UserProvider.getUser();
                if (Objects.isNull(userInfo.getUserId())) {
                    return ActionResult.fail(ActionResultCode.SessionOverdue.getMessage());
                }
                DataSourceContextHolder.setDatasource(userInfo.getTenantId(), userInfo.getTenantDbConnectionString(), userInfo.isAssignDataSource());
            }
        }
        return dblinkService.getInfo(id) != null ? dblinkService.getInfo(id) : JsonUtil.getJsonToBean(dataSourceUtil, DbLinkEntity.class);
    }

    @Override
    @GetMapping("/getAllTables/{id}")
    public List<String> getAllTables(String id) {
        return dblinkService.getAllTables(id);
    }
}
