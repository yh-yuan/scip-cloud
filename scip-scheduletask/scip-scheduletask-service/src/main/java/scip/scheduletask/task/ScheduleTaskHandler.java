package scip.scheduletask.task;

import com.xxl.job.core.context.XxlJobHelper;
import com.xxl.job.core.handler.annotation.XxlJob;
import scip.base.DataInterFaceApi;
import scip.base.DataSourceApi;
import scip.base.entity.DataInterfaceEntity;

import scip.util.JsonUtil;
import scip.util.StringUtil;
import scip.scheduletask.entity.TimeTaskEntity;
import scip.scheduletask.model.ContentNewModel;
import scip.scheduletask.model.TaskParameterModel;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

/**
 * Api和数据接口使用
 *
 * @author ：scip开发平台组
 * @version V1.0.0
 * @copyright 上海建科
 */
@Component
public class ScheduleTaskHandler {

    @Autowired
    private DataInterFaceApi dataInterFaceApi;
    @Autowired
    private DataSourceApi dataSourceApi;

    @XxlJob("defaultHandler")
    public void defaultHandler() {
        // 获取参数
        String param = XxlJobHelper.getJobParam();
        // 转换成模型
        TimeTaskEntity entity = JsonUtil.getJsonToBean(param, TimeTaskEntity.class);
        ContentNewModel model = JsonUtil.getJsonToBean(entity.getExecuteContent(), ContentNewModel.class);
        // 如果是http
        if (entity != null && "1".equals(entity.getExecuteType())) {
            Boolean callHttp = callHttp(model);
//            if (callHttp) {
//                XxlJobHelper.handleResult(ReturnT.SUCCESS_CODE, "调用成功");
//            } else {
//                XxlJobHelper.handleResult(ReturnT.FAIL_CODE, "调用失败");
//            }
        } else if (entity != null && "2".equals(entity.getExecuteType())) {
            boolean callSql = callSql(model);
//            if ( callSql) {
//                XxlJobHelper.handleResult(ReturnT.SUCCESS_CODE, "调用成功");
//            } else {
//                XxlJobHelper.handleResult(ReturnT.FAIL_CODE, "调用失败");
//            }
        }
    }

    // ---------------START callSQL

    /**
     * 调用SQL
     *
     * @param model 系统调度参数
     */
    private boolean callSql(ContentNewModel model) {
        try {
//            UserInfo userInfo = model.getUserInfo();
//            // 切换数据源
//            if (StringUtil.isNotEmpty(userInfo.getTenantId())) {
//                DataSourceContextHolder.setDatasource(userInfo.getTenantId(), userInfo.getTenantDbConnectionString());
//            }
            // 得到数据接口信息
            String tenantId = StringUtil.isNotEmpty(model.getUserInfo().getTenantId()) ? model.getUserInfo().getTenantId() : "0";
            DataInterfaceEntity entity = dataInterFaceApi.getDataInterfaceInfo(model.getInterfaceId(), tenantId);
            if (entity != null) {
                Map<String, String> map = null;
                if (model.getParameter() != null && model.getParameter().size() > 0) {
                    map = new HashMap<>(16);
                    for (TaskParameterModel parameterModel : model.getParameter()) {
                        if (StringUtil.isNotEmpty(parameterModel.getValue())) {
                            map.put(parameterModel.getField(), parameterModel.getValue());
                        } else {
                            map.put(parameterModel.getField(), parameterModel.getDefaultValue());
                        }
                    }
                }
                dataInterFaceApi.invokeById(entity.getId(), tenantId, map);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    // ---------------START callHttp

    /**
     * HTTP调用
     *
     * @param model 系统调度参数
     * @return
     */
    private Boolean callHttp(ContentNewModel model) {
        try {
//            UserInfo userInfo = model.getUserInfo();
//            // 切换数据源
//            if (StringUtil.isNotEmpty(userInfo.getTenantId())) {
//                DataSourceContextHolder.setDatasource(userInfo.getTenantId(), userInfo.getTenantDbConnectionString());
//            }
            // 得到数据接口信息
            String tenantId = StringUtil.isNotEmpty(model.getUserInfo().getTenantId()) ? model.getUserInfo().getTenantId() : "0";
            DataInterfaceEntity entity = dataInterFaceApi.getDataInterfaceInfo(model.getInterfaceId(), tenantId);
            if (entity != null) {
                Map<String, String> map = null;
                if (model.getParameter() != null && model.getParameter().size() > 0) {
                    map = new HashMap<>(16);
                    for (TaskParameterModel parameterModel : model.getParameter()) {
                        if (StringUtil.isNotEmpty(parameterModel.getValue())) {
                            map.put(parameterModel.getField(), parameterModel.getValue());
                        } else {
                            map.put(parameterModel.getField(), parameterModel.getDefaultValue());
                        }
                    }
                }
                dataInterFaceApi.invokeById(entity.getId(), tenantId, map);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }


}
