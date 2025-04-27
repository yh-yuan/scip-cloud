package scip.base.controller;


import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.beanutils.PropertyUtils;
import org.apache.commons.collections4.map.HashedMap;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import scip.base.ActionResult;
import scip.base.UserInfo;
import scip.base.controller.util.PooledHttpClientUtils;
import scip.base.entity.LogEntity;
import scip.base.model.logmodel.ErrorLogVO;
import scip.base.model.logmodel.HandleLogVO;
import scip.base.model.logmodel.LogCrFrom;
import scip.base.model.logmodel.LogDelForm;
import scip.base.model.logmodel.LoginLogVO;
import scip.base.model.logmodel.PaginationLogModel;
import scip.base.model.logmodel.RequestLogVO;
import scip.base.service.LogService;
import scip.base.vo.PaginationVO;
import scip.config.ConfigValueUtil;
import scip.constant.MsgCode;
import scip.database.exception.EmsCustomizeException;
import scip.database.exception.EmsStatusCodeEnum;
import scip.permission.model.user.UserLogForm;
import scip.util.JsonUtil;
import scip.util.NoDataSourceBind;
import scip.util.StringUtil;
import scip.util.UserProvider;
import scip.util.data.DataSourceContextHolder;

import javax.servlet.http.HttpServletRequest;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 系统日志
 *
 * @author scip
 * @version V1.0.0
 * @copyright scip
 */
@Api(tags = "系统日志", value = "Log")
@RestController
@RequestMapping("/Log")
@Slf4j
public class LogController {

    @Value("${config.LogServiceUrl}")
    private String LOG_SERVICE_URL;

    @Autowired
    private LogService logService;
    @Autowired
    private ConfigValueUtil configValueUtil;
    @Autowired
    private UserProvider userProvider;

    /**
     * 获取系统日志信息
     *
     * @param category 主键值分类 1：登录日志，2.访问日志，3.操作日志，4.异常日志，5.请求日志
     * @return
     */
    @ApiOperation("获取系统日志列表")
    @GetMapping("/{category}")
    public ActionResult getInfoList(@PathVariable("category") String category, PaginationLogModel paginationTime) {
        if (StringUtil.isEmpty(category) || !StringUtil.isNumeric(category)) {
            return ActionResult.fail("获取失败");
        }
        List<LogEntity> list = logService.getList(Integer.parseInt(category), paginationTime);
        PaginationVO paginationVO = JsonUtil.getJsonToBean(paginationTime, PaginationVO.class);
        int i = Integer.parseInt(category);
        switch (i) {
            case 1:
                List<LoginLogVO> loginLogVOList = JsonUtil.getJsonToList(list, LoginLogVO.class);
                return ActionResult.page(loginLogVOList, paginationVO);
            case 3:
                List<HandleLogVO> handleLogVOList = JsonUtil.getJsonToList(list, HandleLogVO.class);
                for (int j = 0; j < handleLogVOList.size(); j++) {
                    handleLogVOList.get(j).setJson(list.get(j).getJsons());
                }
                return ActionResult.page(handleLogVOList, paginationVO);
            case 4:
                List<ErrorLogVO> errorLogVOList = JsonUtil.getJsonToList(list, ErrorLogVO.class);
                for (int j = 0; j < errorLogVOList.size(); j++) {
                    errorLogVOList.get(j).setJson(list.get(j).getJsons());
                }
                return ActionResult.page(errorLogVOList, paginationVO);
            case 5:
                List<RequestLogVO> requestLogVOList = JsonUtil.getJsonToList(list, RequestLogVO.class);
                return ActionResult.page(requestLogVOList, paginationVO);
            default:
                return ActionResult.fail("获取失败");
        }
    }

    /**
     * 获取系统日志信息
     *
     * @param category 主键值分类 1：登录日志，2.访问日志，3.操作日志，4.异常日志，5.请求日志
     * @return
     */
    @ApiOperation("获取系统日志列表")
    @GetMapping("/v2/{category}")
    public ActionResult getInfoListv2(@PathVariable("category") String category, PaginationLogModel paginationTime) {
        if (StringUtil.isEmpty(category) || !StringUtil.isNumeric(category)) {
            return ActionResult.fail("获取失败");
        }
        UserInfo userInfo = userProvider.get();
        Map<String, Object> params;
        try {
            params = PropertyUtils.describe(paginationTime);
            // 移除class属性
            params.remove("class");
        } catch (Exception e) {
            throw new EmsCustomizeException(EmsStatusCodeEnum.USER_REQUEST_PARAMETER_ERROR,
                    EmsStatusCodeEnum.USER_REQUEST_PARAMETER_ERROR.getDescription());
        }
        //用户Id
        String userId = userInfo.getUserId() != null ? userInfo.getUserId() : null;
        String userAccount = userInfo.getUserAccount() != null ? userInfo.getUserAccount() : null;
        String tenantId = userInfo.getTenantId();
        // 如果是管理员，可以查看所有用户
        if (!userInfo.getIsAdministrator()) {
            if (!StringUtils.isEmpty(userId)) {
                params.put("userId", userId);
            } else if (!StringUtils.isEmpty(userAccount)) {
                params.put("userAccount", userAccount);
            }
        }
        if (!StringUtils.isEmpty(tenantId)) {
            params.put("tenantId", tenantId);
        }
        String result = PooledHttpClientUtils.doGet(LOG_SERVICE_URL + category, new HashMap<>(), params);
        JSONObject response = JSONObject.parseObject(result);
        if (response != null) {
//            parseResponseAndSortByTime(response);
            JSONObject data = response.getJSONObject("data");
            JSONArray list = data.getJSONArray("list");
            JSONObject pagination = data.getJSONObject("pagination");
            int i = Integer.parseInt(category);
            PaginationVO paginationVO = JsonUtil.getJsonToBean(pagination, PaginationVO.class);

            switch (i) {
                case 1:
                    List<LoginLogVO> loginLogVOList = JsonUtil.getJsonToList(list, LoginLogVO.class);
                    truncateUserNames(loginLogVOList);
                    return ActionResult.page(loginLogVOList, paginationVO);
                case 3:
                    List<HandleLogVO> handleLogVOList = JsonUtil.getJsonToList(list, HandleLogVO.class);
                    truncateUserNames(handleLogVOList);
//                    for (int j = 0; j < handleLogVOList.size(); j++) {
//                        handleLogVOList.get(j).setJson(list.get(j).getJsons());
//                    }
                    return ActionResult.page(handleLogVOList, paginationVO);
                case 4:
                    List<ErrorLogVO> errorLogVOList = JsonUtil.getJsonToList(list, ErrorLogVO.class);
                    truncateUserNames(errorLogVOList);
//                    for (int j = 0; j < errorLogVOList.size(); j++) {
//                        errorLogVOList.get(j).setJson(list.get(j).getJsons());
//                    }
                    return ActionResult.page(errorLogVOList, paginationVO);
                case 5:
                    List<RequestLogVO> requestLogVOList = JsonUtil.getJsonToList(list, RequestLogVO.class);
                    truncateUserNames(requestLogVOList);
                    return ActionResult.page(requestLogVOList, paginationVO);
                default:
                    return ActionResult.fail("获取失败");
            }
        } else {
            return ActionResult.success();
        }
    }

    private  void truncateUserNames(List<?> list) {
        for (Object obj : list) {
            try {
                // 获取getUserName方法
                Method getMethod = obj.getClass().getMethod("getUserName");
                String original = (String) getMethod.invoke(obj);

                // 截取逻辑
                String truncated = original != null && original.contains("/")
                        ? original.split("/")[0]
                        : original;

                // 获取setUserName方法
                Method setMethod = obj.getClass().getMethod("setUserName", String.class);
                setMethod.invoke(obj, truncated);

            } catch (NoSuchMethodException | IllegalAccessException |
                    InvocationTargetException e) {
            }
        }
    }
    private void parseResponseAndSortByTime(JSONObject response) {
        // 获取"data"对象
        JSONObject data = response.getJSONObject("data");
        if (!ObjectUtils.isEmpty(data)) {
            // 获取"data"下的"list"数组
            JSONArray jsonArray = data.getJSONArray("list");
            if (!ObjectUtils.isEmpty(jsonArray)) {
                List<LogEntity> itemList = JSON.parseArray(jsonArray.toJSONString(), LogEntity.class);
                //按照时间戳倒序排列
                List<LogEntity> sortedItemList = itemList.stream()
                        .filter(t -> t.getCreatorTime() != null)
                        .sorted((t1, t2) -> Long.compare(t2.getCreatorTime().getTime(), t1.getCreatorTime().getTime()))
                        .collect(Collectors.toList());
                // 将排序后的列表重新放入JSONObject中
                data.put("list", sortedItemList);
            }
        }
    }

    /**
     * 保存日志
     *
     * @param logCrFrom
     * @return
     */
    @ApiOperation("保存系统日志")
    @PostMapping
    public void create(@RequestBody LogCrFrom logCrFrom) {
        LogEntity entity = JsonUtil.getJsonToBean(logCrFrom, LogEntity.class);
        logService.create(entity);
    }

    /**
     * 批量删除系统日志
     *
     * @return
     */
    @ApiOperation("批量删除系统日志")
    @PostMapping("/Delete")
    public ActionResult delete(@RequestBody LogDelForm logDelForm) {
        boolean flag = logService.delete(logDelForm.getIds());
        if (flag == false) {
            return ActionResult.fail("删除失败，数据不存在");
        }
        return ActionResult.success("删除成功");
    }

    /**
     * 批量删除系统日志
     *
     * @return
     */
    @ApiOperation("批量删除系统日志")
    @PostMapping("/v2/Detele")
    public ActionResult deletev2(@RequestBody LogDelForm logDelForm) {
        Map<String, Object> params;
        try {
            params = PropertyUtils.describe(logDelForm);
            // 移除class属性
            params.remove("class");
        } catch (Exception e) {
            throw new EmsCustomizeException(EmsStatusCodeEnum.USER_REQUEST_PARAMETER_ERROR,
                    EmsStatusCodeEnum.USER_REQUEST_PARAMETER_ERROR.getDescription());
        }
        String result = PooledHttpClientUtils.doPost(LOG_SERVICE_URL + "batchDelete", new HashMap<>(), params);
        JSONObject response = JSONObject.parseObject(result);
        log.info(response.toJSONString());
        return JSONObject.parseObject(result, ActionResult.class);
    }

    /**
     * 一键清空操作日志
     *
     * @return
     */
    @ApiOperation("一键清空操作日志")
    @GetMapping("/{type}")
    public ActionResult deleteHandelLog(@PathVariable("type") String type) {
        logService.deleteHandleLog(type);
        return ActionResult.success(MsgCode.SU005.get());
    }

    /**
     * 一键清空操作日志
     *
     * @return
     */
    @ApiOperation("一键清空操作日志")
    @PostMapping("/v2/DeleteAll/{type}")
    public ActionResult deleteHandelLogv2(@PathVariable("type") String type) {
        Map<String, Object> params = new HashMap<>();
        String result = PooledHttpClientUtils.doGet(LOG_SERVICE_URL + "clear/" + type, new HashMap<>(), params);
        JSONObject response = JSONObject.parseObject(result);
        log.info(response.toJSONString());
        return JSONObject.parseObject(result, ActionResult.class);
    }

    /**
     * 获取菜单名
     *
     * @return
     */
    @ApiOperation("获取菜单名")
    @GetMapping("/ModuleName")
    public ActionResult<List<Map<String, String>>> moduleName() {
        List<Map<String, String>> list = new ArrayList<>(16);
        Set<String> set = logService.queryList();
        for (String moduleName : set) {
            Map<String, String> map = new HashedMap<>(1);
            map.put("moduleName", moduleName);
            list.add(map);
        }
        return ActionResult.success(list);
    }


    /**
     * 写入日志
     *
     * @param userId
     * @param userName
     * @param abstracts
     */

    @NoDataSourceBind
    @PostMapping("/writeLogAsync")
    public void writeLogAsync(HttpServletRequest request, @RequestParam(value = "dbId", required = false) String dbId, @RequestParam(value = "dbName", required = false) String dbName, @RequestParam("isAssign") boolean isAssign, @RequestParam(value = "userId", required = false) String userId, @RequestParam(value = "userName", required = false) String userName, @RequestParam("account") String account, @RequestParam(value = "abstracts", required = false) String abstracts) {
        //判断是否为多租户
        if (configValueUtil.isMultiTenancy()) {
            DataSourceContextHolder.setDatasource(dbId, dbName, isAssign);
        }
        try {
            logService.WriteLogAsync(userId, userName + "/" + account, abstracts);
        } catch (Exception e) {
            log.error(e.getMessage());
        }
    }


    @PostMapping("/getList")
    public List<LogEntity> getList(@RequestBody UserLogForm userLogForm) {
        return logService.getList(userLogForm);
    }

    @PostMapping("/getListNew")
    public ActionResult getListNew(@RequestBody UserLogForm userLogForm) {


        return ActionResult.success();

    }

}
