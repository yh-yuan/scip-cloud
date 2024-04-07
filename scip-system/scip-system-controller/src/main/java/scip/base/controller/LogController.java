package scip.base.controller;


import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import scip.base.LogApi;
import scip.config.ConfigValueUtil;
import scip.constant.MsgCode;
import scip.permission.model.user.UserLogForm;
import scip.util.JsonUtil;
import scip.util.NoDataSourceBind;
import scip.util.StringUtil;
import scip.base.ActionResult;
import scip.base.PaginationTime;
import scip.base.vo.PaginationVO;
import scip.base.model.logmodel.*;
import scip.base.entity.LogEntity;
import scip.base.service.LogService;
import scip.util.data.DataSourceContextHolder;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.map.HashedMap;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;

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
public class LogController implements LogApi{

    @Autowired
    private LogService logService;
    @Autowired
    private ConfigValueUtil configValueUtil;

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
    @DeleteMapping
    public ActionResult delete(@RequestBody LogDelForm logDelForm) {
        boolean flag = logService.delete(logDelForm.getIds());
        if (flag == false) {
            return ActionResult.fail("删除失败，数据不存在");
        }
        return ActionResult.success("删除成功");
    }

    /**
     * 一键清空操作日志
     *
     * @return
     */
    @ApiOperation("一键清空操作日志")
    @DeleteMapping("/{type}")
    public ActionResult deleteHandelLog(@PathVariable("type") String type) {
        logService.deleteHandleLog(type);
        return ActionResult.success(MsgCode.SU005.get());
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


    /**
     * 写入日志
     *
     * @param dbId
     * @param dbName
     * @param isAssign
     * @param userId
     * @param userName
     * @param account
     * @param abstracts
     */
    @Override
    public void writeLogAsync(String dbId, String dbName, boolean isAssign, String userId, String userName, String account, String abstracts) {

    }

    /**
     * 写入日志 - 带权限
     *
     * @param dbId
     * @param dbName
     * @param isAssign
     * @param userId
     * @param userName
     * @param account
     * @param abstracts
     * @param Authorization
     */
    @Override
    public void writeLogAsync(String dbId, String dbName, boolean isAssign, String userId, String userName, String account, String abstracts, String Authorization) {

    }

    /**
     * 写入请求日志
     */

    @Override
    @PostMapping("/writeLogRequest")
    public void writeLogRequest(@RequestBody LogEntity logEntity) {
        try {
            logService.save(logEntity);
        } catch (Exception e) {
            log.error(e.getMessage());
        }
    }


    @PostMapping("/getList")
    public List<LogEntity> getList(@RequestBody UserLogForm userLogForm) {
        return logService.getList(userLogForm);
    }

}
