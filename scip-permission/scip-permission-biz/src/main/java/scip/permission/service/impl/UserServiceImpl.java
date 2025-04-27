package scip.permission.service.impl;

import cn.afterturn.easypoi.excel.ExcelExportUtil;
import cn.afterturn.easypoi.excel.entity.ExportParams;
import cn.afterturn.easypoi.excel.entity.enmus.ExcelType;
import cn.afterturn.easypoi.excel.entity.params.ExcelExportEntity;
import cn.scip.spring.file.storage.FileInfo;
import cn.scip.spring.file.storage.FileStorageService;
import com.baomidou.dynamic.datasource.annotation.DSTransactional;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import lombok.Cleanup;
import lombok.extern.slf4j.Slf4j;
import org.apache.poi.hssf.usermodel.HSSFWorkbook;
import org.apache.poi.ss.usermodel.Workbook;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.ObjectUtils;
import org.springframework.web.multipart.MultipartFile;
import scip.base.DictionaryDataApi;
import scip.base.Pagination;
import scip.base.entity.DictionaryDataEntity;
import scip.base.vo.DownloadVO;
import scip.config.ConfigValueUtil;
import scip.constant.FileTypeConstant;
import scip.database.source.DbBase;
import scip.database.util.DataSourceUtil;
import scip.file.FileApi;
import scip.file.FileUploadApi;
import scip.permission.constant.PermissionConst;
import scip.permission.entity.*;
import scip.permission.mapper.UserMapper;
import scip.permission.model.authorize.SaveBatchForm;
import scip.permission.model.user.*;
import scip.permission.service.*;
import scip.util.*;
import scip.util.data.DataSourceContextHolder;

import java.text.SimpleDateFormat;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 用户信息
 *
 * @author scip
 * @version V1.0.0
 * @copyright 上海建科
 */
@Service
@DSTransactional
@Slf4j
public class UserServiceImpl extends ServiceImpl<UserMapper, UserEntity> implements UserService {

    @Autowired
    private UserProvider userProvider;
    private static FileStorageService fileStorageService;
    @Autowired
    private UserRelationService userRelationService;
    @Autowired
    private RedisUtil redisUtil;
    @Autowired
    private OrganizeService organizeService;
    @Autowired
    private PositionService positionService;
    @Autowired
    private RoleService roleService;
    @Autowired
    private CacheKeyUtil cacheKeyUtil;
    @Autowired
    private DataSourceUtil dataSourceUtil;
    @Autowired
    private DictionaryDataApi dictionaryDataApi;
    @Autowired
    private OrganizeRelationService organizeRelationService;
    @Autowired
    private UserMapper userMapper;
    @Autowired
    private ConfigValueUtil configValueUtil;
    @Autowired
    private OrganizeAdministratorService organizeAdministratorService;
    @Autowired
    private FileUploadApi fileUploadApi;
    @Autowired
    private FileApi fileApi;
    @Autowired
    private AuthorizeService authorizeService;

    @Override
    public List<UserEntity> getList() {
        QueryWrapper<UserEntity> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().orderByAsc(UserEntity::getSortCode).orderByDesc(UserEntity::getCreatorTime);

        return this.list(queryWrapper);
    }

    @Override
    public List<UserEntity> getUserNameList(List<String> idList) {
        if (idList.size() > 0) {
            QueryWrapper<UserEntity> queryWrapper = new QueryWrapper<>();
            queryWrapper.lambda().in(UserEntity::getId, idList);
            return this.list(queryWrapper);
        }
        return new ArrayList<>();
    }

    @Override
    public List<UserEntity> getUserNameList(Set<String> idList) {
        if (idList.size() > 0) {
            QueryWrapper<UserEntity> queryWrapper = new QueryWrapper<>();
            queryWrapper.lambda().select(UserEntity::getId, UserEntity::getRealName).in(UserEntity::getId, idList);
            return this.list(queryWrapper);
        }
        return new ArrayList<>();
    }

    @Override
    public Map<String, Object> getUserMap() {
        QueryWrapper<UserEntity> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().select(UserEntity::getId, UserEntity::getRealName, UserEntity::getAccount);
        Map<String, Object> userMap = new HashMap<>();
        this.list(queryWrapper).stream().forEach(user -> userMap.put(user.getId(), user.getRealName() + "/" + user.getAccount()));
        return userMap;
    }

    @Override
    public Map<String, Object> getUserNameAndIdMap() {
        QueryWrapper<UserEntity> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().select(UserEntity::getId, UserEntity::getRealName, UserEntity::getAccount);
        Map<String, Object> userMap = new HashMap<>();
        this.list(queryWrapper).stream().forEach(user -> userMap.put(user.getRealName() + "/" + user.getAccount(), user.getId()));
        return userMap;
    }


    @Override
    public UserEntity getByRealName(String realName) {
        UserEntity userEntity = new UserEntity();
        QueryWrapper<UserEntity> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().eq(UserEntity::getRealName, realName);
        queryWrapper.lambda().select(UserEntity::getId);
        List<UserEntity> list = this.list(queryWrapper);
        if (list.size() > 0) {
            userEntity = list.get(0);
        }
        return userEntity;
    }

    @Override
    public List<UserEntity> getList(Pagination pagination, String organizeId, Boolean flag, Boolean filter) {
        // 定义变量判断是否需要使用修改时间倒序
        boolean filterLastTime = false;
        String userId = UserProvider.getLoginUserId();
        QueryWrapper<UserEntity> queryWrapper = new QueryWrapper<>();
        if (flag) {
            queryWrapper.lambda().ne(UserEntity::getAccount, userId);
        }
        if (filter) {
            queryWrapper.lambda().ne(UserEntity::getId, "admin");
        }
        //组织机构
        if (!StringUtil.isEmpty(organizeId)) {
            List<String> orgIdList = organizeService.getUnderOrganizationss(organizeId);
            PageHelper.startPage((int) pagination.getCurrentPage(), (int) pagination.getPageSize());
            // 用户id
            List<String> query = new ArrayList<>(16);
            String dbSchema = "";
            String dbName = "";
            // 判断是否为多租户
            if (configValueUtil.isMultiTenancy()) {
                dbSchema = DataSourceContextHolder.getDatasourceName();
                dbName = DataSourceContextHolder.getDatasourceName();
            } else {
                dbSchema = dataSourceUtil.getDbSchema();
                dbName = dataSourceUtil.getDbName();
            }
            String keyword = null;
            if (StringUtil.isNotEmpty(pagination.getKeyword())) {
                keyword = "%" + pagination.getKeyword() + "%";
            }
            if (DbBase.KINGBASE_ES.equalsIgnoreCase(dataSourceUtil.getDbType())) {
                query = userMapper.queryKingbase(organizeId, orgIdList, keyword, dbSchema);
            } else if (DbBase.ORACLE.equalsIgnoreCase(dataSourceUtil.getDbType())) {
                query = userMapper.queryOracle(organizeId, orgIdList, keyword);
            } else if (DbBase.DM.equalsIgnoreCase(dataSourceUtil.getDbType())) {
                query = userMapper.queryDm(organizeId, orgIdList, keyword, dbSchema);
            } else if (DbBase.POSTGRE_SQL.equalsIgnoreCase(dataSourceUtil.getDbType())) {
                query = userMapper.queryPostgre(organizeId, orgIdList, keyword);
            } else {
                query = userMapper.query(organizeId, orgIdList, keyword);
            }
            PageInfo pageInfo = new PageInfo(query);
            // 赋值分页参数
            pagination.setTotal(pageInfo.getTotal());
            pagination.setCurrentPage(pageInfo.getPageNum());
            pagination.setPageSize(pageInfo.getPageSize());
            if (pageInfo.getList().size() > 0) {
                // 存放返回结果
                List<UserEntity> entityList = new ArrayList<>(16);
                for (Object userIds : pageInfo.getList()) {
                    QueryWrapper<UserEntity> queryWrapper1 = new QueryWrapper<>();
                    queryWrapper1.lambda().eq(UserEntity::getId, userIds);
                    entityList.add(this.getOne(queryWrapper1));
                }
                return entityList;
            } else {
                return new ArrayList<>();
            }
        }
        if (!userProvider.get().getIsAdministrator()) {
            // 通过权限转树
            List<OrganizeAdministratorEntity> listss = organizeAdministratorService.getOrganizeAdministratorEntity(UserProvider.getLoginUserId());
            Set<String> orgIds = new HashSet<>(16);
            // 判断自己是哪些组织的管理员
            listss.stream().forEach(t -> {
                if (t != null) {
                    if (t.getThisLayerSelect() != null && t.getThisLayerSelect() == 1) {
                        orgIds.add(t.getOrganizeId());
                    }
                    if (t.getSubLayerSelect() != null && t.getSubLayerSelect() == 1) {
                        List<String> underOrganizations = organizeService.getUnderOrganizations(t.getOrganizeId());
                        orgIds.addAll(underOrganizations);
                    }
                }
            });
            List<String> list1 = new ArrayList<>(orgIds);
            // 得到所有有权限的组织
            List<OrganizeEntity> organizeName = organizeService.getOrganizeName(list1);
            // 用户关系表得到所有的人
            List<String> collect = organizeName.stream().map(OrganizeEntity::getId).collect(Collectors.toList());
            List<UserRelationEntity> listByObjectIdAll = userRelationService.getListByOrgId(collect);
            List<String> collect1 = listByObjectIdAll.stream().map(UserRelationEntity::getUserId).distinct().collect(Collectors.toList());
            return getUserNames(collect1, pagination, false, false);
        }
        //关键字（账户、姓名、手机）
        if (!StringUtil.isEmpty(pagination.getKeyword())) {
            filterLastTime = true;
            queryWrapper.lambda().and(
                    t -> t.like(UserEntity::getAccount, pagination.getKeyword())
                            .or().like(UserEntity::getRealName, pagination.getKeyword())
                            .or().like(UserEntity::getMobilePhone, pagination.getKeyword())
            );
        }
        //排序
        queryWrapper.lambda().orderByAsc(UserEntity::getSortCode).orderByDesc(UserEntity::getCreatorTime);
        if (filterLastTime) {
            queryWrapper.lambda().orderByDesc(UserEntity::getLastModifyTime);
        }
        Page<UserEntity> page = new Page<>(pagination.getCurrentPage(), pagination.getPageSize());
        IPage<UserEntity> iPage = this.page(page, queryWrapper);
        return pagination.setData(iPage.getRecords(), iPage.getTotal());
    }


    @Override
    public List<UserEntity> getList(Pagination pagination, String organizeId, Boolean flag, Boolean filter, String tenantId) {
        // 定义变量判断是否需要使用修改时间倒序
        boolean filterLastTime = false;
        String userId = UserProvider.getLoginUserId();
        QueryWrapper<UserEntity> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().eq(UserEntity::getTenantId, tenantId);
        if (flag) {
            queryWrapper.lambda().ne(UserEntity::getId, userId);
        }
        if (filter) {
            queryWrapper.lambda().ne(UserEntity::getAccount, "admin");
        }
        //组织机构,下级组织
        if (!StringUtil.isEmpty(organizeId)) {
            List<String> orgIdList = organizeService.getUnderOrganizationss(organizeId, tenantId);
            PageHelper.startPage((int) pagination.getCurrentPage(), (int) pagination.getPageSize());
            // 用户id
            List<String> query = new ArrayList<>(16);
            String dbSchema = "";
            String dbName = "";
            // 判断是否为多租户
            if (configValueUtil.isMultiTenancy()) {
                dbSchema = DataSourceContextHolder.getDatasourceName();
                dbName = DataSourceContextHolder.getDatasourceName();
            } else {
                dbSchema = dataSourceUtil.getDbSchema();
                dbName = dataSourceUtil.getDbName();
            }
            String keyword = null;
            if (StringUtil.isNotEmpty(pagination.getKeyword())) {
                keyword = "%" + pagination.getKeyword() + "%";
            }
            //设置租户管理员,硬编码
            String roleId = null;
            RoleEntity userRole = roleService.selectForTenantRoleId(tenantId, "TENANTADMIN");
            if (userRole != null) {
                roleId = userRole.getId();
            }
            if (DbBase.KINGBASE_ES.equalsIgnoreCase(dataSourceUtil.getDbType())) {
                query = userMapper.queryKingbaseForRole(organizeId, orgIdList, keyword, dbSchema, roleId, PermissionConst.ROLE, tenantId);
            } else if (DbBase.ORACLE.equalsIgnoreCase(dataSourceUtil.getDbType())) {
                query = userMapper.queryOracleForRole(organizeId, orgIdList, keyword, roleId, PermissionConst.ROLE, tenantId);
            } else if (DbBase.DM.equalsIgnoreCase(dataSourceUtil.getDbType())) {
                query = userMapper.queryDmForRole(organizeId, orgIdList, keyword, dbSchema, roleId, PermissionConst.ROLE, tenantId);
            } else if (DbBase.POSTGRE_SQL.equalsIgnoreCase(dataSourceUtil.getDbType())) {
                query = userMapper.queryPostgreForRole(organizeId, orgIdList, keyword, roleId, PermissionConst.ROLE, tenantId);
            } else {
                query = userMapper.queryForRole(organizeId, orgIdList, keyword, roleId, PermissionConst.ROLE, tenantId);
            }
            PageInfo pageInfo = new PageInfo(query);
            // 赋值分页参数
            pagination.setTotal(pageInfo.getTotal());
            pagination.setCurrentPage(pageInfo.getPageNum());
            pagination.setPageSize(pageInfo.getPageSize());
            if (pageInfo.getList().size() > 0) {
                // 存放返回结果
                List<UserEntity> entityList = new ArrayList<>(16);
                for (Object userIds : pageInfo.getList()) {
                    QueryWrapper<UserEntity> queryWrapper1 = new QueryWrapper<>();
                    if (tenantId != null && !"".equals(tenantId) && !"null".equals(tenantId)) {
                        queryWrapper1.lambda().eq(UserEntity::getTenantId, tenantId);
                    }
                    queryWrapper1.lambda().eq(UserEntity::getId, userIds);
                    entityList.add(this.getOne(queryWrapper1));
                }
                return entityList;
            } else {
                return new ArrayList<>();
            }
        }
        if (!userProvider.get().getIsAdministrator()) {
            // 通过权限转树
            List<OrganizeAdministratorEntity> listss = organizeAdministratorService.getOrganizeAdministratorEntity(UserProvider.getLoginUserId(), tenantId);
            Set<String> orgIds = new HashSet<>(16);
            // 判断自己是哪些组织的管理员
            listss.stream().forEach(t -> {
                if (t != null) {
                    if (t.getThisLayerSelect() != null && t.getThisLayerSelect() == 1) {
                        orgIds.add(t.getOrganizeId());
                    }
                    if (t.getSubLayerSelect() != null && t.getSubLayerSelect() == 1) {
                        List<String> underOrganizations = organizeService.getUnderOrganizations(t.getOrganizeId(), tenantId);
                        orgIds.addAll(underOrganizations);
                    }
                }
            });
            List<String> list1 = new ArrayList<>(orgIds);
            // 得到所有有权限的组织
            List<OrganizeEntity> organizeName = organizeService.getOrganizeName(list1, tenantId);
            // 用户关系表得到所有的人
            List<String> collect = organizeName.stream().map(OrganizeEntity::getId).collect(Collectors.toList());
            List<UserRelationEntity> listByObjectIdAll = userRelationService.getListByOrgId(collect);
            List<String> collect1 = listByObjectIdAll.stream().map(UserRelationEntity::getUserId).distinct().collect(Collectors.toList());
            return getUserNames(collect1, pagination, false, false);
        }
        //关键字（账户、姓名、手机）
        if (!StringUtil.isEmpty(pagination.getKeyword())) {
            filterLastTime = true;
            queryWrapper.lambda().and(
                    t -> t.like(UserEntity::getAccount, pagination.getKeyword())
                            .or().like(UserEntity::getRealName, pagination.getKeyword())
                            .or().like(UserEntity::getMobilePhone, pagination.getKeyword())
            );
        }
        //排序
        queryWrapper.lambda().orderByAsc(UserEntity::getSortCode).orderByDesc(UserEntity::getCreatorTime);
        if (filterLastTime) {
            queryWrapper.lambda().orderByDesc(UserEntity::getLastModifyTime);
        }
        Page<UserEntity> page = new Page<>(pagination.getCurrentPage(), pagination.getPageSize());
        IPage<UserEntity> iPage = this.page(page, queryWrapper);
        return pagination.setData(iPage.getRecords(), iPage.getTotal());
    }


    @Override
    public List<UserEntity> getList(Pagination pagination) {
        // 定义变量判断是否需要使用修改时间倒序
        boolean filterLastTime = false;
        String userId = UserProvider.getLoginUserId();
        QueryWrapper<UserEntity> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().ne(UserEntity::getId, userId);
        queryWrapper.lambda().ne(UserEntity::getEnabledMark, 0);
        //关键字（账户、姓名、手机）
        if (!StringUtil.isEmpty(pagination.getKeyword())) {
            filterLastTime = true;
            queryWrapper.lambda().and(
                    t -> t.like(UserEntity::getAccount, pagination.getKeyword())
                            .or().like(UserEntity::getRealName, pagination.getKeyword())
                            .or().like(UserEntity::getMobilePhone, pagination.getKeyword())
            );
        }
        //排序
        queryWrapper.lambda().orderByAsc(UserEntity::getSortCode).orderByDesc(UserEntity::getCreatorTime);
        if (filterLastTime) {
            queryWrapper.lambda().orderByDesc(UserEntity::getLastModifyTime);
        }
        Page<UserEntity> page = new Page<>(pagination.getCurrentPage(), pagination.getPageSize());
        IPage<UserEntity> iPage = this.page(page, queryWrapper);
        return pagination.setData(iPage.getRecords(), iPage.getTotal());
    }

    @Override
    public List<UserEntity> getList(String keyword) {
        QueryWrapper<UserEntity> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().ne(UserEntity::getEnabledMark, 0);
        if (StringUtil.isNotEmpty(keyword)) {
            //通过关键字查询
            queryWrapper.lambda().and(
                    t -> t.like(UserEntity::getAccount, keyword)
                            .or().like(UserEntity::getRealName, keyword)
                            .or().like(UserEntity::getMobilePhone, keyword)
            );
        }
//        queryWrapper.lambda().select(UserEntity::getId, UserEntity::getAccount, UserEntity::getRealName);
        Page<UserEntity> page = new Page<>(1, 50);
        IPage<UserEntity> iPage = this.page(page, queryWrapper);
        return iPage.getRecords();
    }

    @Override
    public List<UserEntity> getListByOrganizeId(String organizeId, String keyword) {
        List<String> userIds = userRelationService.getListByObjectId(organizeId, PermissionConst.ORGANIZE).stream()
                .map(UserRelationEntity::getUserId).collect(Collectors.toList());
        QueryWrapper<UserEntity> query = new QueryWrapper<>();
        if (userIds.size() > 0) {
            query.lambda().in(UserEntity::getId, userIds);
            // 通过关键字查询
            if (StringUtil.isNotEmpty(keyword)) {
                query.lambda().and(
                        t -> t.like(UserEntity::getAccount, keyword)
                                .or().like(UserEntity::getRealName, keyword)
                );
            }
            // 只查询正常的用户
            query.lambda().eq(UserEntity::getEnabledMark, 1);
            query.lambda().orderByAsc(UserEntity::getSortCode).orderByDesc(UserEntity::getCreatorTime);
            return this.list(query);
        }
        return new ArrayList<>();
    }

    @Override
    public List<UserEntity> getListByManagerId(String managerId, String keyword) {
        QueryWrapper<UserEntity> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().eq(UserEntity::getManagerId, managerId);
        // 通过关键字查询
        if (StringUtil.isNotEmpty(keyword)) {
            queryWrapper.lambda().and(
                    t -> t.like(UserEntity::getAccount, keyword)
                            .or().like(UserEntity::getRealName, keyword)
            );
        }
        // 只查询正常的用户
        queryWrapper.lambda().eq(UserEntity::getEnabledMark, 1);
        queryWrapper.lambda().orderByAsc(UserEntity::getSortCode).orderByDesc(UserEntity::getCreatorTime);
        return this.list(queryWrapper);
    }

    @Override
    public List<UserEntity> getListByManagerIdForTenant(String managerId, String keyword, String tenantId) {
        QueryWrapper<UserEntity> queryWrapper = new QueryWrapper<>();
        if (tenantId != null && !"".equals(tenantId) && !"null".equals(tenantId)) {
            queryWrapper.lambda().eq(UserEntity::getTenantId, tenantId);
        }
        queryWrapper.lambda().eq(UserEntity::getManagerId, managerId);
        // 通过关键字查询
        if (StringUtil.isNotEmpty(keyword)) {
            queryWrapper.lambda().and(
                    t -> t.like(UserEntity::getAccount, keyword)
                            .or().like(UserEntity::getRealName, keyword)
            );
        }
        // 只查询正常的用户
        queryWrapper.lambda().eq(UserEntity::getEnabledMark, 1);
        queryWrapper.lambda().orderByAsc(UserEntity::getSortCode).orderByDesc(UserEntity::getCreatorTime);
        return this.list(queryWrapper);
    }

    @Override
    public UserEntity getInfo(String id) {
        QueryWrapper<UserEntity> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().eq(UserEntity::getId, String.valueOf(id));
        return this.getOne(queryWrapper);
    }

    @Override
    public UserEntity getInfoForTenantId(String id, String tenantId) {
        QueryWrapper<UserEntity> queryWrapper = new QueryWrapper<>();
        if (tenantId != null && !"".equals(tenantId) && !"null".equals(tenantId)) {
            queryWrapper.lambda().eq(UserEntity::getTenantId, tenantId);
        }
        queryWrapper.lambda().eq(UserEntity::getId, String.valueOf(id));

        return this.getOne(queryWrapper);
    }

    @Override
    public UserEntity getUserByAccount(String account) {
        QueryWrapper<UserEntity> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().eq(UserEntity::getAccount, account);
        return this.getOne(queryWrapper);
    }

    @Override
    public UserEntity getUserByMobile(String mobile) {
        QueryWrapper<UserEntity> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().eq(UserEntity::getMobilePhone, mobile);
        return this.getOne(queryWrapper);
    }

    @Override
    public boolean isExistByAccount(String account) {
        QueryWrapper<UserEntity> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().eq(UserEntity::getAccount, account);
        UserEntity entity = this.getOne(queryWrapper);
        if (entity != null) {
            return true;
        }
        return false;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean create(UserEntity entity) throws Exception {
        //添加用户 初始化
        String userId = RandomUtil.uuId();
        entity.setId(userId);
        entity.setSecretkey(RandomUtil.uuId());
        entity.setPassword(Md5Util.getStringMd5(entity.getPassword().toLowerCase() + entity.getSecretkey().toLowerCase()));
        entity.setIsAdministrator(0);
        entity.setCreatorUserId(UserProvider.getLoginUserId());
        saveOrUpdateCommon(userId, entity);
        this.save(entity);
        return true;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public String createAndReturnId(UserEntity entity) throws Exception {
        //根据账号判重
        LambdaQueryWrapper<UserEntity> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(UserEntity::getAccount, entity.getAccount());
        queryWrapper.eq(UserEntity::getTenantId, entity.getTenantId());
        List<UserEntity> repeatList = this.list(queryWrapper);
        if (repeatList != null && repeatList.size() > 0) {
            if (ObjectUtils.isEmpty(entity.getRealName()) || !repeatList.get(0).getRealName().equals(entity.getRealName())) {
                return "经办人填写错误-" + repeatList.get(0).getRealName();
            }
            return repeatList.get(0).getId();
        }
        //添加用户 初始化
        String userId = RandomUtil.uuId();
        entity.setId(userId);
        entity.setSecretkey(RandomUtil.uuId());
        entity.setPassword(Md5Util.getStringMd5(entity.getPassword().toLowerCase() + entity.getSecretkey().toLowerCase()));
        entity.setIsAdministrator(0);
        entity.setCreatorUserId(UserProvider.getLoginUserId());
        saveOrUpdateCommon(userId, entity);
        this.save(entity);
        return entity.getId();
    }


    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean create(UserEntity entity, String tenantId) throws Exception {
        //添加用户 初始化
        String userId = RandomUtil.uuId();
        entity.setId(userId);
        entity.setSecretkey(RandomUtil.uuId());
        entity.setPassword(Md5Util.getStringMd5(entity.getPassword().toLowerCase() + entity.getSecretkey().toLowerCase()));
        entity.setIsAdministrator(0);
        entity.setCreatorUserId(UserProvider.getLoginUserId());
        saveOrUpdateCommon(userId, entity, tenantId);

        this.save(entity);
        return true;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean update(String userId, UserEntity entity) throws Exception {
        String role = entity.getRoleId();
        String[] spilt = role.split(",");
        List<UserRelationEntity> relationList = userRelationService.getListByObjectType(userId, PermissionConst.ROLE);
        for (UserRelationEntity item : relationList) {
            userRelationService.removeById(item);
        }
        for (String roleId : spilt) {
            UserRelationEntity userRelationEntity = new UserRelationEntity();
            userRelationEntity.setUserId(userId);
            userRelationEntity.setObjectType(PermissionConst.ROLE);
            userRelationEntity.setObjectId(roleId);
            userRelationService.saveOrUpdate(userRelationEntity);
        }
        //更新用户
        entity.setId(userId);
        entity.setLastModifyTime(DateUtil.getNowDate());
        entity.setLastModifyUserId(UserProvider.getLoginUserId());
        //获取头像
        String headIcon = entity.getHeadIcon();
        if (StringUtil.isNotEmpty(headIcon)) {
            String[] headIcons = entity.getHeadIcon().split("/");
            if (headIcons.length > 0) {
                headIcon = headIcons[headIcons.length - 1];
            }
        }
        saveOrUpdateCommon(userId, entity);
        this.updateById(entity);
        return true;
    }

    private Boolean saveOrUpdateCommon(String userId, UserEntity entity, String tenantId) {
        List<String> userAllOrgIds = Arrays.asList(entity.getOrganizeId().split(","));
        List<String> userAllRoleIds = StringUtil.isNotEmpty(entity.getRoleId()) ? Arrays.asList(entity.getRoleId().split(",")) : new ArrayList<>();

        // 更新用户关系（组织/角色）
        List<UserRelationEntity> relationList = new ArrayList<>();
        setUserRelation(relationList, PermissionConst.ORGANIZE, userAllOrgIds, entity, tenantId);
        setUserRelation(relationList, PermissionConst.ROLE, userAllRoleIds, entity, tenantId);
        if (userId != null) {
            // 删除用户关联
            userRelationService.deleteAllByUserId(userId);
            log.info("删除用户关联成功");
        }
        if (relationList.size() > 0) {
            userRelationService.saveBatch(relationList);
            log.info("插入用户关联成功");

        }

        /*========== 自动设置登陆权限的默认组织、自动设置默认岗位 ==========*/
        String majorOrgId = "";
        UserEntity userEntity = this.getInfoForTenantId(userId, entity.getTenantId());
        if (userEntity != null) {
            // 原本主组织
            majorOrgId = userEntity.getOrganizeId();
        }
        majorOrgId = organizeRelationService.autoGetMajorOrganizeId(userId, userAllOrgIds, majorOrgId, entity.getTenantId());
        entity.setOrganizeId(majorOrgId);
        //没有岗位
        entity.setPositionId("");
        entity.setQuickQuery(PinYinUtil.getFirstSpell(entity.getRealName()));
        //清理获取所有用户的redis缓存
        redisUtil.remove(cacheKeyUtil.getAllUser());
        return true;
    }

    private void setUserRelation(List<UserRelationEntity> relationList, String objectType, List<String> ids, UserEntity userEntity, String tenantId) {
        for (String id : ids) {
            UserRelationEntity relationEntity = new UserRelationEntity();
            relationEntity.setId(RandomUtil.uuId());
            relationEntity.setObjectType(objectType);
            relationEntity.setObjectId(id);
            relationEntity.setUserId(userEntity.getId());
            relationEntity.setCreatorTime(userEntity.getCreatorTime());
            relationEntity.setCreatorUserId(userEntity.getCreatorUserId());
            relationEntity.setTenantId(userEntity.getTenantId());
            relationEntity.setTenantId(tenantId);
            relationList.add(relationEntity);
        }
    }

    private Boolean saveOrUpdateCommon(String userId, UserEntity entity) {
        List<String> userAllOrgIds = Arrays.asList(entity.getOrganizeId().split(","));
        List<String> userAllPosIds = StringUtil.isNotEmpty(entity.getPositionId()) ? Arrays.asList(entity.getPositionId().split(",")) : new ArrayList<>();
        List<String> userAllRoleIds = StringUtil.isNotEmpty(entity.getRoleId()) ? Arrays.asList(entity.getRoleId().split(",")) : new ArrayList<>();

        // 更新用户关系（组织/岗位/角色）
        List<UserRelationEntity> relationList = new ArrayList<>();
        setUserRelation(relationList, PermissionConst.ORGANIZE, userAllOrgIds, entity);
        setUserRelation(relationList, PermissionConst.POSITION, userAllPosIds, entity);
        setUserRelation(relationList, PermissionConst.ROLE, userAllRoleIds, entity);
        if (userId != null) {
            // 删除用户关联
            userRelationService.deleteAllByUserId(userId);
            log.info("删除用户关联成功");
        }
        if (relationList.size() > 0) {
            userRelationService.saveBatch(relationList);
            log.info("插入用户关联成功");

        }

        /*========== 自动设置登陆权限的默认组织、自动设置默认岗位 ==========*/
        String majorOrgId = "";
        String majorPosId = "0";
        UserEntity userEntity = this.getInfoForTenantId(userId, entity.getTenantId());
        if (userEntity != null) {
            // 原本的主岗、主组织
            majorOrgId = userEntity.getOrganizeId();
            majorPosId = userEntity.getPositionId();
        }
        majorOrgId = organizeRelationService.autoGetMajorOrganizeId(userId, userAllOrgIds, majorOrgId, entity.getTenantId());
        entity.setOrganizeId(majorOrgId);

        if (userAllPosIds.size() > 0) {
            entity.setPositionId(organizeRelationService.autoGetMajorPositionId(userId, majorOrgId, majorPosId, entity.getTenantId()));
        } else {
            entity.setPositionId("");
        }
        entity.setQuickQuery(PinYinUtil.getFirstSpell(entity.getRealName()));
        //清理获取所有用户的redis缓存
        redisUtil.remove(cacheKeyUtil.getAllUser());
        return true;
    }

    /**
     * 设置用户关联对象
     */
    private void setUserRelation(List<UserRelationEntity> relationList, String objectType, List<String> ids, UserEntity userEntity) {
        for (String id : ids) {
            UserRelationEntity relationEntity = new UserRelationEntity();
            relationEntity.setId(RandomUtil.uuId());
            relationEntity.setObjectType(objectType);
            relationEntity.setObjectId(id);
            relationEntity.setUserId(userEntity.getId());
            relationEntity.setCreatorTime(userEntity.getCreatorTime());
            relationEntity.setCreatorUserId(userEntity.getCreatorUserId());
            relationEntity.setTenantId(userEntity.getTenantId());
            relationList.add(relationEntity);
        }
    }


    @Override
    @DSTransactional
    public void delete(UserEntity entity) {
        this.removeById(entity.getId());
        //删除用户关联
        QueryWrapper<UserRelationEntity> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().eq(UserRelationEntity::getUserId, entity.getId());
        userRelationService.remove(queryWrapper);
    }


    @Override
    public void updatePassword(UserEntity entity) {
        entity.setSecretkey(RandomUtil.uuId());
        entity.setPassword(Md5Util.getStringMd5(entity.getPassword().toLowerCase() + entity.getSecretkey().toLowerCase()));
        entity.setChangePasswordDate(DateUtil.getNowDate());
        this.updateById(entity);
    }

    @Override
    public List<UserEntity> getUserName(List<String> id) {
        List<UserEntity> list = new ArrayList<>();
        // 达梦数据库无法null值入参
        id.removeAll(Collections.singleton(null));
        if (id.size() > 0) {
            QueryWrapper<UserEntity> queryWrapper = new QueryWrapper<>();
            queryWrapper.lambda().in(UserEntity::getId, id);
            queryWrapper.lambda().ne(UserEntity::getId, UserProvider.getLoginUserId());
            list = this.list(queryWrapper);
        }
        return list;
    }

    @Override
    public List<UserEntity> getUserNames(List<String> id, Pagination pagination, Boolean flag, Boolean enabledMark) {
        List<UserEntity> list = new ArrayList<>();
        id.removeAll(Collections.singleton(null));
        if (id.size() > 0) {
            QueryWrapper<UserEntity> queryWrapper = new QueryWrapper<>();
            if (!StringUtil.isEmpty(pagination.getKeyword())) {
                queryWrapper.lambda().and(
                        t -> t.like(UserEntity::getRealName, pagination.getKeyword())
                                .or().like(UserEntity::getAccount, pagination.getKeyword())
                );
            }
            queryWrapper.lambda().in(UserEntity::getId, id);
            if (flag) {
                queryWrapper.lambda().ne(UserEntity::getId, UserProvider.getLoginUserId());
            }
            if (enabledMark) {
                queryWrapper.lambda().ne(UserEntity::getEnabledMark, 0);
            }
            queryWrapper.lambda().orderByAsc(UserEntity::getSortCode).orderByDesc(UserEntity::getCreatorTime);
//            queryWrapper.lambda().select(UserEntity::getId, UserEntity::getRealName, UserEntity::getAccount,
//                    UserEntity::getGender, UserEntity::getMobilePhone);
            Page<UserEntity> page = new Page<>(pagination.getCurrentPage(), pagination.getPageSize());
            IPage<UserEntity> iPage = this.page(page, queryWrapper);
            return pagination.setData(iPage.getRecords(), iPage.getTotal());
        }
        return pagination.setData(list, list.size());
    }

    @Override
    public List<UserEntity> getUserList(List<String> id) {
        List<UserEntity> list = new ArrayList<>();
        // 达梦数据库无法null值入参
        id.removeAll(Collections.singleton(null));
        if (id.size() > 0) {
            QueryWrapper<UserEntity> queryWrapper = new QueryWrapper<>();
            queryWrapper.lambda().in(UserEntity::getId, id);
            queryWrapper.lambda().eq(UserEntity::getEnabledMark, 0);
            queryWrapper.lambda().select(UserEntity::getId);
            list = this.list(queryWrapper);
        }
        return list;
    }

//    /**
//     * 有判断redis来获取所有用户信息
//     *
//     * @return
//     */
//    @Override
//    public List<UserAllModel> getAll() {
//        String catchKey = cacheKeyUtil.getAllUser();
//        if (redisUtil.exists(catchKey)) {
//            return JsonUtil.getJsonToList(redisUtil.getString(catchKey).toString(), UserAllModel.class);
//        }
//        List<UserEntity> list = this.getEnableMarkList("1");
//        //获取全部部门信息
//        List<OrganizeEntity> departmentList = organizeService.getList();
//        //获取全部岗位信息
//        List<PositionEntity> positionList = positionService.getList();
//        //获取全部角色信息
//        List<RoleEntity> roleList = roleService.getList();
//        List<UserAllModel> models = JsonUtil.getJsonToList(list, UserAllModel.class);
//        for (UserAllModel model : models) {
//            //部门名称
//            OrganizeEntity deptEntity = departmentList.stream().filter(t -> t.getId().equals(model.getOrganizeId())).findFirst().orElse(new OrganizeEntity());
//            if (StringUtil.isNotEmpty(deptEntity.getFullName())) {
//                model.setDepartment(deptEntity.getFullName());
//                model.setDepartmentId(deptEntity.getId());
//            }
//            //组织名称
//            OrganizeEntity organizeEntity = departmentList.stream().filter(t -> t.getId().equals(String.valueOf(deptEntity.getParentId()))).findFirst().orElse(new OrganizeEntity());
//            if (organizeEntity != null) {
//                model.setOrganizeId(organizeEntity.getId());
//                model.setOrganize(organizeEntity.getFullName());
//            }
//            //岗位名称(多个)
//            if (model.getPositionId() != null) {
//                List<String> positionName = new ArrayList<>();
//                for (String id : model.getPositionId().split(",")) {
//                    String name = positionList.stream().filter(t -> t.getId().equals(id)).findFirst().orElse(new PositionEntity()).getFullName();
//                    if (!StringUtil.isEmpty(name)) {
//                        positionName.add(name);
//                    }
//                }
//                model.setPositionName(String.join(",", positionName));
//            }
//            //角色名称(多个)
//            if (model.getRoleId() != null) {
//                List<String> roleName = new ArrayList<>();
//                for (String id : model.getRoleId().split(",")) {
//                    String name = roleList.stream().filter(t -> t.getId().equals(id)).findFirst().orElse(new RoleEntity()).getFullName();
//                    if (!StringUtil.isEmpty(name)) {
//                        roleName.add(name);
//                    }
//                }
//                model.setRoleName(String.join(",", roleName));
//            }
//            //主管名称
//            String managerName = list.stream().filter(t -> t.getId().equals(model.getManagerId())).findFirst().orElse(new UserEntity()).getRealName();
//            if (StringUtil.isNotEmpty(managerName)) {
//                model.setManagerName(managerName);
//            }
//            model.setHeadIcon(UploaderUtil.uploaderImg(model.getHeadIcon()));
//        }
//        String allUser = JsonUtil.getObjectToString(models);
//        redisUtil.insert(cacheKeyUtil.getAllUser(), allUser, 300);
//        return models;
//    }

//    /**
//     * 直接从数据库获取所有用户信息（不过滤冻结账号）
//     *
//     * @return
//     */
//    @Override
//    public List<UserAllModel> getAll() {
//        String catchKey = cacheKeyUtil.getAllUser();
//        if (redisUtil.exists(catchKey)) {
//            return JsonUtil.getJsonToList(redisUtil.getString(catchKey).toString(), UserAllModel.class);
//        }
//        List<UserEntity> list = this.getEnableMarkList("1");
//        //获取全部部门信息
//        List<OrganizeEntity> departmentList = organizeService.getList();
//        //获取全部岗位信息
//        List<PositionEntity> positionList = positionService.getList();
//        //获取全部角色信息
//        List<RoleEntity> roleList = roleService.getList();
//        List<UserAllModel> models = JsonUtil.getJsonToList(list, UserAllModel.class);
//        for (UserAllModel model : models) {
//            //部门名称
//            OrganizeEntity deptEntity = departmentList.stream().filter(t -> t.getId().equals(model.getOrganizeId())).findFirst().orElse(new OrganizeEntity());
//            if (StringUtil.isNotEmpty(deptEntity.getFullName())) {
//                model.setDepartment(deptEntity.getFullName());
//                model.setDepartmentId(deptEntity.getId());
//            }
//            //组织名称
//            OrganizeEntity organizeEntity = departmentList.stream().filter(t -> t.getId().equals(String.valueOf(deptEntity.getParentId()))).findFirst().orElse(new OrganizeEntity());
//            if (organizeEntity != null) {
//                model.setOrganizeId(organizeEntity.getId());
//                model.setOrganize(organizeEntity.getFullName());
//            }
//            //岗位名称(多个)
//            if (model.getPositionId() != null) {
//                List<String> positionName = new ArrayList<>();
//                for (String id : model.getPositionId().split(",")) {
//                    String name = positionList.stream().filter(t -> t.getId().equals(id)).findFirst().orElse(new PositionEntity()).getFullName();
//                    if (!StringUtil.isEmpty(name)) {
//                        positionName.add(name);
//                    }
//                }
//                model.setPositionName(String.join(",", positionName));
//            }
//            //角色名称(多个)
//            if (model.getRoleId() != null) {
//                List<String> roleName = new ArrayList<>();
//                for (String id : model.getRoleId().split(",")) {
//                    String name = roleList.stream().filter(t -> t.getId().equals(id)).findFirst().orElse(new RoleEntity()).getFullName();
//                    if (!StringUtil.isEmpty(name)) {
//                        roleName.add(name);
//                    }
//                }
//                model.setRoleName(String.join(",", roleName));
//            }
//            //主管名称
//            String managerName = list.stream().filter(t -> t.getId().equals(model.getManagerId())).findFirst().orElse(new UserEntity()).getRealName();
//            if (StringUtil.isNotEmpty(managerName)) {
//                model.setManagerName(managerName);
//            }
//            model.setHeadIcon(UploaderUtil.uploaderImg(model.getHeadIcon()));
//        }
//        String allUser = JsonUtil.getObjectToString(models);
//        redisUtil.insert(cacheKeyUtil.getAllUser(), allUser, 300);
//        return models;
//    }

//    /**
//     * 直接从数据库获取所有用户信息（不过滤冻结账号）
//     *
//     * @return
//     */
//    @Override
//    public List<UserAllModel> getDbUserAll() {
//        List<UserEntity> list = this.getList();
//        //获取全部部门信息
//        List<OrganizeEntity> departmentList = organizeService.getList();
//        //获取全部岗位信息
//        List<PositionEntity> positionList = positionService.getList();
//        //获取全部角色信息
//        List<RoleEntity> roleList = roleService.getList();
//        List<UserAllModel> models = JsonUtil.getJsonToList(list, UserAllModel.class);
//        for (UserAllModel model : models) {
//            //部门名称
//            OrganizeEntity organize = departmentList.stream().filter(t -> t.getId().equals(model.getOrganizeId())).findFirst().orElse(new OrganizeEntity());
//            if (StringUtil.isNotEmpty(organize.getFullName())) {
//                model.setDepartment(organize.getFullName());
//            }
//            //组织名称
//            String organizeName = departmentList.stream().filter(t -> t.getId().equals(String.valueOf(organize.getParentId()))).findFirst().orElse(new OrganizeEntity()).getFullName();
//            if (StringUtil.isNotEmpty(organizeName)) {
//                model.setOrganize(organizeName);
//            }
//            //岗位名称(多个)
//            if (model.getPositionId() != null) {
//                List<String> positionName = new ArrayList<>();
//                for (String id : model.getPositionId().split(",")) {
//                    String name = positionList.stream().filter(t -> t.getId().equals(id)).findFirst().orElse(new PositionEntity()).getFullName();
//                    positionName.add(name);
//                }
//                model.setPositionName(String.join(",", positionName));
//            }
//            //角色名称(多个)
//            if (model.getRoleId() != null) {
//                List<String> roleName = new ArrayList<>();
//                for (String id : model.getRoleId().split(",")) {
//                    String name = roleList.stream().filter(t -> t.getId().equals(id)).findFirst().orElse(new RoleEntity()).getFullName();
//                    roleName.add(name);
//                }
//                model.setRoleName(String.join(",", roleName));
//            }
//            //主管名称
//            String managerName = list.stream().filter(t -> t.getId().equals(model.getManagerId())).findFirst().orElse(new UserEntity()).getRealName();
//            if (StringUtil.isNotEmpty(managerName)) {
//                model.setManagerName(managerName);
//            }
//            model.setHeadIcon(UploaderUtil.uploaderImg(model.getHeadIcon()));
//        }
//        return models;
//    }

    @Override
    public UserEntity getUserEntity(String account) {
        QueryWrapper<UserEntity> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().eq(UserEntity::getAccount, account);
        return this.baseMapper.selectOne(queryWrapper);
    }

    @Override
    public List<String> getListId() {
        return this.baseMapper.getListId();
    }

    @Override
    public void update(UserEntity entity, String type) {
        UpdateWrapper<UserEntity> wrapper = new UpdateWrapper<>();
        if ("Position".equals(type)) {
            wrapper.lambda().set(UserEntity::getPositionId, entity.getPositionId());
        } else {
            wrapper.lambda().set(UserEntity::getRoleId, entity.getRoleId());
        }
        wrapper.lambda().eq(UserEntity::getId, entity.getId());
        this.update(wrapper);
    }

    @Override
    public void updateLastTime(UserEntity entity, String type) {
        UpdateWrapper<UserEntity> wrapper = new UpdateWrapper<>();
        if ("Position".equals(type)) {
            wrapper.lambda().set(UserEntity::getPositionId, entity.getPositionId());
        } else {
            wrapper.lambda().set(UserEntity::getRoleId, entity.getRoleId());
        }
        wrapper.lambda().set(UserEntity::getLastModifyTime, new Date());
        wrapper.lambda().set(UserEntity::getLastModifyUserId, entity.getLastModifyUserId());
        wrapper.lambda().eq(UserEntity::getId, entity.getId());
        this.update(wrapper);
    }

    @Override
    public boolean isSubordinate(String id, String managerId) {
        int num = 0;
        return recursionSubordinates(id, managerId, num);
    }

    @Override
    public boolean isSubordinate(String id, String managerId, String tenantId) {
        int num = 0;
        return recursionSubordinates(id, managerId, num, tenantId);
    }


    @Override
    public DownloadVO exportExcel(String dataType, String selectKey, PaginationUser pagination) {
        List<UserEntity> entityList = new ArrayList<>();
        if ("0".equals(dataType)) {
            entityList = getList(pagination, pagination.getOrganizeId(), false, true);
        } else if ("1".equals(dataType)) {
            entityList = getList();
        }
        List<UserExportVO> modeList = new ArrayList<>();
        List<OrganizeEntity> organizeList = null;
        // 长度超过300代表是全部数据
        if (entityList.size() > 300) {
            // 大约100则直接初始化给100
            organizeList = new ArrayList<>(100);
            List<String> organizeId = entityList.stream().map(t -> t.getOrganizeId()).collect(Collectors.toList());
            organizeList = organizeService.getOrganizeName(organizeId);
        }
        for (UserEntity entity : entityList) {
            UserExportVO model = new UserExportVO();
            model.setAccount(entity.getAccount());
            model.setRealName(entity.getRealName());
            // 组织
            // 定义多组织集合
            StringBuffer stringBuffer = new StringBuffer();
            // 获取该用户的所有组织关系
            List<UserRelationEntity> allOrgRelationByUserId = userRelationService.getAllOrgRelationByUserId(entity.getId());
            for (UserRelationEntity userRelationEntity : allOrgRelationByUserId) {
                String id = userRelationEntity.getObjectId();
                OrganizeEntity organize = null;
                // 得到该组织信息
                if (organizeList != null) {
                    organize = organizeList.stream().filter(t -> id.equals(t.getId())).findFirst().orElse(null);
                } else {
                    organize = organizeService.getInfo(id);
                }
                // 得到父级id树
                if (organize != null && StringUtil.isNotEmpty(organize.getOrganizeIdTree())) {
                    String[] split = organize.getOrganizeIdTree().split(",");
                    StringBuffer organizeIdTree = new StringBuffer();
                    for (String parentId : split) {
                        OrganizeEntity organizes = null;
                        if (organizeList != null) {
                            organizes = organizeList.stream().filter(t -> parentId.equals(t.getId())).findFirst().orElse(null);
                        } else {
                            organizes = organizeService.getInfo(parentId);
                        }
                        if (Objects.nonNull(organizes) && StringUtil.isNotEmpty(organizes.getFullName())) {
                            organizeIdTree.append("/" + organizes.getFullName());
                        }
                    }
                    String toString = organizeIdTree.toString();
                    if (StringUtil.isNotEmpty(toString)) {
                        String organizeId = toString.replaceFirst("/", "");
                        stringBuffer.append("," + organizeId);
                    }
                }
            }
            model.setOrganizeId(stringBuffer.toString().replaceFirst(",", ""));
            // 主管
            UserEntity info = getInfo(entity.getManagerId());
            if (Objects.nonNull(info) && StringUtil.isNotEmpty(info.getRealName()) && StringUtil.isNotEmpty(info.getAccount())) {
                model.setManagerId(info.getRealName() + "/" + info.getAccount());
            }
            // 岗位
            List<UserRelationEntity> listByObjectType = userRelationService.getListByObjectType(entity.getId(), PermissionConst.POSITION);
            StringBuffer positionName = new StringBuffer();
            for (UserRelationEntity userRelationEntity : listByObjectType) {
                if (StringUtil.isNotEmpty(userRelationEntity.getObjectId())) {
                    PositionEntity positionEntity = positionService.getInfo(userRelationEntity.getObjectId());
                    if (Objects.nonNull(positionEntity)) {
                        positionName.append("," + positionEntity.getFullName() + "/" + positionEntity.getEnCode());
                    }
                }
            }
            // 判断岗位是否需要导出
            if (positionName.length() > 0) {
                model.setPositionId(positionName.toString().replaceFirst(",", ""));
            }

            // 角色
            List<UserRelationEntity> listByObjectType1 = userRelationService.getListByObjectType(entity.getId(), PermissionConst.ROLE);
            StringBuffer roleName = new StringBuffer();
            for (UserRelationEntity userRelationEntity : listByObjectType1) {
                if (StringUtil.isNotEmpty(userRelationEntity.getObjectId())) {
                    RoleEntity roleEntity = roleService.getInfo(userRelationEntity.getObjectId());
                    if (Objects.nonNull(roleEntity)) {
                        roleName.append("," + roleEntity.getFullName());
                    }
                }
            }
            if (roleName.length() > 0) {
                model.setRoleId(roleName.toString().replaceFirst(",", ""));
            }

            model.setDescription(entity.getDescription());
            // 性别
            if (entity.getGender() != null) {
                if (entity.getGender() == 1) {
                    model.setGender("男");
                } else if (entity.getGender() == 2) {
                    model.setGender("女");
                } else if (entity.getGender() == 3) {
                    model.setGender("保密");
                }
            }
            // 民族
            DictionaryDataEntity dictionaryDataEntity = dictionaryDataApi.getInfo(entity.getNation());
            if (Objects.nonNull(dictionaryDataEntity)) {
                model.setNation(dictionaryDataEntity.getFullName());
            }
            model.setNativePlace(entity.getNativePlace());
            // 证件类型
            DictionaryDataEntity dictionaryDataEntity1 = dictionaryDataApi.getInfo(entity.getCertificatesType());
            if (Objects.nonNull(dictionaryDataEntity1)) {
                model.setCertificatesType(dictionaryDataEntity1.getFullName());
            }
            model.setCertificatesNumber(entity.getCertificatesNumber());
            // 文化程度
            DictionaryDataEntity dictionaryDataEntity2 = dictionaryDataApi.getInfo(entity.getEducation());
            if (Objects.nonNull(dictionaryDataEntity2)) {
                model.setEducation(dictionaryDataEntity2.getFullName());
            }
            // 生日
            SimpleDateFormat sf1 = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
            if (entity.getBirthday() != null) {
                String birthday = sf1.format(entity.getBirthday());
                model.setBirthday(birthday);
            }
            model.setTelePhone(entity.getTelePhone());
            model.setLandline(entity.getLandline());
            model.setMobilePhone(entity.getMobilePhone());
            model.setEmail(entity.getEmail());
            model.setUrgentContacts(entity.getUrgentContacts());
            model.setUrgentTelePhone(entity.getUrgentTelePhone());
            model.setPostalAddress(entity.getPostalAddress());
            model.setSortCode(entity.getSortCode());
            // 设置状态
            if (entity.getEnabledMark() == 0) {
                model.setEnabledMark("禁用");
            } else if (entity.getEnabledMark() == 1) {
                model.setEnabledMark("正常");
            } else {
                model.setEnabledMark("锁定");
            }
            // 入职时间
            if (entity.getEntryDate() != null) {
                String entryDate = sf1.format(entity.getEntryDate());
                model.setEntryDate(entryDate);
            }
            modeList.add(model);
        }
        return exportUtil(selectKey, "用户信息", modeList);
    }

    private DownloadVO exportUtil(String selectKey, String explain, List<UserExportVO> modeList) {
        List<UserExportVO> list = JsonUtil.listToJsonField(JsonUtil.getJsonToList(modeList, UserExportVO.class));
        List<ExcelExportEntity> entitys = new ArrayList<>();
        String[] splitData = selectKey.split(",");
        if (splitData.length > 0) {
            for (int i = 0; i < splitData.length; i++) {
                if (splitData[i].equals("account")) {
                    entitys.add(new ExcelExportEntity("账号", "account"));
                }
                if (splitData[i].equals("realName")) {
                    entitys.add(new ExcelExportEntity("姓名", "realName"));
                }
                if (splitData[i].equals("organizeId")) {
                    entitys.add(new ExcelExportEntity("所属组织", "organizeId"));
                }
                if (splitData[i].equals("managerId")) {
                    entitys.add(new ExcelExportEntity("直属主管", "managerId"));
                }
                if (splitData[i].equals("positionId")) {
                    entitys.add(new ExcelExportEntity("岗位", "positionId"));
                }
                if (splitData[i].equals("roleId")) {
                    entitys.add(new ExcelExportEntity("角色", "roleId"));
                }
                if (splitData[i].equals("description")) {
                    entitys.add(new ExcelExportEntity("说明", "description", 25));
                }
                if (splitData[i].equals("gender")) {
                    entitys.add(new ExcelExportEntity("性别", "gender"));
                }
                if (splitData[i].equals("nation")) {
                    entitys.add(new ExcelExportEntity("民族", "nation"));
                }
                if (splitData[i].equals("nativePlace")) {
                    entitys.add(new ExcelExportEntity("籍贯", "nativePlace"));
                }
                if (splitData[i].equals("certificatesType")) {
                    entitys.add(new ExcelExportEntity("证件类型", "certificatesType"));
                }
                if (splitData[i].equals("certificatesNumber")) {
                    entitys.add(new ExcelExportEntity("证件号码", "certificatesNumber"));
                }
                if (splitData[i].equals("education")) {
                    entitys.add(new ExcelExportEntity("文化程度", "education"));
                }
                if (splitData[i].equals("birthday")) {
                    entitys.add(new ExcelExportEntity("生日", "birthday"));
                }
                if (splitData[i].equals("telePhone")) {
                    entitys.add(new ExcelExportEntity("电话", "telePhone"));
                }
                if (splitData[i].equals("landline")) {
                    entitys.add(new ExcelExportEntity("固定电话", "landline"));
                }
                if (splitData[i].equals("mobilePhone")) {
                    entitys.add(new ExcelExportEntity("手机", "mobilePhone"));
                }
                if (splitData[i].equals("email")) {
                    entitys.add(new ExcelExportEntity("邮箱", "email"));
                }
                if (splitData[i].equals("urgentContacts")) {
                    entitys.add(new ExcelExportEntity("紧急联系人", "urgentContacts"));
                }
                if (splitData[i].equals("urgentTelePhone")) {
                    entitys.add(new ExcelExportEntity("紧急电话", "urgentTelePhone"));
                }
                if (splitData[i].equals("postalAddress")) {
                    entitys.add(new ExcelExportEntity("通讯地址", "postalAddress", 25));
                }
                if (splitData[i].equals("sortCode")) {
                    entitys.add(new ExcelExportEntity("排序码", "sortCode"));
                }
                if (splitData[i].equals("enabledMark")) {
                    entitys.add(new ExcelExportEntity("状态", "enabledMark"));
                }
                if (splitData[i].equals("entryDate")) {
                    entitys.add(new ExcelExportEntity("入职日期", "entryDate"));
                }
            }
        }
        ExportParams exportParams = new ExportParams(null, "用户信息");
        exportParams.setType(ExcelType.XSSF);

        DownloadVO vo = DownloadVO.builder().build();
        try {
            @Cleanup Workbook workbook = new HSSFWorkbook();
            if (entitys.size() > 0) {
                workbook = ExcelExportUtil.exportExcel(exportParams, entitys, list);
            }
            String name = explain + DateUtil.dateNow("yyyyMMdd") + "_" + RandomUtil.uuId() + ".xlsx";
            //上传文件
            MultipartFile multipartFile = ExcelUtil.workbookToCommonsMultipartFile(workbook, name);
            FileInfo fileInfo = fileUploadApi.uploadFile(multipartFile, fileApi.getPath(FileTypeConstant.TEMPORARY), name);
            vo.setName(fileInfo.getFilename());
            vo.setUrl(UploaderUtil.uploaderFile(fileInfo.getFilename() + "#" + "Temporary") + "&name=" + name);
        } catch (Exception e) {
            log.error("用户信息导出Excel错误:" + e.getMessage());
        }
        return vo;
    }

    private DownloadVO exportUtil(String selectKey, String explain, List<UserExportVO> modeList, String tenantId) {
        List<UserExportVO> list = JsonUtil.listToJsonField(JsonUtil.getJsonToList(modeList, UserExportVO.class));
        List<ExcelExportEntity> entitys = new ArrayList<>();
        String[] splitData = selectKey.split(",");
        if (splitData.length > 0) {
            for (int i = 0; i < splitData.length; i++) {
                if (splitData[i].equals("account")) {
                    entitys.add(new ExcelExportEntity("账号", "account"));
                }
                if (splitData[i].equals("realName")) {
                    entitys.add(new ExcelExportEntity("姓名", "realName"));
                }
                if (splitData[i].equals("organizeId")) {
                    entitys.add(new ExcelExportEntity("所属组织", "organizeId"));
                }
                if (splitData[i].equals("managerId")) {
                    entitys.add(new ExcelExportEntity("直属主管", "managerId"));
                }
                if (splitData[i].equals("positionId")) {
                    entitys.add(new ExcelExportEntity("岗位", "positionId"));
                }
                if (splitData[i].equals("roleId")) {
                    entitys.add(new ExcelExportEntity("角色", "roleId"));
                }
                if (splitData[i].equals("description")) {
                    entitys.add(new ExcelExportEntity("说明", "description", 25));
                }
                if (splitData[i].equals("gender")) {
                    entitys.add(new ExcelExportEntity("性别", "gender"));
                }
                if (splitData[i].equals("nation")) {
                    entitys.add(new ExcelExportEntity("民族", "nation"));
                }
                if (splitData[i].equals("nativePlace")) {
                    entitys.add(new ExcelExportEntity("籍贯", "nativePlace"));
                }
                if (splitData[i].equals("certificatesType")) {
                    entitys.add(new ExcelExportEntity("证件类型", "certificatesType"));
                }
                if (splitData[i].equals("certificatesNumber")) {
                    entitys.add(new ExcelExportEntity("证件号码", "certificatesNumber"));
                }
                if (splitData[i].equals("education")) {
                    entitys.add(new ExcelExportEntity("文化程度", "education"));
                }
                if (splitData[i].equals("birthday")) {
                    entitys.add(new ExcelExportEntity("生日", "birthday"));
                }
                if (splitData[i].equals("telePhone")) {
                    entitys.add(new ExcelExportEntity("电话", "telePhone"));
                }
                if (splitData[i].equals("landline")) {
                    entitys.add(new ExcelExportEntity("固定电话", "landline"));
                }
                if (splitData[i].equals("mobilePhone")) {
                    entitys.add(new ExcelExportEntity("手机", "mobilePhone"));
                }
                if (splitData[i].equals("email")) {
                    entitys.add(new ExcelExportEntity("邮箱", "email"));
                }
                if (splitData[i].equals("urgentContacts")) {
                    entitys.add(new ExcelExportEntity("紧急联系人", "urgentContacts"));
                }
                if (splitData[i].equals("urgentTelePhone")) {
                    entitys.add(new ExcelExportEntity("紧急电话", "urgentTelePhone"));
                }
                if (splitData[i].equals("postalAddress")) {
                    entitys.add(new ExcelExportEntity("通讯地址", "postalAddress", 25));
                }
                if (splitData[i].equals("sortCode")) {
                    entitys.add(new ExcelExportEntity("排序码", "sortCode"));
                }
                if (splitData[i].equals("enabledMark")) {
                    entitys.add(new ExcelExportEntity("状态", "enabledMark"));
                }
                if (splitData[i].equals("entryDate")) {
                    entitys.add(new ExcelExportEntity("入职日期", "entryDate"));
                }
            }
        }
        ExportParams exportParams = new ExportParams(null, "用户信息");
        exportParams.setType(ExcelType.XSSF);

        DownloadVO vo = DownloadVO.builder().build();
        try {
            @Cleanup Workbook workbook = new HSSFWorkbook();
            if (entitys.size() > 0) {
                workbook = ExcelExportUtil.exportExcel(exportParams, entitys, list);
            }
            String name = explain + DateUtil.dateNow("yyyyMMdd") + "_" + RandomUtil.uuId() + ".xlsx";
            //上传文件
            MultipartFile multipartFile = ExcelUtil.workbookToCommonsMultipartFile(workbook, name);
            //根据文件保存类型选择对应的方法
//            String path = fileApi.getPath(FileTypeConstant.TEMPORARY);
            String path = FilePathUtil.getFilePath(FileTypeConstant.TEMPORARY);
            FileInfo fileInfo = fileUploadApi.uploadFile(multipartFile, path, name);
            vo.setName(fileInfo.getFilename());
            vo.setUrl(UploaderUtil.uploaderFile(fileInfo.getFilename() + "#" + "Temporary") + "&name=" + name);
        } catch (Exception e) {
            log.error("用户信息导出Excel错误:" + e.getMessage());
        }
        return vo;
    }

    @Override
    public Map<String, Object> importPreview(List<UserExportVO> personList) {
        List<Map<String, Object>> dataRow = new ArrayList<>();
        List<Map<String, Object>> columns = new ArrayList<>();
        for (int i = 0; i < personList.size(); i++) {
            Map<String, Object> dataRowMap = new HashMap<>();
            UserExportVO model = personList.get(i);
            dataRowMap.put("account", model.getAccount());
            dataRowMap.put("realName", model.getRealName());
            dataRowMap.put("organizeId", model.getOrganizeId());
            dataRowMap.put("managerId", model.getManagerId());
            dataRowMap.put("positionId", model.getPositionId());
            dataRowMap.put("roleId", model.getRoleId());
            dataRowMap.put("description", model.getDescription());
            dataRowMap.put("gender", model.getGender());
            dataRowMap.put("nation", model.getNation());
            dataRowMap.put("nativePlace", model.getNativePlace());
            dataRowMap.put("certificatesType", model.getCertificatesType());
            dataRowMap.put("certificatesNumber", model.getCertificatesNumber());
            dataRowMap.put("education", model.getEducation());
            dataRowMap.put("birthday", model.getBirthday());
            dataRowMap.put("telePhone", model.getTelePhone());
            dataRowMap.put("landline", model.getLandline());
            dataRowMap.put("mobilePhone", model.getMobilePhone());
            dataRowMap.put("email", model.getEmail());
            dataRowMap.put("urgentContacts", model.getUrgentContacts());
            dataRowMap.put("urgentTelePhone", model.getUrgentTelePhone());
            dataRowMap.put("postalAddress", model.getPostalAddress());
            dataRowMap.put("sortCode", model.getSortCode());
            dataRowMap.put("enabledMark", model.getEnabledMark());
            dataRowMap.put("entryDate", model.getEntryDate());
            dataRow.add(dataRowMap);
        }
        for (int i = 1; i <= personList.size(); i++) {
            Map<String, Object> columnsMap = new HashMap<>();
            columnsMap.put("AllowDBNull", true);
            columnsMap.put("AutoIncrement", false);
            columnsMap.put("AutoIncrementSeed", 0);
            columnsMap.put("AutoIncrementStep", 1);
            columnsMap.put("Caption", this.getColumns(i));
            columnsMap.put("ColumnMapping", 1);
            columnsMap.put("ColumnName", this.getColumns(i));
            columnsMap.put("Container", null);
            columnsMap.put("DataType", "System.String, mscorlib, Version=4.0.0.0, Culture=neutral, PublicKeyToken=b77a5c561934e089");
            columnsMap.put("DateTimeMode", 3);
            columnsMap.put("DefaultValue", null);
            columnsMap.put("DesignMode", false);
            columnsMap.put("Expression", "");
            columnsMap.put("ExtendedProperties", "");
            columnsMap.put("MaxLength", -1);
            columnsMap.put("Namespace", "");
            columnsMap.put("Ordinal", 0);
            columnsMap.put("Prefix", "");
            columnsMap.put("ReadOnly", false);
            columnsMap.put("Site", null);
            columnsMap.put("Table", personList);
            columnsMap.put("Unique", false);
            columns.add(columnsMap);
        }
        Map<String, Object> map = new HashMap<>();
        map.put("dataRow", dataRow);
        map.put("columns", columns);
        return map;
    }

    @Override
    public UserImportVO importData(List<UserExportVO> dataList) {
        List<UserImportModel> importModels = new ArrayList<>(16);
        List<UserExportVO> exceptionList = new ArrayList<>(16);
        // 得到民族集合
        List<DictionaryDataEntity> dataServiceList = dictionaryDataApi.getList("b6cd65a763fa45eb9fe98e5057693e40");
        // 得到证件类型
        List<DictionaryDataEntity> dataServiceList1 = dictionaryDataApi.getList("7866376d5f694d4d851c7164bd00ebfc");
        // 得到文化程度
        List<DictionaryDataEntity> dataServiceList2 = dictionaryDataApi.getList("6a6d6fb541b742fbae7e8888528baa16");
        // 去除重复的account
        Map<String, Long> collect = dataList.stream().filter(t -> StringUtil.isNotBlank(t.getAccount())).collect(Collectors.groupingBy(t -> t.getAccount(), Collectors.counting()));
        List<String> collect1 = collect.entrySet().stream().filter(entry -> entry.getValue() > 1).map(entry -> entry.getKey()).collect(Collectors.toList());
        for (String account : collect1) {
            List<UserExportVO> collect2 = dataList.stream().filter(t -> account.equals(t.getAccount())).collect(Collectors.toList());
            dataList.removeAll(collect2);
            exceptionList.addAll(collect2);
        }

        for (UserExportVO exportVO : dataList) {
            UserImportModel model = new UserImportModel();
            // 处理账号
            if (StringUtil.isNotEmpty(exportVO.getAccount())) {
                UserEntity userByAccount = getUserByAccount(exportVO.getAccount());
                if (Objects.nonNull(userByAccount)) {
                    // 账号重复
                    exceptionList.add(exportVO);
                    continue;
                }
                String regex = "^[a-z0-9A-Z\u4e00-\u9fa5]+$";
                if (!exportVO.getAccount().matches(regex)) {
                    // 账号重复
                    exceptionList.add(exportVO);
                    continue;
                }
                model.setAccount(exportVO.getAccount());
            } else {
                // 账号为空
                exceptionList.add(exportVO);
                continue;
            }
            // 处理姓名
            if (StringUtil.isEmpty(exportVO.getRealName())) {
                // 姓名为空
                exceptionList.add(exportVO);
                continue;
            }
            model.setRealName(exportVO.getRealName());
            // 处理组织id
            String organizeId = exportVO.getOrganizeId();
            if (StringUtil.isEmpty(organizeId)) {
                // 判断如果所属组织为空，则为错误数据
                exceptionList.add(exportVO);
                continue;
            }
            // 处理多级组织
            String[] organizeIds = organizeId.split(",");
            // 储存字段
            StringBuffer stringBuffer = new StringBuffer();
            // 处理单个组织
            for (String id : organizeIds) {
                String[] split = id.split("/");
                // 定义一个标志，当前部门如果不存在则存到错误集合中
                boolean isOk = false;
                if (split.length > 0) {
                    // 从父级一级一级取
                    OrganizeEntity organizeEntity = null;
                    List<OrganizeEntity> infoByFullName = organizeService.getListByFullName(split[0]);
                    for (OrganizeEntity entity : infoByFullName) {
                        if ("-1".equals(entity.getParentId())) {
                            organizeEntity = entity;
                            break;
                        }
                    }
                    // 从第2个开始遍历
                    if (split.length > 1) {
                        for (int i = 1; i < split.length; i++) {
                            List<OrganizeEntity> infoByFullName1 = organizeService.getListByFullName(split[i]);
                            // 如果部门不存在则无法导入成功
                            if (infoByFullName1.size() < 1) {
                                isOk = true;
                                break;
                            }
                            for (OrganizeEntity entity : infoByFullName1) {
                                if (organizeEntity != null && organizeEntity.getId().equals(entity.getParentId())) {
                                    organizeEntity = entity;
                                    break;
                                }
                            }
                        }
                    }
                    if (!isOk && Objects.nonNull(organizeEntity)) {
                        if (model != null) {
                            stringBuffer.append("," + organizeEntity.getId());
                        }
                    }
                } else {
                    // 判断如果所属组织不存在，则为错误数据
                    exceptionList.add(exportVO);
                    continue;
                }
            }
            if (stringBuffer.length() < 1) {
                exceptionList.add(exportVO);
                continue;
            }
            model.setOrganizeId(stringBuffer.toString().replaceFirst(",", ""));
            // 处理主管id
            String managerId = exportVO.getManagerId();
            if (StringUtil.isNotEmpty(managerId)) {
                String[] split1 = managerId.split("/");
                if (split1.length > 0) {
                    String account = split1[split1.length - 1];
                    UserEntity entity = getUserByAccount(account);
                    if (Objects.nonNull(entity) && StringUtil.isNotEmpty(entity.getAccount())) {
                        model.setManagerId(entity.getId());
                    }
                }
            }
            // 处理岗位id
            String positionId = exportVO.getPositionId();
            if (StringUtil.isNotEmpty(positionId)) {
                StringBuffer positionIdBuffer = new StringBuffer();
                String[] positionIds = positionId.split(",");
                for (String id : positionIds) {
                    // 岗位名称+编码
                    String[] positionName = id.split("/");
                    // 无编码无名称代表是无用数据，不予保存
                    if (positionName != null && positionName.length > 1) {
                        // 通过名称和编码获取岗位信息
                        List<PositionEntity> positionEntityList = positionService.getListByFullName(positionName[0], positionName[1]);
                        if (positionEntityList != null && positionEntityList.size() > 0) {
                            PositionEntity positionEntity = positionEntityList.get(0);
                            positionIdBuffer.append("," + positionEntity.getId());
                        }
                    } else {
                        continue;
                    }
                }
                model.setPositionId(positionIdBuffer.toString().replaceFirst(",", ""));
            }
            // 处理角色id
            if (StringUtil.isNotEmpty(exportVO.getRoleId())) {
                String[] roleNames = exportVO.getRoleId().split(",");
                StringBuffer roleId = new StringBuffer();
                for (String roleName : roleNames) {
                    RoleEntity roleEntity = roleService.getInfoByFullName(roleName);
                    if (Objects.nonNull(roleEntity)) {
                        roleId.append("," + roleEntity.getId());
                    }
                }
                model.setRoleId(roleId.toString().replaceFirst(",", ""));
            }
            model.setDescription(exportVO.getDescription());
            // 处理性别
            if (StringUtil.isEmpty(exportVO.getGender())) {
                // 性别为必填项，不给默认为错误，不给默认值
                exceptionList.add(exportVO);
                continue;
            }
            if ("男".equals(exportVO.getGender())) {
                model.setGender(1);
            } else if ("女".equals(exportVO.getGender())) {
                model.setGender(2);
            } else {
                model.setGender(3);
            }
            // 处理民族
            if (StringUtil.isNotEmpty(exportVO.getNation())) {
                // 拿到民族的数据
                DictionaryDataEntity dataEntity = dataServiceList.stream().filter(t -> exportVO.getNation().equals(t.getFullName())).findFirst().orElse(null);
                model.setNation(dataEntity != null ? dataEntity.getFullName() : null);
            }
            model.setNativePlace(exportVO.getNativePlace());
            // 处理证件类型
            if (StringUtil.isNotEmpty(exportVO.getCertificatesType())) {
                DictionaryDataEntity dataEntity = dataServiceList1.stream().filter(t -> exportVO.getCertificatesType().equals(t.getFullName())).findFirst().orElse(null);
                model.setNation(dataEntity != null ? dataEntity.getFullName() : null);
            }
            model.setCertificatesNumber(exportVO.getCertificatesNumber());
            // 处理文化程度
            if (StringUtil.isNotEmpty(exportVO.getEducation())) {
                DictionaryDataEntity dataEntity = dataServiceList2.stream().filter(t -> exportVO.getEducation().equals(t.getFullName())).findFirst().orElse(null);
                model.setNation(dataEntity != null ? dataEntity.getFullName() : null);
            }
            // 处理生日
            if (StringUtil.isNotEmpty(exportVO.getBirthday())) {
                Date date = DateUtil.stringToDate(exportVO.getBirthday());
                model.setBirthday(date);
            }
            model.setTelePhone(exportVO.getTelePhone());
            model.setLandline(exportVO.getLandline());
            model.setEmail(exportVO.getEmail());
            model.setUrgentContacts(exportVO.getUrgentContacts());
            model.setUrgentTelePhone(exportVO.getUrgentTelePhone());
            model.setPostalAddress(exportVO.getPostalAddress());
            model.setSortCode(exportVO.getSortCode());
            // 入职时间
            if (StringUtil.isNotEmpty(exportVO.getEntryDate())) {
                Date date = DateUtil.stringToDate(exportVO.getEntryDate());
                model.setEntryDate(date);
            }
            // 设置状态
            if ("禁用".equals(exportVO.getEnabledMark())) {
                model.setEnabledMark(0);
            } else if ("正常".equals(exportVO.getEnabledMark())) {
                model.setEnabledMark(1);
            } else {
                model.setEnabledMark(2);
            }
            importModels.add(model);
        }

        List<UserEntity> entitys = JsonUtil.getJsonToList(importModels, UserEntity.class);
        //记录成功了几条
        int sum = 0;
        //记录第几条失败
        int num = 0;
        for (UserEntity entity : entitys) {
            entity.setHeadIcon("001.png");
//            entity.setPassword("4a7d1ed414474e4033ac29ccb8653d9b");
            entity.setPassword("620c1823ffe750ad64d719809e01ba45");
            try {
                create(entity);
                sum++;
            } catch (Exception e) {
                UserExportVO exportVO = dataList.stream().filter(t -> entity.getAccount().equals(t.getAccount())).findFirst().orElse(null);
                exceptionList.add(exportVO);
                log.error("导入第" + (num + 1) + "条数据失败");
            }
        }
        UserImportVO vo = new UserImportVO();
        vo.setSnum(sum);
        if (exceptionList.size() > 0) {
            vo.setResultType(1);
            vo.setFailResult(JsonUtil.getJsonToList(exceptionList, UserExportExceptionVO.class));
            vo.setFnum(exceptionList.size());
            return vo;
        } else {
            vo.setResultType(0);
            return vo;
        }
    }

    @Override
    public UserImportVO importData(List<UserExportVO> dataList, String tenantId) {
        List<UserImportModel> importModels = new ArrayList<>(16);
        List<UserExportVO> exceptionList = new ArrayList<>(16);
        // 得到民族集合
        List<DictionaryDataEntity> dataServiceList = dictionaryDataApi.getList("b6cd65a763fa45eb9fe98e5057693e40", tenantId);
        // 得到证件类型
        List<DictionaryDataEntity> dataServiceList1 = dictionaryDataApi.getList("7866376d5f694d4d851c7164bd00ebfc", tenantId);
        // 得到文化程度
        List<DictionaryDataEntity> dataServiceList2 = dictionaryDataApi.getList("6a6d6fb541b742fbae7e8888528baa16", tenantId);
        // 去除重复的account
        Map<String, Long> collect = dataList.stream().filter(t -> StringUtil.isNotBlank(t.getAccount())).collect(Collectors.groupingBy(t -> t.getAccount(), Collectors.counting()));
        List<String> collect1 = collect.entrySet().stream().filter(entry -> entry.getValue() > 1).map(entry -> entry.getKey()).collect(Collectors.toList());
        for (String account : collect1) {
            List<UserExportVO> collect2 = dataList.stream().filter(t -> account.equals(t.getAccount())).collect(Collectors.toList());
            dataList.removeAll(collect2);
            exceptionList.addAll(collect2);
        }

        for (UserExportVO exportVO : dataList) {
            UserImportModel model = new UserImportModel();
            // 处理账号
            if (StringUtil.isNotEmpty(exportVO.getAccount())) {
                UserEntity userByAccount = getUserByAccount(exportVO.getAccount());
                if (Objects.nonNull(userByAccount)) {
                    // 账号重复
                    exceptionList.add(exportVO);
                    continue;
                }
                String regex = "^[a-z0-9A-Z\u4e00-\u9fa5]+$";
                if (!exportVO.getAccount().matches(regex)) {
                    // 账号重复
                    exceptionList.add(exportVO);
                    continue;
                }
                model.setAccount(exportVO.getAccount());
            } else {
                // 账号为空
                exceptionList.add(exportVO);
                continue;
            }
            // 处理姓名
            if (StringUtil.isEmpty(exportVO.getRealName())) {
                // 姓名为空
                exceptionList.add(exportVO);
                continue;
            }
            model.setRealName(exportVO.getRealName());
            // 处理组织id
            String organizeId = exportVO.getOrganizeId();
            if (StringUtil.isEmpty(organizeId)) {
                // 判断如果所属组织为空，则为错误数据
                exceptionList.add(exportVO);
                continue;
            }
            // 处理多级组织
            String[] organizeIds = organizeId.split(",");
            // 储存字段
            StringBuffer stringBuffer = new StringBuffer();
            // 处理单个组织
            for (String id : organizeIds) {
                String[] split = id.split("/");
                // 定义一个标志，当前部门如果不存在则存到错误集合中
                boolean isOk = false;
                if (split.length > 0) {
                    // 从父级一级一级取
                    OrganizeEntity organizeEntity = null;
                    List<OrganizeEntity> infoByFullName = organizeService.getListByFullName(split[0], tenantId);
                    for (OrganizeEntity entity : infoByFullName) {
                        if ("-1".equals(entity.getParentId())) {
                            organizeEntity = entity;
                            break;
                        }
                    }
                    // 从第2个开始遍历
                    if (split.length > 1) {
                        for (int i = 1; i < split.length; i++) {
                            List<OrganizeEntity> infoByFullName1 = organizeService.getListByFullName(split[i], tenantId);
                            // 如果部门不存在则无法导入成功
                            if (infoByFullName1.size() < 1) {
                                isOk = true;
                                break;
                            }
                            for (OrganizeEntity entity : infoByFullName1) {
                                if (organizeEntity != null && organizeEntity.getId().equals(entity.getParentId())) {
                                    organizeEntity = entity;
                                    break;
                                }
                            }
                        }
                    }
                    if (!isOk && Objects.nonNull(organizeEntity)) {
                        if (model != null) {
                            stringBuffer.append("," + organizeEntity.getId());
                        }
                    }
                } else {
                    // 判断如果所属组织不存在，则为错误数据
                    exceptionList.add(exportVO);
                    continue;
                }
            }
            if (stringBuffer.length() < 1) {
                exceptionList.add(exportVO);
                continue;
            }
            model.setOrganizeId(stringBuffer.toString().replaceFirst(",", ""));
            // 处理主管id
            String managerId = exportVO.getManagerId();
            if (StringUtil.isNotEmpty(managerId)) {
                String[] split1 = managerId.split("/");
                if (split1.length > 0) {
                    String account = split1[split1.length - 1];
                    UserEntity entity = getUserByAccount(account);
                    if (Objects.nonNull(entity) && StringUtil.isNotEmpty(entity.getAccount())) {
                        model.setManagerId(entity.getId());
                    }
                }
            }
            // 处理岗位id
            String positionId = exportVO.getPositionId();
            if (StringUtil.isNotEmpty(positionId)) {
                StringBuffer positionIdBuffer = new StringBuffer();
                String[] positionIds = positionId.split(",");
                for (String id : positionIds) {
                    // 岗位名称+编码
                    String[] positionName = id.split("/");
                    // 无编码无名称代表是无用数据，不予保存
                    if (positionName != null && positionName.length > 1) {
                        // 通过名称和编码获取岗位信息
                        List<PositionEntity> positionEntityList = positionService.getListByFullName(positionName[0], positionName[1], tenantId);
                        if (positionEntityList != null && positionEntityList.size() > 0) {
                            PositionEntity positionEntity = positionEntityList.get(0);
                            positionIdBuffer.append("," + positionEntity.getId());
                        }
                    } else {
                        continue;
                    }
                }
                model.setPositionId(positionIdBuffer.toString().replaceFirst(",", ""));
            }
            // 处理角色id
            if (StringUtil.isNotEmpty(exportVO.getRoleId())) {
                String[] roleNames = exportVO.getRoleId().split(",");
                StringBuffer roleId = new StringBuffer();
                for (String roleName : roleNames) {
                    RoleEntity roleEntity = roleService.getInfoByFullName(roleName, tenantId);
                    if (Objects.nonNull(roleEntity)) {
                        roleId.append("," + roleEntity.getId());
                    }
                }
                model.setRoleId(roleId.toString().replaceFirst(",", ""));
            }
            model.setDescription(exportVO.getDescription());
            // 处理性别
            if (StringUtil.isEmpty(exportVO.getGender())) {
                // 性别为必填项，不给默认为错误，不给默认值
                exceptionList.add(exportVO);
                continue;
            }
            if ("男".equals(exportVO.getGender())) {
                model.setGender(1);
            } else if ("女".equals(exportVO.getGender())) {
                model.setGender(2);
            } else {
                model.setGender(3);
            }
            // 处理民族
            if (StringUtil.isNotEmpty(exportVO.getNation())) {
                // 拿到民族的数据
                DictionaryDataEntity dataEntity = dataServiceList.stream().filter(t -> exportVO.getNation().equals(t.getFullName())).findFirst().orElse(null);
                model.setNation(dataEntity != null ? dataEntity.getFullName() : null);
            }
            model.setNativePlace(exportVO.getNativePlace());
            // 处理证件类型
            if (StringUtil.isNotEmpty(exportVO.getCertificatesType())) {
                DictionaryDataEntity dataEntity = dataServiceList1.stream().filter(t -> exportVO.getCertificatesType().equals(t.getFullName())).findFirst().orElse(null);
                model.setNation(dataEntity != null ? dataEntity.getFullName() : null);
            }
            model.setCertificatesNumber(exportVO.getCertificatesNumber());
            // 处理文化程度
            if (StringUtil.isNotEmpty(exportVO.getEducation())) {
                DictionaryDataEntity dataEntity = dataServiceList2.stream().filter(t -> exportVO.getEducation().equals(t.getFullName())).findFirst().orElse(null);
                model.setNation(dataEntity != null ? dataEntity.getFullName() : null);
            }
            // 处理生日
            if (StringUtil.isNotEmpty(exportVO.getBirthday())) {
                Date date = DateUtil.stringToDate(exportVO.getBirthday());
                model.setBirthday(date);
            }
            model.setTelePhone(exportVO.getTelePhone());
            model.setLandline(exportVO.getLandline());
            model.setEmail(exportVO.getEmail());
            model.setUrgentContacts(exportVO.getUrgentContacts());
            model.setUrgentTelePhone(exportVO.getUrgentTelePhone());
            model.setPostalAddress(exportVO.getPostalAddress());
            model.setSortCode(exportVO.getSortCode());
            // 入职时间
            if (StringUtil.isNotEmpty(exportVO.getEntryDate())) {
                Date date = DateUtil.stringToDate(exportVO.getEntryDate());
                model.setEntryDate(date);
            }
            // 设置状态
            if ("禁用".equals(exportVO.getEnabledMark())) {
                model.setEnabledMark(0);
            } else if ("正常".equals(exportVO.getEnabledMark())) {
                model.setEnabledMark(1);
            } else {
                model.setEnabledMark(2);
            }
            importModels.add(model);
        }

        List<UserEntity> entitys = JsonUtil.getJsonToList(importModels, UserEntity.class);
        //记录成功了几条
        int sum = 0;
        //记录第几条失败
        int num = 0;
        for (UserEntity entity : entitys) {
            entity.setHeadIcon("001.png");
//            entity.setPassword("4a7d1ed414474e4033ac29ccb8653d9b");
            entity.setPassword("620c1823ffe750ad64d719809e01ba45");
            try {
                create(entity);
                sum++;
            } catch (Exception e) {
                UserExportVO exportVO = dataList.stream().filter(t -> entity.getAccount().equals(t.getAccount())).findFirst().orElse(null);
                exceptionList.add(exportVO);
                log.error("导入第" + (num + 1) + "条数据失败");
            }
        }
        UserImportVO vo = new UserImportVO();
        vo.setSnum(sum);
        if (exceptionList.size() > 0) {
            vo.setResultType(1);
            vo.setFailResult(JsonUtil.getJsonToList(exceptionList, UserExportExceptionVO.class));
            vo.setFnum(exceptionList.size());
            return vo;
        } else {
            vo.setResultType(0);
            return vo;
        }
    }

    @Override
    public void getOrganizeIdTree(String organizeId, StringBuffer organizeParentIdList) {
        OrganizeEntity entity = organizeService.getInfo(organizeId);
        if (Objects.nonNull(entity) && StringUtil.isNotEmpty(entity.getParentId())) {
            // 记录id
            organizeParentIdList.append(organizeId + ",");
            getOrganizeIdTree(entity.getParentId(), organizeParentIdList);
        }
    }

    @Override
    public DownloadVO exportExceptionData(List<UserExportVO> dataList) {
        DownloadVO vo = exportUtil("account,realName,gender,email,organizeId,managerId,positionId,roleId,sortCode,enabledMark,description,nation,nativePlace,entryDate,certificatesType,certificatesNumber,education,birthday,telePhone,landline,mobilePhone,urgentContacts,urgentTelePhone,postalAddress"
                , "错误报告", dataList);
        return vo;
    }

    @Override
    public DownloadVO exportExceptionData(List<UserExportVO> dataList, String tenantId) {
        DownloadVO vo = exportUtil("account,realName,gender,email,organizeId,managerId,positionId,roleId,sortCode,enabledMark,description,nation,nativePlace,entryDate,certificatesType,certificatesNumber,education,birthday,telePhone,landline,mobilePhone,urgentContacts,urgentTelePhone,postalAddress"
                , "错误报告", dataList, tenantId);
        return vo;
    }

    @Override
    public List<UserEntity> getUserName(List<String> id, Pagination pagination) {
        List<UserEntity> list = new ArrayList<>();
        id.removeAll(Collections.singleton(null));
        if (id.size() > 0) {
            QueryWrapper<UserEntity> queryWrapper = new QueryWrapper<>();
            if (!StringUtil.isEmpty(pagination.getKeyword())) {
                queryWrapper.lambda().and(
                        t -> t.like(UserEntity::getRealName, pagination.getKeyword())
                                .or().like(UserEntity::getAccount, pagination.getKeyword())
                );
            }
            queryWrapper.lambda().in(UserEntity::getId, id);
            queryWrapper.lambda().ne(UserEntity::getEnabledMark, 0);
            queryWrapper.lambda().select(UserEntity::getId, UserEntity::getRealName, UserEntity::getAccount,
                    UserEntity::getGender, UserEntity::getHeadIcon, UserEntity::getMobilePhone);
            Page<UserEntity> page = new Page<>(pagination.getCurrentPage(), pagination.getPageSize());
            IPage<UserEntity> iPage = this.page(page, queryWrapper);
            return pagination.setData(iPage.getRecords(), iPage.getTotal());
        }
        return pagination.setData(list, list.size());
    }

    @Override
    public List<UserEntity> getListByRoleId(String roleId) {
        List<UserEntity> list = new ArrayList<>();
        // 根据roleId获取，用户与组织的关联对象集合
        userRelationService.getListByRoleId(roleId).forEach(u -> {
            list.add(this.getInfo(u.getUserId()));
        });
        return list;
    }

    @Override
    public Boolean delCurRoleUser(List<String> objectIdAll) {
        List<UserRelationEntity> data = userRelationService.getListByObjectIdAll(objectIdAll);
        String[] userIds = data.stream().map(UserRelationEntity::getUserId).toArray(String[]::new);
        delCurUser(userIds);
        return true;
    }

    @Override
    public Boolean delCurUser(String... userIds) {
        for (String id : userIds) {
            AuthUtil.kickoutByUserId(id);
        }
        return true;
    }

    @Override
    public Boolean delCurUserForTenant(String userId, String tenantId) {
        AuthUtil.kickoutByUserId(userId);
        return true;
    }

    @Override
    public List<UserEntity> getAdminList() {
        QueryWrapper<UserEntity> query = new QueryWrapper<>();
        query.lambda().eq(UserEntity::getIsAdministrator, 1);
        query.lambda().orderByAsc(UserEntity::getSortCode).orderByDesc(UserEntity::getCreatorTime);
        return list(query);
    }

    @Override
    public Boolean setAdminListByIds(List<String> adminIds) {
        // 将所有的管理员取消
        QueryWrapper<UserEntity> query = new QueryWrapper<>();
        query.lambda().eq(UserEntity::getIsAdministrator, 1);
        // admin不允许移除管理员
        query.lambda().ne(UserEntity::getAccount, "admin");
        List<UserEntity> list1 = this.list(query);
        for (UserEntity entity : list1) {
            entity.setIsAdministrator(0);
            this.updateById(entity);
        }
        // 重新赋值管理员
        List<UserEntity> list = new ArrayList<>();
        adminIds.stream().forEach(adminId -> {
            UserEntity userEntity = new UserEntity();
            userEntity.setId(adminId);
            userEntity.setIsAdministrator(1);
            // admin无需添加
            if (!"admin".equals(userEntity.getAccount())) {
                list.add(userEntity);
            }
        });
        return this.updateBatchById(list);
    }

    @Override
    public List<UserEntity> getList(List<String> orgIdList, String keyword) {
        // 得到用户关系表
        List<UserRelationEntity> listByObjectId = userRelationService.getListByOrgId(orgIdList);
        if (listByObjectId.size() == 0) {
            return new ArrayList<>();
        }
        QueryWrapper<UserEntity> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().in(UserEntity::getId, listByObjectId.stream().map(UserRelationEntity::getUserId).collect(Collectors.toList())).and(
                t -> t.like(UserEntity::getRealName, keyword)
                        .or().like(UserEntity::getAccount, keyword)
        );
        return this.list(queryWrapper);
    }

    @Override
    public List<UserEntity> getList(Pagination pagination, Boolean filterCurrentUser) {
        // 定义变量判断是否需要使用修改时间倒序
        boolean filterLastTime = false;
        QueryWrapper<UserEntity> queryWrapper = new QueryWrapper<>();
        if (filterCurrentUser) {
            String userId = userProvider.get().getUserId();
            queryWrapper.lambda().ne(UserEntity::getId, userId);
        }
        queryWrapper.lambda().ne(UserEntity::getEnabledMark, 0);
        //关键字（账户、姓名、手机）
        if (!StringUtil.isEmpty(pagination.getKeyword())) {
            filterLastTime = true;
            queryWrapper.lambda().and(
                    t -> t.like(UserEntity::getAccount, pagination.getKeyword())
                            .or().like(UserEntity::getRealName, pagination.getKeyword())
                            .or().like(UserEntity::getMobilePhone, pagination.getKeyword())
            );
        }
        //排序
        queryWrapper.lambda().orderByAsc(UserEntity::getSortCode).orderByDesc(UserEntity::getCreatorTime);
        if (filterLastTime) {
            queryWrapper.lambda().orderByDesc(UserEntity::getLastModifyTime);
        }
        Page<UserEntity> page = new Page<>(pagination.getCurrentPage(), pagination.getPageSize());
        IPage<UserEntity> iPage = this.page(page, queryWrapper);
        return pagination.setData(iPage.getRecords(), iPage.getTotal());
    }

    @Override
    public List<UserByRoleVO> getListByAuthorize(String organizeId, scip.base.Page page) {
        List<UserByRoleVO> jsonToList = new ArrayList<>(16);
        List<String> collect0 = organizeAdministratorService.getListByAuthorize().stream().map(OrganizeEntity::getId).collect(Collectors.toList());
        // 有权限的组织
        List<OrganizeEntity> orgEntityList = organizeService.getOrganizeName(collect0);
        //判断是否搜索关键字
        if (StringUtil.isNotEmpty(page.getKeyword())) {
            //通过关键字查询
            List<UserEntity> list = getList(orgEntityList.stream().map(OrganizeEntity::getId).collect(Collectors.toList()), page.getKeyword());
            //遍历用户给要返回的值插入值
            for (UserEntity entity : list) {
                UserByRoleVO vo = new UserByRoleVO();
                vo.setHeadIcon(UploaderUtil.uploaderImg(entity.getHeadIcon()));
                vo.setId(entity.getId());
                vo.setFullName(entity.getRealName() + "/" + entity.getAccount());
                vo.setEnabledMark(entity.getEnabledMark());
                vo.setIsLeaf(true);
                vo.setHasChildren(false);
                vo.setIcon("icon-jk icon-jk-tree-user2");
                vo.setType("user");
                vo.setGender(entity.getGender());
                List<UserRelationEntity> listByUserId = userRelationService.getListByUserId(entity.getId()).stream().filter(t -> t != null && PermissionConst.ORGANIZE.equals(t.getObjectType())).collect(Collectors.toList());
                StringBuilder stringBuilder = new StringBuilder();
                listByUserId.forEach(t -> {
                    OrganizeEntity organizeEntity = organizeService.getInfo(t.getObjectId());
                    if (organizeEntity != null) {
                        String fullNameByOrgIdTree = organizeService.getFullNameByOrgIdTree(organizeEntity.getOrganizeIdTree(), "/");
                        if (StringUtil.isNotEmpty(fullNameByOrgIdTree)) {
                            stringBuilder.append("," + fullNameByOrgIdTree);
                        }
                    }
                });
                if (stringBuilder.length() > 0) {
                    vo.setOrganize(stringBuilder.toString().replaceFirst(",", ""));
                }
                jsonToList.add(vo);
            }
            return jsonToList;
        }
        //获取所有组织
        List<OrganizeEntity> collect = organizeService.getList().stream().filter(t -> t.getEnabledMark() == 1).collect(Collectors.toList());
        //判断时候传入组织id
        //如果传入组织id，则取出对应的子集
        if (!"0".equals(organizeId)) {
            //通过组织查询部门及人员
            //单个组织
            List<OrganizeEntity> list = collect.stream().filter(t -> organizeId.equals(t.getId())).collect(Collectors.toList());
            if (list.size() > 0) {
                //获取组织信息
                OrganizeEntity organizeEntity = list.get(0);
                // 取出子组织
                List<OrganizeEntity> collect1 = collect.stream().filter(t -> !t.getId().equals(organizeEntity.getId()) && t.getOrganizeIdTree().contains(organizeEntity.getId())).collect(Collectors.toList());
                // 判断组织关系中是否有子部门id
                List<OrganizeEntity> organizeEntities = new ArrayList<>();
                for (OrganizeEntity entity : collect1) {
                    List<OrganizeEntity> collect2 = orgEntityList.stream().filter(t -> entity.getId().equals(t.getId())).collect(Collectors.toList());
                    if (collect2.size() > 0) {
                        organizeEntities.addAll(collect2);
                    }
                }
                // 得到子集的子集
                List<OrganizeEntity> collect2 = orgEntityList.stream().filter(t -> t.getOrganizeIdTree().contains(organizeId)).collect(Collectors.toList());
                // 移除掉上级不是同一个的
                List<OrganizeEntity> collect3 = new ArrayList<>();
                collect2.forEach(t -> {
                    organizeEntities.forEach(oe -> {
                        if (!oe.getId().equals(t.getId()) && t.getOrganizeIdTree().contains(oe.getId())) {
                            collect3.add(t);
                        }
                    });
                });
                organizeEntities.removeAll(collect3);

                //取出组织下的人员
                List<UserEntity> entityList = getListByOrganizeId(organizeId, null);
                for (UserEntity entity : entityList) {
                    UserByRoleVO vo = new UserByRoleVO();
                    vo.setId(entity.getId());
                    vo.setHeadIcon(UploaderUtil.uploaderImg(entity.getHeadIcon()));
                    vo.setFullName(entity.getRealName() + "/" + entity.getAccount());
                    vo.setEnabledMark(entity.getEnabledMark());
                    vo.setIsLeaf(true);
                    vo.setHasChildren(false);
                    vo.setIcon("icon-jk icon-jk-tree-user2");
                    vo.setType("user");
                    vo.setGender(entity.getGender());
                    List<UserRelationEntity> listByUserId = userRelationService.getListByUserId(entity.getId()).stream().filter(t -> t != null && PermissionConst.ORGANIZE.equals(t.getObjectType())).collect(Collectors.toList());
                    StringBuilder stringBuilder = new StringBuilder();
                    listByUserId.forEach(t -> {
                        OrganizeEntity organizeEntity1 = organizeService.getInfo(t.getObjectId());
                        if (organizeEntity1 != null) {
                            String fullNameByOrgIdTree = organizeService.getFullNameByOrgIdTree(organizeEntity1.getOrganizeIdTree(), "/");
                            if (StringUtil.isNotEmpty(fullNameByOrgIdTree)) {
                                stringBuilder.append("," + fullNameByOrgIdTree);
                            }
                        }
                    });
                    if (stringBuilder.length() > 0) {
                        vo.setOrganize(stringBuilder.toString().replaceFirst(",", ""));
                    }
                    jsonToList.add(vo);
                }
                for (OrganizeEntity entitys : organizeEntities) {
                    UserByRoleVO vo = new UserByRoleVO();
                    vo.setId(entitys.getId());
                    vo.setType(entitys.getCategory());
                    vo.setFullName(entitys.getFullName());
                    if ("department".equals(entitys.getCategory())) {
                        vo.setIcon("icon-jk icon-jk-tree-department1");
                    } else {
                        vo.setIcon("icon-jk icon-jk-tree-organization3");
                    }
                    vo.setHasChildren(true);
                    vo.setIsLeaf(false);
                    vo.setEnabledMark(entitys.getEnabledMark());
                    if (StringUtil.isNotEmpty(entitys.getOrganizeIdTree())) {
                        String[] split = entitys.getOrganizeIdTree().split(organizeEntity.getId());
                        if (split.length > 1) {
                            vo.setFullName(organizeService.getFullNameByOrgIdTree(split[1], "/"));
                        }
                    }
                    jsonToList.add(vo);
                }
            }
            return jsonToList;
        }
        List<String> list = new ArrayList<>(16);
        for (OrganizeEntity organizeEntity : orgEntityList) {
            if (organizeEntity != null && organizeEntity.getEnabledMark() == 1) {
                UserByRoleVO userByRoleVO = new UserByRoleVO();
                userByRoleVO.setId(organizeEntity.getId());
                userByRoleVO.setType(organizeEntity.getCategory());
                if ("department".equals(organizeEntity.getCategory())) {
                    userByRoleVO.setIcon("icon-jk icon-jk-tree-department1");
                } else {
                    userByRoleVO.setIcon("icon-jk icon-jk-tree-organization3");
                }
                userByRoleVO.setHasChildren(true);
                userByRoleVO.setIsLeaf(false);
                userByRoleVO.setEnabledMark(organizeEntity.getEnabledMark());
                // 处理断层
                if (StringUtil.isNotEmpty(organizeEntity.getOrganizeIdTree())) {
                    List<String> list1 = new ArrayList<>();
                    String[] split = organizeEntity.getOrganizeIdTree().split(",");
                    list1 = Arrays.asList(split);
                    Collections.reverse(list1);
                    for (String orgId : list1) {
                        OrganizeEntity organizeEntity1 = orgEntityList.stream().filter(t -> t.getId().equals(orgId)).findFirst().orElse(null);
                        if (organizeEntity1 != null && !organizeEntity1.getId().equals(organizeEntity.getId())) {
                            // 记录id
                            list.add(organizeEntity.getId());
                            break;
                        }
                    }
                }
                if (!list.contains(organizeEntity.getId())) {
                    jsonToList.add(userByRoleVO);
                }
            }
        }
        jsonToList.forEach(t -> {
            OrganizeEntity entity = organizeService.getInfo(t.getId());
            t.setFullName(organizeService.getFullNameByOrgIdTree(entity.getOrganizeIdTree(), "/"));
            t.setParentId(entity.getParentId());
        });
        return jsonToList;
    }

    @Override
    public List<UserByRoleVO> getListByAuthorize(String organizeId, scip.base.Page page, String tenantId) {
        List<UserByRoleVO> jsonToList = new ArrayList<>(16);
        List<String> collect0 = organizeAdministratorService.getListByAuthorizeForTenant(tenantId).stream().map(OrganizeEntity::getId).collect(Collectors.toList());
        // 有权限的组织
        List<OrganizeEntity> orgEntityList = organizeService.getOrganizeNameForTenant(collect0, tenantId);
        //判断是否搜索关键字
        if (StringUtil.isNotEmpty(page.getKeyword())) {
            //通过关键字查询
            List<UserEntity> list = getList(orgEntityList.stream().map(OrganizeEntity::getId).collect(Collectors.toList()), page.getKeyword());
            //遍历用户给要返回的值插入值
            for (UserEntity entity : list) {
                UserByRoleVO vo = new UserByRoleVO();
                vo.setHeadIcon(UploaderUtil.uploaderImg(entity.getHeadIcon()));
                vo.setId(entity.getId());
                vo.setFullName(entity.getRealName() + "/" + entity.getAccount());
                vo.setEnabledMark(entity.getEnabledMark());
                vo.setIsLeaf(true);
                vo.setHasChildren(false);
                vo.setIcon("icon-jk icon-jk-tree-user2");
                vo.setType("user");
                vo.setGender(entity.getGender());
                List<UserRelationEntity> listByUserId = userRelationService.getListByUserIdForTenant(entity.getId(), tenantId).stream().filter(t -> t != null && PermissionConst.ORGANIZE.equals(t.getObjectType())).collect(Collectors.toList());
                StringBuilder stringBuilder = new StringBuilder();
                listByUserId.forEach(t -> {
                    OrganizeEntity organizeEntity = organizeService.getInfo(t.getObjectId(), tenantId);
                    if (organizeEntity != null) {
                        String fullNameByOrgIdTree = organizeService.getFullNameByOrgIdTree(organizeEntity.getOrganizeIdTree(), "/", tenantId);
                        if (StringUtil.isNotEmpty(fullNameByOrgIdTree)) {
                            stringBuilder.append("," + fullNameByOrgIdTree);
                        }
                    }
                });
                if (stringBuilder.length() > 0) {
                    vo.setOrganize(stringBuilder.toString().replaceFirst(",", ""));
                }
                jsonToList.add(vo);
            }
            return jsonToList;
        }
        //获取所有组织
        List<OrganizeEntity> collect = organizeService.getListForTenant(tenantId).stream().filter(t -> t.getEnabledMark() == 1).collect(Collectors.toList());
        //判断时候传入组织id
        //如果传入组织id，则取出对应的子集
        if (!"0".equals(organizeId)) {
            //通过组织查询部门及人员
            //单个组织
            List<OrganizeEntity> list = collect.stream().filter(t -> organizeId.equals(t.getId())).collect(Collectors.toList());
            if (list.size() > 0) {
                //获取组织信息
                OrganizeEntity organizeEntity = list.get(0);
                // 取出子组织
                List<OrganizeEntity> collect1 = collect.stream().filter(t -> !t.getId().equals(organizeEntity.getId()) && t.getOrganizeIdTree().contains(organizeEntity.getId())).collect(Collectors.toList());
                // 判断组织关系中是否有子部门id
                List<OrganizeEntity> organizeEntities = new ArrayList<>();
                for (OrganizeEntity entity : collect1) {
                    List<OrganizeEntity> collect2 = orgEntityList.stream().filter(t -> entity.getId().equals(t.getId())).collect(Collectors.toList());
                    if (collect2.size() > 0) {
                        organizeEntities.addAll(collect2);
                    }
                }
                // 得到子集的子集
                List<OrganizeEntity> collect2 = orgEntityList.stream().filter(t -> t.getOrganizeIdTree().contains(organizeId)).collect(Collectors.toList());
                // 移除掉上级不是同一个的
                List<OrganizeEntity> collect3 = new ArrayList<>();
                collect2.forEach(t -> {
                    organizeEntities.forEach(oe -> {
                        if (!oe.getId().equals(t.getId()) && t.getOrganizeIdTree().contains(oe.getId())) {
                            collect3.add(t);
                        }
                    });
                });
                organizeEntities.removeAll(collect3);

                //取出组织下的人员
                List<UserEntity> entityList = getListByOrganizeId(organizeId, null);
                for (UserEntity entity : entityList) {
                    UserByRoleVO vo = new UserByRoleVO();
                    vo.setId(entity.getId());
                    vo.setHeadIcon(UploaderUtil.uploaderImg(entity.getHeadIcon()));
                    vo.setFullName(entity.getRealName() + "/" + entity.getAccount());
                    vo.setEnabledMark(entity.getEnabledMark());
                    vo.setIsLeaf(true);
                    vo.setHasChildren(false);
                    vo.setIcon("icon-jk icon-jk-tree-user2");
                    vo.setType("user");
                    vo.setGender(entity.getGender());
                    List<UserRelationEntity> listByUserId = userRelationService.getListByUserIdForTenant(entity.getId(), tenantId).stream().filter(t -> t != null && PermissionConst.ORGANIZE.equals(t.getObjectType())).collect(Collectors.toList());
                    StringBuilder stringBuilder = new StringBuilder();
                    listByUserId.forEach(t -> {
                        OrganizeEntity organizeEntity1 = organizeService.getInfo(t.getObjectId(), tenantId);
                        if (organizeEntity1 != null) {
                            String fullNameByOrgIdTree = organizeService.getFullNameByOrgIdTree(organizeEntity1.getOrganizeIdTree(), "/", tenantId);
                            if (StringUtil.isNotEmpty(fullNameByOrgIdTree)) {
                                stringBuilder.append("," + fullNameByOrgIdTree);
                            }
                        }
                    });
                    if (stringBuilder.length() > 0) {
                        vo.setOrganize(stringBuilder.toString().replaceFirst(",", ""));
                    }
                    jsonToList.add(vo);
                }
                for (OrganizeEntity entitys : organizeEntities) {
                    UserByRoleVO vo = new UserByRoleVO();
                    vo.setId(entitys.getId());
                    vo.setType(entitys.getCategory());
                    vo.setFullName(entitys.getFullName());
                    if ("department".equals(entitys.getCategory())) {
                        vo.setIcon("icon-jk icon-jk-tree-department1");
                    } else {
                        vo.setIcon("icon-jk icon-jk-tree-organization3");
                    }
                    vo.setHasChildren(true);
                    vo.setIsLeaf(false);
                    vo.setEnabledMark(entitys.getEnabledMark());
                    if (StringUtil.isNotEmpty(entitys.getOrganizeIdTree())) {
                        String[] split = entitys.getOrganizeIdTree().split(organizeEntity.getId());
                        if (split.length > 1) {
                            vo.setFullName(organizeService.getFullNameByOrgIdTree(split[1], "/", tenantId));
                        }
                    }
                    jsonToList.add(vo);
                }
            }
            return jsonToList;
        }
        List<String> list = new ArrayList<>(16);
        for (OrganizeEntity organizeEntity : orgEntityList) {
            if (organizeEntity != null && organizeEntity.getEnabledMark() == 1) {
                UserByRoleVO userByRoleVO = new UserByRoleVO();
                userByRoleVO.setId(organizeEntity.getId());
                userByRoleVO.setType(organizeEntity.getCategory());
                if ("department".equals(organizeEntity.getCategory())) {
                    userByRoleVO.setIcon("icon-jk icon-jk-tree-department1");
                } else {
                    userByRoleVO.setIcon("icon-jk icon-jk-tree-organization3");
                }
                userByRoleVO.setHasChildren(true);
                userByRoleVO.setIsLeaf(false);
                userByRoleVO.setEnabledMark(organizeEntity.getEnabledMark());
                // 处理断层
                if (StringUtil.isNotEmpty(organizeEntity.getOrganizeIdTree())) {
                    List<String> list1 = new ArrayList<>();
                    String[] split = organizeEntity.getOrganizeIdTree().split(",");
                    list1 = Arrays.asList(split);
                    Collections.reverse(list1);
                    for (String orgId : list1) {
                        OrganizeEntity organizeEntity1 = orgEntityList.stream().filter(t -> t.getId().equals(orgId)).findFirst().orElse(null);
                        if (organizeEntity1 != null && !organizeEntity1.getId().equals(organizeEntity.getId())) {
                            // 记录id
                            list.add(organizeEntity.getId());
                            break;
                        }
                    }
                }
                if (!list.contains(organizeEntity.getId())) {
                    jsonToList.add(userByRoleVO);
                }
            }
        }
        jsonToList.forEach(t -> {
            OrganizeEntity entity = organizeService.getInfo(t.getId(), tenantId);
            t.setFullName(organizeService.getFullNameByOrgIdTree(entity.getOrganizeIdTree(), "/", tenantId));
            t.setParentId(entity.getParentId());
        });
        return jsonToList;
    }

    @Override
    public List<String> getUserIdList(List<String> userIds) {
        Set<String> userRelationEntities = new LinkedHashSet<>();
        if (userIds != null) {
            userIds.forEach(userId -> {
                String[] split = userId.split("--");
                if (split.length > 1) {
                    String type = split[1];
                    List<String> listByObjectId = new ArrayList<>(16);
                    if (PermissionConst.COMPANY.equalsIgnoreCase(type) || PermissionConst.DEPARTMENT.equalsIgnoreCase(type)) {
                        // 得到子组织Id
                        List<String> orgIds = organizeService.getUnderOrganizations(split[0]);
                        orgIds.add(split[0]);
                        listByObjectId = userRelationService.getListByOrgId(orgIds).stream().map(UserRelationEntity::getUserId).collect(Collectors.toList());
                    } else if ("user".equalsIgnoreCase(type)) {
                        userRelationEntities.add(split[0]);
                    } else {
                        listByObjectId = userRelationService.getListByObjectId(split[0], type).stream().map(UserRelationEntity::getUserId).collect(Collectors.toList());
                    }
                    userRelationEntities.addAll(listByObjectId);
                } else if (split.length > 0) {
                    userRelationEntities.add(split[0]);
                }
            });
        }
        return new ArrayList<>(userRelationEntities);
    }

    @Override
    public void delResourceByRole(SaveBatchForm saveBatchForm) {
        List<String> moduleIds = Arrays.asList(saveBatchForm.getModule());
        String[] roleIds = saveBatchForm.getRoleIds();
        List<String> resourceIds = this.baseMapper.selectResourseIdsByModuleIdIn(moduleIds);
        for (String resourceId : resourceIds) {
            authorizeService.removeByItemIdAndObjectIdInAndObjectType(resourceId, roleIds, "Role");
        }
    }

    @Override
    public DownloadVO exportExcelForTenant(String dataType, String selectKey, PaginationUser pagination, String tenantId) {
        List<UserEntity> entityList = new ArrayList<>();
        if ("0".equals(dataType)) {
            entityList = getList(pagination, pagination.getOrganizeId(), false, true, tenantId);
        } else if ("1".equals(dataType)) {
            entityList = getList(tenantId);
        }
        List<UserExportVO> modeList = new ArrayList<>();
        List<OrganizeEntity> organizeList = null;
        // 长度超过300代表是全部数据
        if (entityList.size() > 300) {
            // 大约100则直接初始化给100
            organizeList = new ArrayList<>(100);
            List<String> organizeId = entityList.stream().map(t -> t.getOrganizeId()).collect(Collectors.toList());
            organizeList = organizeService.getOrganizeNameForTenant(organizeId, tenantId);
        }
        for (UserEntity entity : entityList) {
            UserExportVO model = new UserExportVO();
            model.setAccount(entity.getAccount());
            model.setRealName(entity.getRealName());
            // 组织
            // 定义多组织集合
            StringBuffer stringBuffer = new StringBuffer();
            // 获取该用户的所有组织关系
            List<UserRelationEntity> allOrgRelationByUserId = userRelationService.getAllOrgRelationByUserId(entity.getId(), tenantId);
            for (UserRelationEntity userRelationEntity : allOrgRelationByUserId) {
                String id = userRelationEntity.getObjectId();
                OrganizeEntity organize = null;
                // 得到该组织信息
                if (organizeList != null) {
                    organize = organizeList.stream().filter(t -> id.equals(t.getId())).findFirst().orElse(null);
                } else {
                    organize = organizeService.getInfo(id, tenantId);
                }
                // 得到父级id树
                if (organize != null && StringUtil.isNotEmpty(organize.getOrganizeIdTree())) {
                    String[] split = organize.getOrganizeIdTree().split(",");
                    StringBuffer organizeIdTree = new StringBuffer();
                    for (String parentId : split) {
                        OrganizeEntity organizes = null;
                        if (organizeList != null) {
                            organizes = organizeList.stream().filter(t -> parentId.equals(t.getId())).findFirst().orElse(null);
                        } else {
                            organizes = organizeService.getInfo(parentId, tenantId);
                        }
                        if (Objects.nonNull(organizes) && StringUtil.isNotEmpty(organizes.getFullName())) {
                            organizeIdTree.append("/" + organizes.getFullName());
                        }
                    }
                    String toString = organizeIdTree.toString();
                    if (StringUtil.isNotEmpty(toString)) {
                        String organizeId = toString.replaceFirst("/", "");
                        stringBuffer.append("," + organizeId);
                    }
                }
            }
            model.setOrganizeId(stringBuffer.toString().replaceFirst(",", ""));
            // 主管
            UserEntity info = getInfo(entity.getManagerId());
            if (Objects.nonNull(info) && StringUtil.isNotEmpty(info.getRealName()) && StringUtil.isNotEmpty(info.getAccount())) {
                model.setManagerId(info.getRealName() + "/" + info.getAccount());
            }
            // 岗位
            List<UserRelationEntity> listByObjectType = userRelationService.getListByObjectType(entity.getId(), PermissionConst.POSITION, tenantId);
            StringBuffer positionName = new StringBuffer();
            for (UserRelationEntity userRelationEntity : listByObjectType) {
                if (StringUtil.isNotEmpty(userRelationEntity.getObjectId())) {
                    PositionEntity positionEntity = positionService.getInfo(userRelationEntity.getObjectId(), tenantId);
                    if (Objects.nonNull(positionEntity)) {
                        positionName.append("," + positionEntity.getFullName() + "/" + positionEntity.getEnCode());
                    }
                }
            }
            // 判断岗位是否需要导出
            if (positionName.length() > 0) {
                model.setPositionId(positionName.toString().replaceFirst(",", ""));
            }

            // 角色
            List<UserRelationEntity> listByObjectType1 = userRelationService.getListByObjectType(entity.getId(), PermissionConst.ROLE, tenantId);
            StringBuffer roleName = new StringBuffer();
            for (UserRelationEntity userRelationEntity : listByObjectType1) {
                if (StringUtil.isNotEmpty(userRelationEntity.getObjectId())) {
                    RoleEntity roleEntity = roleService.getInfo(userRelationEntity.getObjectId(), tenantId);
                    if (Objects.nonNull(roleEntity)) {
                        roleName.append("," + roleEntity.getFullName());
                    }
                }
            }
            if (roleName.length() > 0) {
                model.setRoleId(roleName.toString().replaceFirst(",", ""));
            }

            model.setDescription(entity.getDescription());
            // 性别
            if (entity.getGender() != null) {
                if (entity.getGender() == 1) {
                    model.setGender("男");
                } else if (entity.getGender() == 2) {
                    model.setGender("女");
                } else if (entity.getGender() == 3) {
                    model.setGender("保密");
                }
            }
            // 民族
            DictionaryDataEntity dictionaryDataEntity = dictionaryDataApi.getInfo(entity.getNation(), tenantId);
            if (Objects.nonNull(dictionaryDataEntity)) {
                model.setNation(dictionaryDataEntity.getFullName());
            }
            model.setNativePlace(entity.getNativePlace());
            // 证件类型
            DictionaryDataEntity dictionaryDataEntity1 = dictionaryDataApi.getInfo(entity.getCertificatesType(), tenantId);
            if (Objects.nonNull(dictionaryDataEntity1)) {
                model.setCertificatesType(dictionaryDataEntity1.getFullName());
            }
            model.setCertificatesNumber(entity.getCertificatesNumber());
            // 文化程度
            DictionaryDataEntity dictionaryDataEntity2 = dictionaryDataApi.getInfo(entity.getEducation(), tenantId);
            if (Objects.nonNull(dictionaryDataEntity2)) {
                model.setEducation(dictionaryDataEntity2.getFullName());
            }
            // 生日
            SimpleDateFormat sf1 = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
            if (entity.getBirthday() != null) {
                String birthday = sf1.format(entity.getBirthday());
                model.setBirthday(birthday);
            }
            model.setTelePhone(entity.getTelePhone());
            model.setLandline(entity.getLandline());
            model.setMobilePhone(entity.getMobilePhone());
            model.setEmail(entity.getEmail());
            model.setUrgentContacts(entity.getUrgentContacts());
            model.setUrgentTelePhone(entity.getUrgentTelePhone());
            model.setPostalAddress(entity.getPostalAddress());
            model.setSortCode(entity.getSortCode());
            // 设置状态
            if (entity.getEnabledMark() == 0) {
                model.setEnabledMark("禁用");
            } else if (entity.getEnabledMark() == 1) {
                model.setEnabledMark("正常");
            } else {
                model.setEnabledMark("锁定");
            }
            // 入职时间
            if (entity.getEntryDate() != null) {
                String entryDate = sf1.format(entity.getEntryDate());
                model.setEntryDate(entryDate);
            }
            modeList.add(model);
        }
        return exportUtil(selectKey, "用户信息", modeList, tenantId);
    }

    @Override
    public List<UserEntity> getListForTenant(PaginationUser pagination, String organizeId, boolean flag, boolean filter, String tenantId) {
        // 列表是否需要修改时间倒序
        boolean filterLastTime = false;
        String userId = UserProvider.getLoginUserId();
        log.info("获取token成功");
        //默认查的是该组织下的租户管理员
        if (StringUtil.isEmpty(organizeId)) {
            return new ArrayList<>();
        }

        QueryWrapper<UserEntity> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().eq(UserEntity::getTenantId, tenantId);
        if (flag) {
            queryWrapper.lambda().ne(UserEntity::getId, userId);
        }
        //排除超级管理员admin
        if (filter) {
            queryWrapper.lambda().ne(UserEntity::getAccount, "admin");
        }
        //获取下级组织
        if (!StringUtil.isEmpty(organizeId)) {
//            List<String> orgIdList = organizeService.getUnderOrganizationss(organizeId, tenantId);
            List<String> orgIdList = null;
            PageHelper.startPage((int) pagination.getCurrentPage(), (int) pagination.getPageSize());
            // 用户idList
            List<String> query = new ArrayList<>(16);
            String dbSchema = "";
            String dbName = "";
            // 判断是否为多租户
            if (configValueUtil.isMultiTenancy()) {
                dbSchema = DataSourceContextHolder.getDatasourceName();
                dbName = DataSourceContextHolder.getDatasourceName();
            } else {
                dbSchema = dataSourceUtil.getDbSchema();
                dbName = dataSourceUtil.getDbName();
            }
            String keyword = null;
            if (StringUtil.isNotEmpty(pagination.getKeyword())) {
                keyword = "%" + pagination.getKeyword() + "%";
            }
            //设置租户管理员,硬编码
            String roleId = null;
            RoleEntity userRole = roleService.selectForTenantRoleId(tenantId, "TENANTADMIN");
            if (userRole != null) {
                roleId = userRole.getId();
            }
            if (DbBase.KINGBASE_ES.equalsIgnoreCase(dataSourceUtil.getDbType())) {
                query = userMapper.queryKingbaseForRole(organizeId, orgIdList, keyword, dbSchema, roleId, PermissionConst.ROLE, tenantId);
            } else if (DbBase.ORACLE.equalsIgnoreCase(dataSourceUtil.getDbType())) {
                query = userMapper.queryOracleForRole(organizeId, orgIdList, keyword, roleId, PermissionConst.ROLE, tenantId);
            } else if (DbBase.DM.equalsIgnoreCase(dataSourceUtil.getDbType())) {
                query = userMapper.queryDmForRole(organizeId, orgIdList, keyword, dbSchema, roleId, PermissionConst.ROLE, tenantId);
            } else if (DbBase.POSTGRE_SQL.equalsIgnoreCase(dataSourceUtil.getDbType())) {
                query = userMapper.queryPostgreForRole(organizeId, orgIdList, keyword, roleId, PermissionConst.ROLE, tenantId);
            } else {
                query = userMapper.queryForRole(organizeId, orgIdList, keyword, roleId, PermissionConst.ROLE, tenantId);
            }
            PageInfo pageInfo = new PageInfo(query);
            // 赋值分页参数
            pagination.setTotal(pageInfo.getTotal());
            pagination.setCurrentPage(pageInfo.getPageNum());
            pagination.setPageSize(pageInfo.getPageSize());
            if (pageInfo.getList().size() > 0) {
                // 存放返回结果
                List<UserEntity> entityList = new ArrayList<>(16);
                for (Object userIds : pageInfo.getList()) {
                    QueryWrapper<UserEntity> queryWrapper1 = new QueryWrapper<>();
                    queryWrapper1.lambda().eq(UserEntity::getTenantId, tenantId);
                    queryWrapper1.lambda().eq(UserEntity::getId, userIds);
                    UserEntity userEntity = this.getOne(queryWrapper1);
                    entityList.add(userEntity);
                }
                return entityList;
            } else {
                return new ArrayList<>();
            }
        }
        if (!userProvider.get().getIsAdministrator()) {
            // 通过权限转树
            List<OrganizeAdministratorEntity> listss = organizeAdministratorService.getOrganizeAdministratorEntity(UserProvider.getLoginUserId(), tenantId);
            Set<String> orgIds = new HashSet<>(16);
            // 判断自己是哪些组织的管理员
            listss.stream().forEach(t -> {
                if (t != null) {
                    if (t.getThisLayerSelect() != null && t.getThisLayerSelect() == 1) {
                        orgIds.add(t.getOrganizeId());
                    }
                    if (t.getSubLayerSelect() != null && t.getSubLayerSelect() == 1) {
                        List<String> underOrganizations = organizeService.getUnderOrganizations(t.getOrganizeId(), tenantId);
                        orgIds.addAll(underOrganizations);
                    }
                }
            });
            List<String> list1 = new ArrayList<>(orgIds);
            // 得到所有有权限的组织
            List<OrganizeEntity> organizeName = organizeService.getOrganizeName(list1, tenantId);
            // 用户关系表得到所有的人
            List<String> collect = organizeName.stream().map(OrganizeEntity::getId).collect(Collectors.toList());
            List<UserRelationEntity> listByObjectIdAll = userRelationService.getListByOrgId(collect);
            List<String> collect1 = listByObjectIdAll.stream().map(UserRelationEntity::getUserId).distinct().collect(Collectors.toList());
            return getUserNames(collect1, pagination, false, false);
        }
        //关键字（账户、姓名、手机）
        if (!StringUtil.isEmpty(pagination.getKeyword())) {
            filterLastTime = true;
            queryWrapper.lambda().and(
                    t -> t.like(UserEntity::getAccount, pagination.getKeyword())
                            .or().like(UserEntity::getRealName, pagination.getKeyword())
                            .or().like(UserEntity::getMobilePhone, pagination.getKeyword())
            );
        }
        //排序
        queryWrapper.lambda().orderByAsc(UserEntity::getSortCode).orderByDesc(UserEntity::getCreatorTime);
        if (filterLastTime) {
            queryWrapper.lambda().orderByDesc(UserEntity::getLastModifyTime);
        }
        Page<UserEntity> page = new Page<>(pagination.getCurrentPage(), pagination.getPageSize());
        IPage<UserEntity> iPage = this.page(page, queryWrapper);
        return pagination.setData(iPage.getRecords(), iPage.getTotal());

    }
    // 递归方法：传入当前层级的组织实体列表和 orgIdCategoryMap
    private void processOrganizeEntities(List<OrganizeEntity> departmentResult,List<OrganizeEntity> organizeEntityList,
                                         Map<String, String> orgIdCategoryMap,
                                         String orgId) {
        // 第一级过滤：筛选出 parentId 不为空且等于 orgId 的元素
        List<OrganizeEntity> filteredListForOneLevelDepartment = organizeEntityList.stream()
                .filter(t -> t.getParentId() != null && t.getParentId().equals(orgId))
                .filter(t -> {
                    String id = t.getId();
                    return "department".equals(orgIdCategoryMap.get(id));
                })        // 第二级过滤：进一步剔除不符合条件的元素
                .collect(Collectors.toList());

        // 将符合条件的节点加入结果集
        departmentResult.addAll(filteredListForOneLevelDepartment);

        // 递归处理下一层级
        for (OrganizeEntity entity : filteredListForOneLevelDepartment) {
            processOrganizeEntities(departmentResult,organizeEntityList, orgIdCategoryMap, entity.getId());
        }
    }
    // 递归方法：传入当前层级的组织实体列表和 orgIdCategoryMap
    private void processOrganizeEntitiesNew(List<OrganizeEntity> departmentResult,
                                         Map<String, String> orgIdCategoryMap,
                                         String orgId) {
        // 第一级过滤：筛选出 parentId 不为空且等于 orgId 的元素
        List<OrganizeEntity> organizeEntityList=organizeService.getOrgListByParentId(orgId);

        List<OrganizeEntity> filteredListForOneLevelDepartment = organizeEntityList.stream()
                .filter(t -> {
                    String id = t.getId();
                    return "department".equals(orgIdCategoryMap.get(id));
                })        // 第二级过滤：进一步剔除公司，只保留部门
                .collect(Collectors.toList());

        // 将符合条件的节点加入结果集
        departmentResult.addAll(filteredListForOneLevelDepartment);

        // 递归处理下一层级
        for (OrganizeEntity entity : filteredListForOneLevelDepartment) {
            processOrganizeEntitiesNew(departmentResult, orgIdCategoryMap, entity.getId());
        }
    }

    @Override
    public List<UserInfoVO> getUserListByOrgOrDept(String orgId, String deptId) {

        QueryWrapper<UserEntity> queryWrapper = new QueryWrapper<>();
        // 没有就返回空
        if (StringUtil.isEmpty(orgId) && StringUtil.isEmpty(deptId)) {
            return new ArrayList<>();
        }
        if (!StringUtil.isEmpty(orgId)) {
            List<OrganizeEntity> departmentResult=new ArrayList<>();
            List<OrganizeEntity> organizeEntityList = organizeService.getOrgListByTreeId(orgId);
            //拿到idCategoryMap
            Map<String, String> orgIdCategoryMap = organizeEntityList.stream().filter(t -> t.getCategory() != null).collect(Collectors.toMap(OrganizeEntity::getId, OrganizeEntity::getCategory));
            // 开始递归处理拿下属部门，初始 orgId 为根节点的 ID
            processOrganizeEntities(departmentResult,organizeEntityList, orgIdCategoryMap,orgId );

            List<String> orgIds=departmentResult.stream().map(v->v.getId()).collect(Collectors.toList());
            List<UserRelationEntity> userOrgEntities =    userRelationService.getListByOrgId(orgIds);
//            List<UserRelationEntity> userOrgEntities = userRelationService.getListByObjectTypeId(orgId);
            if (userOrgEntities != null && !userOrgEntities.isEmpty()) {
                queryWrapper.lambda().in(UserEntity::getId, userOrgEntities.stream().map(UserRelationEntity::getUserId).collect(Collectors.toList()));
            } else {
                return new ArrayList<>();
            }
        }
        if (!StringUtil.isEmpty(deptId)) {
//            List<UserRelationEntity> userDeptEntities = userRelationService.getListByObjectTypeId(deptId, PermissionConst.ORGANIZE);
//            if (userDeptEntities != null && !userDeptEntities.isEmpty()) {
//                queryWrapper.lambda().in(UserEntity::getId, userDeptEntities.stream().map(UserRelationEntity::getUserId).collect(Collectors.toList()));
//            } else {
//                return new ArrayList<>();
//            }
            List<OrganizeEntity> organizeEntityList = organizeService.getOrgListByTreeId(deptId);
            List<String> orgIds = organizeEntityList.stream().map(v -> v.getId()).collect(Collectors.toList());
            List<UserRelationEntity> userOrgEntities = userRelationService.getListByOrgId(orgIds);
//            List<UserRelationEntity> userOrgEntities = userRelationService.getListByObjectTypeId(orgId, PermissionConst.ORGANIZE);
            if (userOrgEntities != null && !userOrgEntities.isEmpty()) {
                queryWrapper.lambda().in(UserEntity::getId, userOrgEntities.stream().map(UserRelationEntity::getUserId).collect(Collectors.toList()));
            } else {
                return new ArrayList<>();
            }
        }
        queryWrapper.lambda().orderByAsc(UserEntity::getSortCode).orderByDesc(UserEntity::getCreatorTime);
        List<UserEntity> list = this.list(queryWrapper);
        //获取全部岗位信息
        Map<String, String> positionMap = positionService.getList().stream().collect(Collectors.toMap(PositionEntity::getId, PositionEntity::getFullName));
        Map<String, String> orgMap = organizeService.getList().stream().collect(Collectors.toMap(OrganizeEntity::getId, OrganizeEntity::getFullName));
        return list.stream().map(t -> {
            UserInfoVO userInfoVO = new UserInfoVO();
            userInfoVO.setId(t.getId());
            userInfoVO.setAccount(t.getAccount());
            userInfoVO.setRealName(t.getRealName());

            userInfoVO.setOrganizeId(t.getOrganizeId());
            userInfoVO.setOrganizeName(orgMap.getOrDefault(t.getOrganizeId(), ""));
            userInfoVO.setPositionId(t.getPositionId());
            userInfoVO.setPositionName(positionMap.getOrDefault(t.getPositionId(), ""));
            userInfoVO.setTelePhone(t.getTelePhone());
            userInfoVO.setEmail(t.getEmail());
            userInfoVO.setMobilePhone(t.getMobilePhone());
            return userInfoVO;
        }).collect(Collectors.toList());

    }

    private String getColumns(Integer key) {
        Map<Integer, String> map = new HashMap<>();
        map.put(1, "账号");
        map.put(2, "姓名");
        map.put(3, "性别");
        map.put(4, "手机");
        map.put(5, "说明");
        map.put(6, "状态");
        map.put(7, "排序");
        map.put(8, "是否管理员");
        map.put(9, "锁定标志");
        map.put(10, "添加时间");
        map.put(11, "部门");
        return map.get(key);
    }

    /**
     * 判断上级是否直属主管的值是否为我的下属
     *
     * @param id
     * @param managerId
     * @param num
     */
    private boolean recursionSubordinates(String id, String managerId, int num) {
        UserEntity entity = getInfo(managerId);
        num++;
        if (entity != null && entity.getId().equals(id)) {
            return true;
        }
        if (num < 10) {
            if (entity != null) {
                return recursionSubordinates(id, entity.getManagerId(), num);
            }
            return false;
        } else {
            return false;
        }
    }

    /**
     * 判断上级是否直属主管的值是否为我的下属
     *
     * @param id
     * @param managerId
     * @param num
     * @param tenantId  租户id
     * @return
     */
    private boolean recursionSubordinates(String id, String managerId, int num, String tenantId) {
        UserEntity entity = getInfoForTenantId(managerId, tenantId);
        num++;
        if (entity != null && entity.getId().equals(id)) {
            return true;
        }
        if (num < 10) {
            if (entity != null) {
                return recursionSubordinates(id, entity.getManagerId(), num, tenantId);
            }
            return false;
        } else {
            return false;
        }
    }

}
