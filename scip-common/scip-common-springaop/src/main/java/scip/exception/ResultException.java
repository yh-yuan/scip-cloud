package scip.exception;

import cn.dev33.satoken.exception.IdTokenInvalidException;
import cn.dev33.satoken.exception.NotLoginException;
import cn.dev33.satoken.exception.NotPermissionException;
import cn.dev33.satoken.exception.NotRoleException;
import com.alibaba.fastjson.JSON;
import com.fasterxml.jackson.databind.JsonMappingException;
import org.apache.camel.ProducerTemplate;
import org.springframework.http.converter.HttpMessageNotReadableException;
import scip.base.*;
import scip.base.entity.LogEntity;
import scip.config.ConfigValueUtil;
import scip.database.exception.EmsCustomizeException;
import scip.database.exception.EmsStatusCodeEnum;
import scip.database.util.NotTenantPluginHolder;
import scip.provider.system.LogProvider;
import scip.util.*;
import scip.util.data.DataSourceContextHolder;
import lombok.extern.slf4j.Slf4j;
import org.apache.dubbo.config.annotation.DubboReference;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.ObjectError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @author scip
 * @version V1.0.0
 * @copyright 上海建科
 */
@Slf4j
@RestController
@RestControllerAdvice
public class ResultException {

    @DubboReference(async = true, check = false)
    private LogProvider logProvider;
    @Autowired
    private UserProvider userProvider;
    @Autowired
    private ConfigValueUtil configValueUtil;
    @Autowired
    private ProducerTemplate producerTemplate;


    @ResponseBody
    @ExceptionHandler(value = LoginException.class)
    public ActionResult loginException(LoginException e) {
//        ActionResult result = ActionResult.fail(ActionResultCode.Fail.getCode(), "系统异常");
        ActionResult result = ActionResult.fail(ActionResultCode.Fail.getCode(), e.getMessage());
        return result;
    }

    @ResponseBody
    @ExceptionHandler(value = ImportException.class)
    public ActionResult loginException(ImportException e) {
//        ActionResult result = ActionResult.fail(ActionResultCode.Fail.getCode(), "系统异常");
        ActionResult result = ActionResult.fail(ActionResultCode.Fail.getCode(), e.getMessage());
        return result;
    }

    /**
     * 自定义异常内容返回
     *
     * @param e
     * @return
     */
    @ResponseBody
    @ExceptionHandler(value = DataException.class)
    public ActionResult dataException(DataException e) {
//        ActionResult result = ActionResult.fail(ActionResultCode.Fail.getCode(), "系统异常");
        ActionResult result = ActionResult.fail(ActionResultCode.Fail.getCode(), e.getMessage());
        return result;
    }

    /**
     * 处理HttpMessageNotReadableException异常。
     * 当请求的输入消息无法被解析时，会抛出此异常。
     *
     * @param e HttpMessageNotReadableException异常实例，包含具体的错误信息。
     * @return 返回一个ActionResult对象，其中包含了错误代码和错误信息。
     * @ResponseBody 标注表示该方法的返回值将直接序列化为HTTP响应体的内容。
     * @ExceptionHandler 标注表示该方法用于处理指定异常类型的实例。
     */
    @ResponseBody
    @ExceptionHandler(value = HttpMessageNotReadableException.class)
    public ActionResult httpMessageNotReadableException(HttpMessageNotReadableException e) {
        Throwable rootCause = getRootCause(e);
        printLog(e, "系统异常");
//        ActionResult result = ActionResult.fail(ActionResultCode.Fail.getCode(), "系统异常");
        ActionResult result = ActionResult.fail(ActionResultCode.Fail.getCode(), rootCause.getMessage());
        return result;
    }

    public static Throwable getRootCause(Throwable throwable) {
        Throwable rootCause = throwable;
        while (rootCause.getCause() != null) {
            rootCause = rootCause.getCause(); // 递归获取cause，直到为null
        }
        return rootCause; // 返回最后一个非空的异常原因
    }
///
//    @ResponseBody
//    @ExceptionHandler(value = SQLSyntaxErrorException.class)
//    public ActionResult sqlException(SQLSyntaxErrorException e) {
//        ActionResult result;
//        log.error(e.getMessage());
//        e.printStackTrace();
//        if (e.getMessage().contains("Unknown database")) {
//            printLog(e, "请求失败");
//            result = ActionResult.fail(ActionResultCode.Fail.getCode(), "请求失败");
//        } else {
//            printLog(e, "数据库异常");
//            result = ActionResult.fail(ActionResultCode.Fail.getCode(), "数据库异常");
//        }
//        return result;
//    }
//
//    @ResponseBody
//    @ExceptionHandler(value = SQLServerException.class)
//    public ActionResult sqlServerException(SQLServerException e) {
//        ActionResult result;
//        printLog(e, "系统异常");
//        if (e.getMessage().contains("将截断字符串")) {
//            printLog(e, "某个字段字符长度超过限制，请检查。");
//            result = ActionResult.fail(ActionResultCode.Fail.getCode(), "某个字段字符长度超过限制，请检查。");
//        } else {
//            log.error(e.getMessage());
//            printLog(e, "数据库异常，请检查。");
//            result = ActionResult.fail(ActionResultCode.Fail.getCode(), "数据库异常，请检查。");
//        }
//        return result;
//    }

    @ResponseBody
    @ExceptionHandler(value = MethodArgumentNotValidException.class)
    public ActionResult methodArgumentNotValidException(MethodArgumentNotValidException e) {
        Map<String, String> map = new HashMap<>(16);
        List<ObjectError> allErrors = e.getBindingResult().getAllErrors();
        for (int i = 0; i < allErrors.size(); i++) {
            String s = allErrors.get(i).getCodes()[0];
            //用分割的方法得到字段名
            String[] parts = s.split("\\.");
            String part1 = parts[parts.length - 1];
            map.put(part1, allErrors.get(i).getDefaultMessage());
        }
        String json = JSON.toJSONString(map);
        ActionResult result = ActionResult.fail(ActionResultCode.ValidateError.getCode(), json);
        printLog(e, "字段验证异常");
        return result;
    }

    @ResponseBody
    @ExceptionHandler(value = WorkFlowException.class)
    public ActionResult workFlowException(WorkFlowException e) {
        if (e.getCode() == 200) {
            List<Map<String, Object>> list = JsonUtil.getJsonToListMap(e.getMessage());
            return ActionResult.success(list);
        } else {
//            ActionResult result = ActionResult.fail(ActionResultCode.Fail.getCode(), "系统异常");
//            return  result;
            return ActionResult.fail(e.getMessage());
        }
    }

    @ResponseBody
    @ExceptionHandler(value = WxErrorException.class)
    public ActionResult wxErrorException(WxErrorException e) {
        return ActionResult.fail(e.getError().getErrorCode(), "操作过于频繁");
    }

    @ResponseBody
    @ExceptionHandler(value = Exception.class)
    public ActionResult exception(Exception e) throws Exception {
        ActionResult result = ActionResult.fail(ActionResultCode.Fail.getCode(), "系统异常");
        log.error("系统异常:" + e.getMessage(), e);
        printLog(e, "系统异常");
        return checkFeign(result, e);
    }

    @ResponseBody
    @ExceptionHandler(value = EmsCustomizeException.class)
    public ActionResult exception(EmsCustomizeException e) throws Exception {
//        ActionResult result = ActionResult.fail(ActionResultCode.Fail.getCode(), "系统异常");
        ActionResult result = ActionResult.fail(ActionResultCode.Fail.getCode(), e.getMessage());
        log.error("系统异常:" + e.getMessage(), e);
        printLog(e, "系统异常");
        return checkFeign(result, e);
    }


    /**
     * 权限码异常
     */
    @ResponseBody
    @ExceptionHandler(NotPermissionException.class)
    public ActionResult<Void> handleNotPermissionException(NotPermissionException e) {
        return ActionResult.fail(ActionResultCode.Fail.getCode(), "没有访问权限，请联系管理员授权");
    }

    /**
     * 角色权限异常
     */
    @ResponseBody
    @ExceptionHandler(NotRoleException.class)
    public ActionResult<Void> handleNotRoleException(NotRoleException e) {
        return ActionResult.fail(ActionResultCode.ValidateError.getCode(), "没有访问权限，请联系管理员授权");
    }

    /**
     * 认证失败
     */
    @ResponseBody
    @ExceptionHandler(NotLoginException.class)
    public ActionResult<Void> handleNotLoginException(NotLoginException e) {
        return ActionResult.fail(ActionResultCode.SessionOverdue.getCode(), "认证失败，无法访问系统资源");
    }

    /**
     * 无效认证
     */
    @ResponseBody
    @ExceptionHandler(IdTokenInvalidException.class)
    public ActionResult<Void> handleIdTokenInvalidException(IdTokenInvalidException e) {
        return ActionResult.fail(ActionResultCode.SessionOverdue.getCode(), "无效内部认证，无法访问系统资源");
    }


    private void printLog(Exception e, String module) {
        try {
            UserInfo userInfo = userProvider.get();
            if (userInfo.getId() == null) {
                e.printStackTrace();
                return;
            }
            //接口错误将不会进入数据库切源拦截器需要手动设置
            if (configValueUtil.isMultiTenancy() && DataSourceContextHolder.getDatasourceId() == null) {
                DataSourceContextHolder.setDatasource(userInfo.getTenantId(), userInfo.getTenantDbConnectionString(), userInfo.isAssignDataSource());
            }
            LogEntity entity = new LogEntity();
            entity.setId(RandomUtil.uuId());
            entity.setCategory(LogSortEnum.Operate.getCode());
            entity.setUserId(userInfo.getUserId());
            entity.setUserName(userInfo.getUserName() + "/" + userInfo.getUserAccount());
            if (!ServletUtil.getIsMobileDevice()) {
                String modelName = module;
                entity.setModuleName(modelName);
            }
            StringBuilder sb = new StringBuilder();
            sb.append(e.toString() + "\n");
            StackTraceElement[] stackArray = e.getStackTrace();
            for (int i = 0; i < stackArray.length; i++) {
                StackTraceElement element = stackArray[i];
                sb.append(element.toString() + "\n");
            }
            entity.setJsons(sb.toString());
            entity.setRequestUrl(ServletUtil.getRequest().getServletPath());
            entity.setRequestMethod(ServletUtil.getRequest().getMethod());
            entity.setCategory(4);
            entity.setUserId(userInfo.getUserId());
            entity.setIpAddress(IpUtil.getIpAddr());
            entity.setCreatorTime(new Date());
            entity.setPlatForm(ServletUtil.getUserAgent());
            entity.setTenantId(userInfo.getTenantId());
            if (configValueUtil.isMultiTenancy() && StringUtil.isEmpty(DataSourceContextHolder.getDatasourceId()) && !userInfo.getIsAdministrator()) {
                log.error("请求异常， 无登陆租户：" + ReflectionUtil.toString(entity), e);
            } else {
                logProvider.writeLogRequest(entity);
                producerTemplate.asyncSendBody("direct:exception-log", JSON.toJSONString(entity));
            }
        } catch (Exception g) {
            log.error(g.getMessage());
        } finally {
            UserProvider.clearLocalUser();
            TenantProvider.clearBaseSystemIfo();
            DataSourceContextHolder.clearDatasourceType();
            NotTenantPluginHolder.clearNotSwitchFlag();
        }
    }

    private ActionResult checkFeign(ActionResult t, Exception e) throws Exception {
        //SEATA 全局事务内调用FEIGN， 因为服务统一封装结果返回200导致FEIGN认为调用成功事务无法回滚，请求中存在SEATA事务ID直接报错
        //FEIGN 接口API 需要去掉fallback默认处理异常
        if (ServletUtil.getRequest().getHeader("TX_XID") != null) {
            throw e;
        }
        return t;
    }
}
