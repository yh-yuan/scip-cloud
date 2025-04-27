package scip.service.impl;

import cn.hutool.core.util.BooleanUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.ObjectUtils;
import scip.base.SysConfigApi;
import scip.base.SystemApi;
import scip.base.UserInfo;
import scip.base.entity.InterfaceOauthEntity;
import scip.base.entity.SysConfigEntity;
import scip.base.entity.SystemEntity;
import scip.base.model.base.SystemBaeModel;
import scip.base.model.button.ButtonModel;
import scip.base.model.column.ColumnModel;
import scip.base.model.form.ModuleFormModel;
import scip.base.model.module.ModuleModel;
import scip.base.model.resource.ResourceModel;
import scip.base.service.InterfaceOauthService;
import scip.base.service.SysconfigService;
import scip.base.service.SystemService;
import scip.config.ConfigValueUtil;
import scip.constant.MsgCode;
import scip.database.enums.TenantDbSchema;
import scip.database.model.TenantVO;
import scip.database.util.TenantDataSourceUtil;
import scip.exception.LoginException;
import scip.granter.UserDetailsServiceBuilder;
import scip.model.BaseSystemInfo;
import scip.model.UserMenuModel;
import scip.model.login.*;
import scip.permission.*;
import scip.permission.constant.PermissionConst;
import scip.permission.entity.*;
import scip.permission.model.authorize.AuthorizeVO;
import scip.permission.model.organizerelation.AutoGetMajorOrgIdModel;
import scip.permission.model.role.RoleInfoModel;
import scip.permission.model.user.UserUpdateModel;
import scip.permission.service.SignService;
import scip.permission.service.UserService;
import scip.permissions.PermissionInterfaceImpl;
import scip.portal.PortalApi;
import scip.portal.model.PortalSelectModel;
import scip.service.LoginService;
import scip.util.*;
import scip.util.data.DataSourceContextHolder;
import scip.util.treeutil.ListToTreeUtil;
import scip.util.treeutil.SumTree;
import scip.util.treeutil.newtreeutil.TreeDotUtils;
import scip.utils.LoginHolder;

import java.util.*;
import java.util.stream.Collectors;

/**
 * @author scip开发平台组
 * @version V1.0.0
 * @copyright scip
 */
@Slf4j
@Service
public class LoginServiceImpl implements LoginService {
    @Autowired
    private ConfigValueUtil configValueUtil;
    @Autowired
    private UserProvider userProvider;
    @Autowired
    private UserApi userApi;
    @Autowired
    private UserRelationApi userRelationApi;
    @Autowired
    private OrganizeApi organizeApi;
    @Autowired
    private PositionApi positionApi;
    @Autowired
    private RoleApi roleApi;
    @Autowired
    private AuthorizeApi authorizeApi;
    @Autowired
    private SysConfigApi sysconfigApi;
    @Autowired
    private PortalApi portalApi;
    @Autowired
    private RedisUtil redisUtil;
    @Autowired
    private CacheKeyUtil cacheKeyUtil;
    @Autowired
    private OrganizeRelationApi organizeRelationApi;
    @Autowired
    private SystemApi systemApi;
    @Autowired
    private UserDetailsServiceBuilder userDetailsServiceBuilder;
    @Autowired
    private SignService signService;
    @Autowired
    private SysconfigService sysconfigService;
    @Autowired
    private UserService userService;
    @Autowired
    private InterfaceOauthService interfaceOauthService;

    @Autowired
    private SystemService systemService;

    @Override
    public UserInfo getTenantAccount(UserInfo userInfo) throws LoginException {
        String tenantCode = "";
        if (configValueUtil.isMultiTenancy()) {
            String[] tenantAccount = userInfo.getUserAccount().split("\\@");
            tenantCode = tenantAccount.length == 1 ? userInfo.getUserAccount() : tenantAccount[1];
//            userInfo.setUserAccount(tenantAccount.length == 1 ? "admin" : tenantAccount[1]);
            if (tenantAccount.length > 2 || tenantCode.length() > 11) {
                throw new LoginException(MsgCode.LOG102.get());
            }
            TenantVO tenantVO = new TenantVO();
            if (userInfo.getUserAccount().contains("@")) {
                tenantVO = TenantDataSourceUtil.getRemoteTenantInfo(tenantCode);
            } else {
                tenantVO.setDataSchema(TenantDbSchema.DEFAULT);
                tenantVO.setDbName("技术平台");
                tenantVO.setId("admin");
            }
            TenantDataSourceUtil.switchTenant(tenantCode, tenantVO);
            //切换成租户库
            userInfo.setTenantId(tenantVO.getId());
            userInfo.setTenantDbConnectionString(DataSourceContextHolder.getDatasourceName());
            userInfo.setAssignDataSource(DataSourceContextHolder.isAssignDataSource());
//            //查库测试
//            BaseSystemInfo baseSystemInfo = null;
//            try {
//                baseSystemInfo = getBaseSystemConfig(userInfo.getTenantId(), userInfo.getTenantDbConnectionString(), userInfo.isAssignDataSource());
//            }catch (Exception e) {
//                log.error("登录获取系统配置失败: {}", e.getMessage());
//            }
//            if(baseSystemInfo == null || baseSystemInfo.getSingleLogin() == null) {
//                if (configValueUtil.getMultiTenancyUrl().contains("https")) {
//                    throw new LoginException("租户登录失败，请用手机验证码登录");
//                } else {
//                    throw new LoginException("数据库异常，请联系管理员处理");
//                }
//            }
        }
        return userInfo;
    }

    @Override
    public UserInfo userInfo(UserInfo userInfo, BaseSystemInfo sysConfigInfo) throws LoginException {
        //获取账号信息
        UserEntity userEntity = LoginHolder.getUserEntity();
        if (userEntity == null) {
            userEntity = userDetailsServiceBuilder.getUserDetailService(userInfo.getUserDetailKey()).loadUserEntity(userInfo);
            LoginHolder.setUserEntity(userEntity);
        }

        //安全设置验证
        String platformType = configValueUtil.getPlatformType();
        if ("LOCAL".equals(platformType)) { //读本身的系统配置
            checkUser(userEntity, userInfo, sysConfigInfo);
        } else if ("CLOUD".equals(platformType)) { //读超级管理员的系统配置
            List<SysConfigEntity> allList = sysconfigService.selectAllBaseInfo();
            List<SysConfigEntity> list = allList.stream()
                    .filter(t -> !"QYHConfig".equals(t.getCategory()) && !"MPConfig".equals(t.getCategory()) && t.getTenantId() == null)
                    .collect(Collectors.toList());
            Map<String, String> objModel = new HashMap<>();
            for (SysConfigEntity entity : list) {
                objModel.put(entity.getFkey(), entity.getValue());
            }
            BaseSystemInfo baseSystemInfo = JsonUtil.getJsonToBean(objModel, BaseSystemInfo.class);
            checkUser(userEntity, userInfo, baseSystemInfo);
        }

//        userInfo.setIsAdministrator(BooleanUtil.toBoolean(String.valueOf(userEntity.getIsAdministrator())));
        userInfo.setUserId(userEntity.getId());
        userInfo.setUserAccount(userEntity.getAccount());
        userInfo.setUserName(userEntity.getRealName());
        userInfo.setUserIcon(userEntity.getHeadIcon());
        userInfo.setTheme(userEntity.getTheme());
        userInfo.setOrganizeId(userEntity.getOrganizeId());
        userInfo.setPortalId(userEntity.getPortalId());
        userInfo.setIsAdministrator(BooleanUtil.toBoolean(String.valueOf((userEntity.getIsAdministrator()))));

        // 添加过期时间
        String time = sysConfigInfo.getTokenTimeout();
        if (StringUtil.isNotEmpty(time)) {
            Integer minu = Integer.valueOf(time);
            userInfo.setOverdueTime(DateUtil.dateAddMinutes(null, minu));
            userInfo.setTokenTimeout(minu);
        }
        //添加租户id
        userInfo.setTenantId(userEntity.getTenantId());

        userInfo.setLoginIpAddress(IpUtil.getIpAddr());
        userInfo.setLoginTime(DateUtil.getmmNow());
        userInfo.setLoginPlatForm(ServletUtil.getUserAgent());
        userInfo.setPrevLoginTime(userEntity.getPrevLogTime());
        userInfo.setPrevLoginIpAddress(userEntity.getPrevLogIp());
        userInfo.setPrevLoginIpAddressName(IpUtil.getIpCity(userEntity.getPrevLogIp()));
        // 生成id
        String token = RandomUtil.uuId();
        userInfo.setId(cacheKeyUtil.getLoginToken(userInfo.getTenantId()) + token);

        createUserOnline(userInfo);
        return userInfo;
    }

    /**
     * 创建用户在线信息
     *
     * @param userInfo
     */
    private void createUserOnline(UserInfo userInfo) {
        String userId = userInfo.getUserId();
        String authorize = String.valueOf(redisUtil.getString(cacheKeyUtil.getUserAuthorize() + userId));
        redisUtil.remove(authorize);
        //记录Token
        //记录在线
        if (ServletUtil.getIsMobileDevice()) {
//            redisUtil.insert(cacheKeyUtil.getMobileLoginOnline() + userId, userInfo.getId(), time);
            //记录移动设备CID,用于消息推送
            if (ServletUtil.getHeader("clientId") != null) {
                String clientId = ServletUtil.getHeader("clientId");
                Map<String, String> map = new HashMap<>(16);
                map.put(userInfo.getUserId(), clientId);
                redisUtil.insert(cacheKeyUtil.getMobileDeviceList(), map);
            }
        }
    }

    private UserCommonInfoVO data(UserInfo userInfo, UserEntity userEntity) {
        userInfo.setManagerId(userInfo.getManagerId());
        boolean b = userInfo.getIsAdministrator();
        if (userEntity != null && StringUtil.isEmpty(userEntity.getSystemId())) {
            SystemEntity systemEntity = systemApi.getMainSystem();
            userInfo.setSystemId(systemEntity.getId());
            userEntity.setSystemId(systemEntity.getId());
        }
        this.userInfo(userInfo, userInfo.getUserId(), b, userEntity);
        if( b ) {
            //公司Id
            List<OrganizeEntity> list = organizeApi.getList();
            List<String>  ids=  list.stream().map(v->v.getId()).collect(Collectors.toList());
            userInfo.setSubOrganizeIds( ids.toArray(new String[ids.size()]));
        }else{
            List<OrganizeEntity>  orgs = organizeApi.getUnderOrganizationInfos(userInfo.getOrganizeId(),"");
            if(Objects.nonNull(orgs)) {
                List<String>  ids=  orgs.stream().map(v->v.getId()).collect(Collectors.toList());
                userInfo.setSubOrganizeIds(ids.toArray(new String[ids.size()]));
            }
        }
        List<String> subordinateIdsList = userApi.getListByManagerId(userInfo.getUserId()).stream().map(UserEntity::getId).collect(Collectors.toList());
        userInfo.setSubordinateIds(subordinateIdsList);
        userInfo.setLoginTime(DateUtil.getmmNow());
        userInfo.setLoginPlatForm(ServletUtil.getUserAgent());
        BaseSystemInfo baseSystemInfo = sysconfigApi.getSysConfigInfo();
        UserCommonInfoVO infoVO = JsonUtil.getJsonToBean(genUserInfo(userInfo, baseSystemInfo), UserCommonInfoVO.class);
        // 角色数组
        infoVO.setRoleIds(userInfo.getRoleIds());
        // 角色名称
        StringBuilder roleName = new StringBuilder();
        for (RoleEntity entity : roleApi.getListByIds(userInfo.getRoleIds())) {
            roleName.append("," + entity.getFullName());
        }
        if (roleName.length() > 0) {
            infoVO.setRoleName(roleName.toString().replaceFirst(",", ""));
        }
        // 主管
        UserEntity info = userApi.getInfoById(userEntity.getManagerId());
        if (info != null) {
            infoVO.setManager(info.getRealName() + "/" + info.getAccount());
        }
        // 手机
        infoVO.setMobilePhone(userEntity.getMobilePhone());
        // 邮箱
        infoVO.setEmail(userEntity.getEmail());
        // 生日
        infoVO.setBirthday(userEntity.getBirthday() != null ? userEntity.getBirthday().getTime() : null);
        // 姓名
        infoVO.setUserName(userEntity.getRealName());
        //组织
        OrganizeEntity organizeEntity = organizeApi.getInfoById(userInfo.getOrganizeId());
        String organizeName = null;
        String departmentId = null;
        String departmentName = null;
        String organizeId = null;
        if (organizeEntity != null) {

            if (PermissionConst.DEPARTMENT.equals(organizeEntity.getCategory())) {
//                organizeName = organizeEntity.getFullName();
//                organizeId = organizeEntity.getId();
                OrganizeEntity parentOrganize = organizeApi.getParentOrgByIds(organizeEntity.getOrganizeIdTree());
                if(Objects.nonNull(parentOrganize)&&StringUtil.isNotEmpty( parentOrganize.getId())) {
                    organizeName = parentOrganize.getFullName();
                    organizeId = parentOrganize.getId();
                }
                departmentName = organizeEntity.getFullName();
                departmentId = organizeEntity.getId();
            }else  if (PermissionConst.COMPANY.equals(organizeEntity.getCategory())) {
                organizeName = organizeEntity.getFullName();
                organizeId = organizeEntity.getId();
            }
        }

        infoVO.setOrganizeName(organizeName);
        infoVO.setOrganizeId( organizeId);
        // 部门id
        infoVO.setDepartmentId(departmentId);
        // 部门名称
        infoVO.setDepartmentName(departmentName );
        // 租户信息
        if (!ObjectUtils.isEmpty(userInfo.getTenantId())) {
            infoVO.setTenantId(userInfo.getTenantId());
        }
        if (!ObjectUtils.isEmpty(userInfo.getTenantName())) {
            infoVO.setTenantName(userInfo.getTenantName());
        }
        if (!ObjectUtils.isEmpty(userInfo.getTenantCode())) {
            infoVO.setTenantCode(userInfo.getTenantCode());
        }
        return infoVO;
    }

    /**
     * 得到系统模型
     *
     * @param userEntity
     */
    private void getSystemVO(UserInfo userInfo, UserEntity userEntity, List<UserSystemVO> systemIds) throws Exception {
        List<String> roleIds = userInfo.getRoleIds();
        List<SystemBaeModel> systemList = new ArrayList<>(16);
        if (!userInfo.getIsAdministrator()) { //租户-根据角色权限
            if (roleIds != null && roleIds.size() > 0) {
                systemList = authorizeApi.findSystem(roleIds);
            }
        } else { //系统管理员-根据系统是否禁用
            List<SystemEntity> systemLists = systemApi.getList(null, false); //filterEnableMark false查所有 true查启用
            systemList = JsonUtil.getJsonToList(systemLists, SystemBaeModel.class);
        }
        //没有主系统加上主系统信息
        SystemEntity entity = systemApi.getInfoById(userInfo.getSystemId());
        if (ObjectUtils.isEmpty(entity.getEnabledMark()) || entity.getEnabledMark().equals(1)) { //登录系统未被禁用
            if (entity != null) {
                SystemBaeModel jsonToBean = JsonUtil.getJsonToBean(entity, SystemBaeModel.class);
                SystemBaeModel systemBaeModel = systemList.stream().filter(t -> t.getId().equals(jsonToBean.getId())).findFirst().orElse(null);
                if (systemBaeModel == null) {
                    systemList.add(jsonToBean);
                }
            }
        }
        List<String> collect = systemList.stream().map(SystemBaeModel::getId).collect(Collectors.toList());
        if (collect.size() > 0) {
            List<SystemEntity> sysEntityList = systemApi.getListByIds(collect);
            String systemId = userEntity.getSystemId();
            if (!ObjectUtils.isEmpty(entity.getEnabledMark()) && entity.getEnabledMark().equals(0)) { //登录系统已被禁用
                systemId = systemList.get(0).getId();
            }
            //主系统被禁用，切换成其他系统
           /* boolean changeSysId = false;
            boolean changeTenantId = true;
            String secSysId = "";
            for(SystemEntity item: sysEntityList){
                if(!item.getId().equals(systemId) && ObjectUtils.isEmpty(secSysId) && item.getEnabledMark().equals(1)){
                    secSysId = item.getId(); //主系统被禁用时用子系统
                }
                if(item.getId().equals(systemId) && item.getEnabledMark().equals(0)){
                    changeSysId = true; //系统是否禁用-通用
                }
                if(item.getId().equals(systemId)){
                    changeTenantId = false; //权限是否禁用-仅租户用
                }
            }
            if (!userInfo.getIsAdministrator()) { //租户要验证系统和权限
                if(changeTenantId || changeSysId){
                    if(secSysId.equals("") && sysEntityList.size()>0){ //有权限但系统被禁用
                        systemId = sysEntityList.get(0).getId();
                    }else{
                        systemId = secSysId;
                    }
                }
            }else{ //系统管理员只需要验证系统
                if(changeSysId && !secSysId.equals("")){
                    systemId = secSysId;
                }
            }*/
            String finalSystemId = systemId;
            sysEntityList.forEach(t -> {
                UserSystemVO userSystemVO = new UserSystemVO();
                userSystemVO.setId(t.getId());
                userSystemVO.setName(t.getFullName());
                userSystemVO.setIcon(t.getIcon());
                userSystemVO.setEnabledMark(t.getEnabledMark());
                if (ObjectUtils.isEmpty(finalSystemId)) {
                    SystemEntity mainSystem = systemApi.getMainSystem();
                    if (mainSystem.getId().equals(t.getId())) {
                        userSystemVO.setCurrentSystem(true);
                        userInfo.setSystemId(mainSystem.getId());
                    }
                } else if (t.getId().equals(finalSystemId)) {
                    userSystemVO.setCurrentSystem(true);
                    userInfo.setSystemId(t.getId());
                }
                systemIds.add(userSystemVO);
            });
            if (!ObjectUtils.isEmpty(entity.getEnabledMark()) && entity.getEnabledMark().equals(0)) { //登录系统已被禁用
                String userId = UserProvider.getLoginUserId();
                UserEntity updateUser = new UserEntity();
                updateUser.setId(userId);
                updateUser.setSystemId(finalSystemId);
                userService.updateById(updateUser);
            }
        }
    }

    /**
     * 递归找他的上级
     */
    public void getOrganizeName(List<OrganizeEntity> OrganizeList, String organizeId) throws Exception {
        List<OrganizeEntity> OrganizeList2 = OrganizeList.stream().filter(t -> organizeId.equals(t.getId())).collect(Collectors.toList());
        if (OrganizeList2.size() > 0) {
            for (OrganizeEntity organizeEntity : OrganizeList2) {
                if (organizeEntity.getParentId().equals("-1")) {
                    //父级为-1时候退出
                    throw new Exception(JSON.toJSONString(organizeEntity));
                }
            }
            for (OrganizeEntity orgSub : OrganizeList2) {
                getOrganizeName(OrganizeList, orgSub.getParentId());
            }
        }
    }

    public UserEntity checkUser(UserEntity userEntity, UserInfo userInfo, BaseSystemInfo sysConfigInfo) throws LoginException {
        if (userEntity == null) {
            throw new LoginException(MsgCode.LOG003.get());
        }
        //判断是否组织、岗位、角色、部门主管是否为空，为空则抛出异常
        //判断是否为管理员，是否为Admin(Admin为最高账号，不受限制)
        if (!"admin".equals(userEntity.getAccount()) || userEntity.getIsAdministrator() != 1) {
            //组织id为空则直接抛出异常
            if (StringUtil.isEmpty(userEntity.getOrganizeId())) {
                throw new LoginException(MsgCode.LOG004.get());
            }
            // 岗位id为空则直接抛出异常
//            if (StringUtil.isEmpty(userEntity.getPositionId())) {
//                throw new LoginException("账号异常，请联系管理员修改所属岗位信息");
//            }
//            //角色id为空则直接抛出异常
//            if (StringUtil.isEmpty(userEntity.getRoleId())) {
//                throw new LoginException("账号异常，请联系管理员修改角色信息");
//            }
//            //主管id为空则直接抛出异常
//            if (StringUtil.isEmpty(userEntity.getManagerId())) {
//                throw new LoginException("账号异常，请联系管理员修改主管信息");
//            }
        }
        if (userEntity.getIsAdministrator() == 0) {
            if (userEntity.getEnabledMark() == null) {
                throw new LoginException(MsgCode.LOG005.get());
            }
            if (userEntity.getEnabledMark() == 0) {
                throw new LoginException(MsgCode.LOG006.get());
            }
        }
        if (userEntity.getDeleteMark() != null && userEntity.getDeleteMark() == 1) {
            throw new LoginException(MsgCode.LOG007.get());
        }

        //安全验证
        String ipAddr = IpUtil.getIpAddr();
        userInfo.setLoginIpAddress(IpUtil.getIpAddr());
        // 判断白名单
        if (!"admin".equals(userEntity.getAccount()) && "1".equals(sysConfigInfo.getWhitelistSwitch())) {
            List<String> ipList = Arrays.asList(sysConfigInfo.getWhitelistIp().split(","));
            if (!ipList.contains(ipAddr)) {
                throw new LoginException(MsgCode.LOG010.get());
            }
        }
        //判断用户所属的角色是否被禁用
        if (userEntity.getIsAdministrator() != 1) {
            if (userEntity.getIsAdministrator() == 0) {
                List<RoleEntity> userAllRole = roleApi.getListByUserId(new RoleInfoModel(userEntity.getId(), userInfo.getTenantId(), userInfo.getTenantDbConnectionString(), userInfo.isAssignDataSource()));
                boolean permissionFlag = false;
                for (RoleEntity role : userAllRole) {
                    if (role != null && role.getEnabledMark() != null && role.getEnabledMark() != 0) {
                        permissionFlag = true;
                        break;
                    }
                }
                if (!permissionFlag) {
                    throw new LoginException(MsgCode.LOG011.get());
                }
            } else {
                throw new LoginException(MsgCode.LOG011.get());
            }
        }
        // 判断当前账号是否被锁定
        Integer lockMark = userEntity.getEnabledMark();
        if (Objects.nonNull(lockMark) && lockMark == 2) {
            // 获取解锁时间
            Date unlockTime = userEntity.getUnlockTime();
            // 账号锁定
            if (sysConfigInfo.getLockType() == 1 || Objects.isNull(unlockTime)) {
                throw new LoginException(MsgCode.LOG012.get());
            }
            // 延迟登陆锁定
            long millis = System.currentTimeMillis();
            // 系统设置的错误次数
            int passwordErrorsNumber = sysConfigInfo.getPasswordErrorsNumber() != null ? sysConfigInfo.getPasswordErrorsNumber() : 0;
            // 用户登录错误次数
            int logErrorCount = userEntity.getLogErrorCount() != null ? userEntity.getLogErrorCount() : 0;
            if (unlockTime.getTime() > millis) {
                // 转成分钟
                int time = (int) ((unlockTime.getTime() - millis) / (1000 * 60));
                throw new LoginException(MsgCode.LOG013.get().replace("{time}", Integer.toString(time + 1)));
            } else if (unlockTime.getTime() < millis && logErrorCount >= passwordErrorsNumber) {
                // 已经接触错误时间锁定的话就重置错误次数
                userEntity.setLogErrorCount(0);
                userEntity.setEnabledMark(1);
                userApi.updateById(new UserUpdateModel(userEntity, userInfo.getTenantId(), userInfo.getTenantDbConnectionString(), userInfo.isAssignDataSource()));
            }
        }
        return userEntity;
    }

    /**
     * 获取用户登陆信息
     *
     * @return
     */
    @SneakyThrows
    public PcUserVO getCurrentUser(String type, String appId, String appSecret) {
        //多租户平台类型
        String platformType = configValueUtil.getPlatformType();
        UserInfo userInfo = userProvider.get();
        UserEntity info = userApi.getInfoById(userInfo.getUserId());
        UserCommonInfoVO infoVO = this.data(userInfo, info);
        Object obj = redisUtil.getString(userInfo.getId());
        JSONObject jsonObject = JSONObject.parseObject(obj.toString());
        String clientId = Optional.ofNullable(appId).orElse(jsonObject.getString("clientId"));
        String clientSecret = Optional.ofNullable(appSecret).orElse(jsonObject.getString("clientSecret"));
        AuthorizeVO authorizeModel = authorizeApi.getAuthorizeBySystem(false,clientId,clientSecret);
        BaseSystemInfo sysInfo = sysconfigApi.getSysConfigInfo();
        sysInfo.setPlatformType(platformType);
        // 获取菜单权限
        List<ModuleModel> moduleList = authorizeModel.getModuleList();

        String systemMainId = userInfo.getSystemId();

        String url = "";
        InterfaceOauthEntity interfaceOauth = null;
        if (StringUtil.isNotEmpty(clientId) && StringUtil.isNotEmpty(clientSecret)) {
            List<InterfaceOauthEntity> interfaceOauthEntities = sysconfigApi.getListByIds();
            Optional<InterfaceOauthEntity> interfaceOauthFirst = interfaceOauthEntities.stream()
                    .filter(v -> v.getAppId().equals(clientId) && v.getAppSecret().equals(clientSecret))
                    .findFirst();
            if (!interfaceOauthFirst.isPresent()) {
                throw new Exception("系统认证失败！");
            }
            interfaceOauth = interfaceOauthFirst.get();
            if (!ObjectUtils.isEmpty(interfaceOauth)) {
                QueryWrapper<SystemEntity> sysQueryWrapper = new QueryWrapper<>();
                sysQueryWrapper.lambda().eq(SystemEntity::getInterfaceoauthId, interfaceOauth.getId());
                sysQueryWrapper.lambda().eq(SystemEntity::getTenantId, userInfo.getTenantId());
                SystemEntity systemEntity = systemService.getBaseMapper().selectOne(sysQueryWrapper);
                if (!ObjectUtils.isEmpty(systemEntity)) {
                    systemMainId = systemEntity.getId();
                }
            }
        }
        // 过滤system
        String finalSystemMainId = systemMainId;

//        moduleList = moduleList.stream()
//                .filter(t -> t.getSystemId() != null && t.getSystemId().equals(finalSystemMainId))
//                .collect(Collectors.toList());
        // 判断是否为Web
        List<ModuleModel> menuList = moduleList.stream()
                .filter(t -> t.getSystemId() != null && t.getSystemId().equals(finalSystemMainId))
                .filter(t -> type.equals(t.getCategory()))
                .sorted(Comparator.comparing(ModuleModel::getSortCode)).collect(Collectors.toList());
        // 判断是否有权限
        if (menuList.size() == 0) {
            // 得到系统列表
            List<SystemBaeModel> systemBaeModels = authorizeApi.systemListByRoleIds(userInfo.getRoleIds());
            List<SystemEntity> mainSystemList =
                    systemApi.getMainSys(systemBaeModels.stream().map(SystemBaeModel::getId).collect(Collectors.toList()));
            List<ModuleModel> moduleModels = authorizeModel.getModuleList();
            Map<String, List<ModuleModel>> moduleModelMap = new HashMap<>();
            for(ModuleModel moduleModel : moduleModels) {
                if(type.equals(moduleModel.getCategory())) {
                    if (moduleModelMap.containsKey(moduleModel.getSystemId())) {
                        moduleModelMap.get(moduleModel.getSystemId()).add(moduleModel);
                    } else {
                        List<ModuleModel> moduleModelList = new ArrayList<>();
                        moduleModelList.add(moduleModel);
                        moduleModelMap.put(moduleModel.getSystemId(), moduleModelList);
                    }
                }
            }
            if (mainSystemList.size() > 0) {
                // 有主系统，取主系统
                for (SystemEntity systemEntity : mainSystemList) {
                    //menuList = authorizeModel.getModuleList().stream().filter(t -> systemEntity.getId().equals(t.getSystemId()) && type.equals(t.getCategory())).collect(Collectors.toList());
                    menuList = moduleModelMap.getOrDefault(systemEntity.getId(), new ArrayList<>());
                    if (menuList.size() > 0) {
                        break;
                    }
                }
            }
            if (menuList.size() == 0) {
                // 没有主系统随机取一个
                for (SystemBaeModel systemBaeModel : systemBaeModels) {
//                    menuList = authorizeModel.getModuleList().stream().filter(t -> t.getSystemId().equals(systemBaeModel.getId()) && type.equals(t.getCategory())).collect(Collectors.toList());
                    menuList = moduleModelMap.getOrDefault(systemBaeModel.getId(), new ArrayList<>());
                    if (menuList.size() > 0) {
                        break;
                    }
                }
            }
        }
        // 菜单id不为空则更改默认系统id
        if (menuList.size() > 0) {
            String systemId = menuList.get(0) != null ? menuList.get(0).getSystemId() : "";
            UserEntity userEntity = userApi.getInfoById(userInfo.getUserId());
            if (userEntity != null) {
                userEntity.setSystemId(systemId);
                userApi.updateUserById(userEntity);
                userInfo.setSystemId(systemId);

                // 设置系统模型
                List<UserSystemVO> systemIds = new ArrayList<>(16);
                getSystemVO(userInfo, userEntity, systemIds);
                infoVO.setSystemIds(systemIds);
            }
        }
        if (StringUtil.isNotEmpty(userInfo.getId())) {
            UserProvider.setLoginUser(userInfo);
            UserProvider.setLocalLoginUser(userInfo);
        }

        //返回前台tree的list
        List<UserMenuModel> menu = JsonUtil.getJsonToList(menuList, UserMenuModel.class);
        List<SumTree<UserMenuModel>> menus = TreeDotUtils.convertListToTreeDot(menu, "-1");
        //返回前台tree的list
        List<MenuTreeVO> list = JsonUtil.getJsonToList(menus, MenuTreeVO.class);
        //岗位
        List<String> posiList = Arrays.asList(userInfo.getPositionIds());
        List<PositionEntity> positionList = positionApi.getPositionName(posiList);
        List<UserPositionVO> positionVO = new ArrayList<>();
        for (PositionEntity positionEntity : positionList) {
            UserPositionVO userPositionVO = new UserPositionVO();
            userPositionVO.setName(positionEntity.getFullName());
            userPositionVO.setId(positionEntity.getId());
            positionVO.add(userPositionVO);
        }

        //初始化接口权限
        if (configValueUtil.isEnablePreAuth()) {
            initSecurityAuthorities(authorizeModel, userInfo, sysInfo);
        }
        //门户
//        UserEntity info = userApi.getInfoById(userInfo.getUserId()); yecongzhou 2025/3/6 11:15 修改
        if (info != null) {
            if (StringUtil.isEmpty(info.getPortalId())) {
                List<PortalSelectModel> portalList = portalApi.getList("1");
                if (portalList.size() > 0) {
                    infoVO.setPortalId(portalList.get(0).getId());
                }
            } else {
                infoVO.setPortalId(info.getPortalId());
            }

            PositionEntity positionEntity = positionApi.queryInfoById(info.getPositionId());
            infoVO.setPositionId(positionEntity != null ? positionEntity.getId() : "");
            infoVO.setPositionName(positionEntity != null ? positionEntity.getFullName() : "");


            // 获取签名信息
            SignEntity signEntity = signService.getDefaultByUserId(info.getId());
            infoVO.setSignImg(signEntity != null ? signEntity.getSignImg() : "");
        }
        infoVO.setPositionIds(positionVO);
        SystemInfo jsonToBean = JsonUtil.getJsonToBean(sysInfo, SystemInfo.class);

        // 构建菜单树
        List<AllMenuSelectVO> menuSelectVOS = buildModule(authorizeModel.getSystemList(), authorizeModel.getModuleList(), type);
        Map<String, List<ButtonModel>> buttonModelMap = authorizeModel.getButtonList().stream().collect(Collectors.groupingBy(ButtonModel::getModuleId));
        Map<String, List<ColumnModel>> columnModelMap = authorizeModel.getColumnList().stream().collect(Collectors.groupingBy(ColumnModel::getModuleId));
        Map<String, List<ResourceModel>> resourceModelMap = authorizeModel.getResourceList().stream().collect(Collectors.groupingBy(ResourceModel::getModuleId));;
        Map<String, List<ModuleFormModel>> moduleFormModelMap = authorizeModel.getFormsList().stream().collect(Collectors.groupingBy(ModuleFormModel::getModuleId));;
        List<PermissionModel> models = new ArrayList<>();
        if (menuSelectVOS != null && menuSelectVOS.size() > 0) {
            Queue<AllMenuSelectVO> queue = new LinkedList<>();
            queue.addAll(menuSelectVOS);
            while(!queue.isEmpty()) {
                AllMenuSelectVO allMenuSelectVO = queue.poll();
                PermissionModel model = new PermissionModel();
                model.setModelId(allMenuSelectVO.getId());
                model.setModuleName(allMenuSelectVO.getFullName());
                List<ButtonModel> buttonModels = buttonModelMap.getOrDefault(allMenuSelectVO.getId(), new ArrayList<>());
                List<ColumnModel> columnModels = columnModelMap.getOrDefault(allMenuSelectVO.getId(), new ArrayList<>());
                List<ResourceModel> resourceModels = resourceModelMap.getOrDefault(allMenuSelectVO.getId(), new ArrayList<>());
                List<ModuleFormModel> moduleFormModels = moduleFormModelMap.getOrDefault(allMenuSelectVO.getId(), new ArrayList<>());
                model.setButton(JsonUtil.getJsonToList(buttonModels, PermissionVO.class));
                model.setColumn(JsonUtil.getJsonToList(columnModels, PermissionVO.class));
                model.setResource(JsonUtil.getJsonToList(resourceModels, PermissionVO.class));
                model.setForm(JsonUtil.getJsonToList(moduleFormModels, PermissionVO.class));
                if (allMenuSelectVO.getType() != 1) {
                    models.add(model);
                }
                if (allMenuSelectVO.getChildren() != null && allMenuSelectVO.getChildren().size() > 0) {
                    queue.addAll(allMenuSelectVO.getChildren());
                }
            }
        }
        // todo code加App
        /*if ("App".equals(type)) {
            list.forEach(v -> {
                String enCode = v.getEnCode();
                if (!enCode.endsWith("App")) {
                    v.setEnCode(enCode + "App");
                }
            });
        }*/
        PcUserVO userVO = new PcUserVO(list, models, infoVO, jsonToBean, menuSelectVOS, null);
        userVO.setPermissionList(models);
        userVO.getUserInfo().setHeadIcon(UploaderUtil.uploaderImg(userInfo.getUserIcon()));
        return userVO;
    }


    public BaseSystemInfo getBaseSystemConfig() {
        return sysconfigApi.getSysConfigInfo();
    }

    @Override
    public BaseSystemInfo getBaseSystemConfig(String tenantId, String tenantDb, boolean isAssignDataSource) {
        if (tenantId != null && tenantDb != null) {
            DataSourceContextHolder.setDatasource(tenantId, tenantDb, isAssignDataSource);
        }
        return sysconfigApi.getSysInfo(tenantId, tenantDb, isAssignDataSource);

    }

    private List<AllMenuSelectVO> buildModule(List<SystemBaeModel> systemList, List<ModuleModel> moduleList, String type) {
        // 获取所有菜单树（区分Web、APP）
        moduleList = moduleList.stream().filter(t -> type.equals(t.getCategory())).collect(Collectors.toList());
        List<AllUserMenuModel> list = JsonUtil.getJsonToList(moduleList, AllUserMenuModel.class);
        list.forEach(t -> {
            if ("-1".equals(t.getParentId())) {
                t.setParentId(t.getSystemId());
            }
        });
        List<AllUserMenuModel> jsonToList = JsonUtil.getJsonToList(systemList, AllUserMenuModel.class);
        jsonToList.forEach(t -> {
            t.setType(0);
            t.setParentId("-1");
        });
        jsonToList = jsonToList.stream().sorted(Comparator.comparing(AllUserMenuModel::getSortCode, Comparator.nullsFirst(Long::compareTo))).collect(Collectors.toList());
        list.addAll(jsonToList);
        List<SumTree<AllUserMenuModel>> menuList = TreeDotUtils.convertListToTreeDotFilter(list);
        List<AllMenuSelectVO> menuvo = JsonUtil.getJsonToList(menuList, AllMenuSelectVO.class);
        return menuvo;
    }

    /**
     * 初始化接口鉴权用的账号权限
     * 本接口插入权限缓存， SaInterfaceImpl中框架鉴权时动态调用获取权限列表
     *
     * @param authorizeModel
     * @param userInfo
     */
    private void initSecurityAuthorities(AuthorizeVO authorizeModel, UserInfo userInfo, BaseSystemInfo systemInfo) {
        //接口权限
        Set<String> authorityList = new HashSet<>();
        Map<String, ModuleModel> moduleModelMap = authorizeModel.getModuleList().stream().filter(m -> {
            //添加菜单权限
            authorityList.add(m.getEnCode());
            return true;
        }).collect(Collectors.toMap(m -> m.getId(), m -> m));
        for (ModuleModel moduleModel : authorizeModel.getModuleList()) {
            String permissionKey = moduleModel.getEnCode();
            authorityList.add(permissionKey);
        }

        authorizeModel.getButtonList().stream().forEach(t -> {
            ModuleModel m = moduleModelMap.get(t.getModuleId());
            if (m != null) {
                authorityList.add(m.getEnCode() + "::" + t.getEnCode());
            }
        });
        authorizeModel.getColumnList().stream().forEach(t -> {
            ModuleModel m = moduleModelMap.get(t.getModuleId());
            if (m != null) {
                authorityList.add(m.getEnCode() + "::" + t.getEnCode());
            }
        });
        authorizeModel.getFormsList().stream().forEach(t -> {
            ModuleModel m = moduleModelMap.get(t.getModuleId());
            if (m != null) {
                authorityList.add(m.getEnCode() + "::" + t.getEnCode());
            }
        });

        //管理员都是用同一个缓存, 普通账号使用账号名,
        //权限列表：authorize_:租户_authorize_authorize_(admin|账号)
        //角色列表：authorize_:租户_authorize_role_(admin|账号)
        String authorityKey = CacheKeyUtil.USERAUTHORIZE + ":" + cacheKeyUtil.getUserAuthorize() + "authority_" + (userInfo.getIsAdministrator() ? "admin" : userInfo.getUserAccount());
        String account = userInfo.getIsAdministrator() ? PermissionInterfaceImpl.ADMIN_KEY : userInfo.getUserId();
        PermissionInterfaceImpl.setAuthorityList(account, authorityList, systemInfo);
        if (userInfo.getRoleIds() != null && !userInfo.getRoleIds().isEmpty() || userInfo.getIsAdministrator()) {
            String rolesKey = CacheKeyUtil.USERAUTHORIZE + ":" + cacheKeyUtil.getUserAuthorize() + "role_" + (userInfo.getIsAdministrator() ? "admin" : userInfo.getUserAccount());
            List<RoleEntity> roles;
            if (userInfo.getIsAdministrator()) {
                roles = roleApi.getListAll();
            } else {
                roles = roleApi.getListByIds(userInfo.getRoleIds());
            }
            Set<String> roleAuthorityList = roles.stream().filter(r -> r.getEnabledMark().equals(1)).map(r -> "ROLE_" + r.getEnCode()).collect(Collectors.toSet());
            PermissionInterfaceImpl.setRoleList(account, roleAuthorityList, systemInfo);
        }
    }

    /**
     * 获取下属机构
     *
     * @param data
     * @param organizeId
     * @param isAdmin
     * @return
     */
    private String[] getSubOrganizeIds(List<OrganizeEntity> data, String organizeId, boolean isAdmin) {
        if (!isAdmin) {
            data = JsonUtil.getJsonToList(ListToTreeUtil.treeWhere(organizeId, data), OrganizeEntity.class);
        }
        List<String> list = data.stream().map(t -> t.getId()).collect(Collectors.toList());
        return list.toArray(new String[list.size()]);
    }

    /**
     * 赋值
     *
     * @param userInfo
     * @param userId
     * @param isAdmin
     */
    private void userInfo(UserInfo userInfo, String userId, boolean isAdmin, UserEntity userEntity) {
        // 得到用户和组织的关系
        List<UserRelationEntity> data = userRelationApi.getList(userId, PermissionConst.ORGANIZE);
        // 组织id
        String organizeId = "";
        String departmentId = "";
        List<String> roleIds = new ArrayList<>();
        // 判断当前组织是否有权限
        if (!organizeRelationApi.checkBasePermission(userEntity.getId(), userEntity.getOrganizeId())) {
            if (data.size() > 0) {
                // 得到组织id
                organizeId = organizeRelationApi.autoGetMajorOrganizeId(new AutoGetMajorOrgIdModel(userId, data.stream().map(UserRelationEntity::getObjectId).collect(Collectors.toList()), userEntity.getOrganizeId()));
            }
        } else {
            // 如果有权限
            organizeId = userEntity.getOrganizeId();
            if (isAdmin) {
                roleIds = data.stream().map(t -> t.getObjectId()).collect(Collectors.toList());
            }
        }
        // 获取用户的角色
        List<UserRelationEntity> listByObjectId = userRelationApi.getList(userInfo.getUserId(), PermissionConst.ROLE);
        // 判断哪个角色是当前组织下的
        List<String> collect = listByObjectId.stream().map(UserRelationEntity::getObjectId).collect(Collectors.toList());
        Map<String, RoleEntity> roleEntityMap = new HashMap<>();
        List<RoleEntity> roleEntities = roleApi.getListByIds(collect);
        if(roleEntities.size() > 0) {
            for (RoleEntity roleEntity : roleEntities) {
                roleEntityMap.put(roleEntity.getId(), roleEntity);
            }
        }
        Map<String, Boolean> roleExistMap = new HashMap<>();
        List<OrganizeRelationEntity> relationEntities = organizeRelationApi.getOrganizeRelationListByRoleIdsInAndOrganizeId(collect, organizeId);
        for(OrganizeRelationEntity relationEntity : relationEntities) {
            roleExistMap.put(relationEntity.getObjectId(), true);
        }
        // 如果有全局的角色则先赋值给权限集合
        for (String roleId : collect) {
            // 得到角色
//            RoleEntity info = roleApi.getInfoById(roleIds);
            RoleEntity info = roleEntityMap.getOrDefault(roleId, new RoleEntity());
            if (info != null && "1".equals(String.valueOf(info.getGlobalMark()))) {
                roleIds.add(info.getId());
                continue;
            }
            // 判断哪些角色是当前组织的
//            Boolean exist = organizeRelationApi.existByRoleIdAndOrgId(roleId, organizeId);
            Boolean exist = roleExistMap.getOrDefault(roleId, false);
            if (exist) {
                roleIds.add(roleId);
            }
        }
        // 赋值岗位
        Set<String> id = new LinkedHashSet<>();
        List<String> positionList = getPositions(data);
        id.addAll(positionList);
//        List<String> positionList = data.stream().filter(m -> "Position".equals(m.getObjectType())).map(t -> t.getObjectId()).collect(Collectors.toList());
//        String[] position = StringUtil.isNotEmpty(userEntity.getPositionId()) ? userEntity.getPositionId().split(",") : new String[]{};
//        Set<String> id = new LinkedHashSet<>();
//        List<String> positions = positionList.stream().filter(t -> Arrays.asList(position).contains(t)).collect(Collectors.toList());
//        id.addAll(positions);
//        id.addAll(positionList);
        String[] positionId = id.toArray(new String[id.size()]);
        userInfo.setOrganizeId(organizeId);
        userInfo.setDepartmentId(departmentId);
        userInfo.setRoleIds(roleIds);
        userInfo.setPositionIds(positionId);
        // 处理userInfo
        userInfo.setSystemId(userEntity.getSystemId());
        // 修改用户信息
        userEntity.setOrganizeId(organizeId);
        userEntity.setPositionId(organizeRelationApi.autoGetMajorPositionId(userId, organizeId, userEntity.getPositionId()));
        userApi.updateById(new UserUpdateModel(userEntity, userInfo.getTenantId(), userInfo.getTenantDbConnectionString(), userInfo.isAssignDataSource()));
    }

    // 赋值岗位
    private List<String> getPositions(List<UserRelationEntity> data) {
        List<String> positions = new ArrayList<>();
        if(data.size() > 0) {
            data.forEach(x -> {
                if("Position".equals(x.getObjectType())) {
                    String positionId = x.getObjectId();
                    positions.add(positionId);
                }
            });
        }
        return positions;
    }

    /**
     * 登录信息
     *
     * @param userInfo   回话信息
     * @param systemInfo 系统信息
     * @return
     */
    private Map<String, Object> genUserInfo(UserInfo userInfo, BaseSystemInfo systemInfo) {
        Map<String, Object> dictionary = new HashMap<>(16);
        dictionary.put("userId", userInfo.getUserId());
        dictionary.put("userAccount", userInfo.getUserAccount());
        dictionary.put("userName", userInfo.getUserName());
        dictionary.put("icon", userInfo.getUserIcon());
        dictionary.put("portalId", userInfo.getPortalId());
        dictionary.put("gender", userInfo.getUserGender());
        dictionary.put("organizeId", userInfo.getOrganizeId());
        dictionary.put("prevLogin", systemInfo.getLastLoginTimeSwitch() == 1 ? 1 : 0);
        dictionary.put("prevLoginTime", userInfo.getPrevLoginTime());
        dictionary.put("prevLoginIPAddress", userInfo.getPrevLoginIpAddress());
        dictionary.put("prevLoginIPAddressName", userInfo.getPrevLoginIpAddressName());
        dictionary.put("serviceDirectory", configValueUtil.getServiceDirectoryPath());
        dictionary.put("webDirectory", configValueUtil.getCodeAreasName());
        dictionary.put("isAdministrator", userInfo.getIsAdministrator());
        return dictionary;
    }

}
