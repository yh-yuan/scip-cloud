package scip.controller;

import com.alibaba.nacos.api.exception.NacosException;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import scip.base.ActionResult;
import scip.base.entity.ConfModel;
import scip.base.service.BaseTenantResourceService;

import javax.validation.Valid;
import java.util.Map;

@Slf4j
@Api(tags = "配置更新", value = "NacosDiscovery")
@RestController
@RequestMapping("/NacosDiscovery")
public class HotDeploymentController {

    @Autowired
    private BaseTenantResourceService asyncService;

    @ApiOperation("热更新")
    @PostMapping("/hotDeployment/{id}")
    public String startAsyncTask(@PathVariable("id") String id) throws Exception {
        asyncService.executeAsyncTask(id);
        return "热更新任务已启动";
    }

    /**
     * 获取服务列表
     * 返回当前Nacos服务器中的所有服务名称列表
     *
     * @return ActionResult 包含服务名称列表的成功响应对象
     * @throws NacosException 如果与Nacos服务器的通信发生错误，则抛出异常
     */
    @ApiOperation("服务列表")
    @GetMapping("/list/{id}")
    public ActionResult list(@PathVariable("id") String id) throws NacosException {
        Map result = asyncService.getList(id);
        if(result.get("msg").equals("ok")){
            return ActionResult.success(result.get("list"));
        }
        return ActionResult.fail(result.get("msg")+"");
    }

    /**
     * 查询指定服务的服务实例
     *
     * @param id 租户资源id
     * @return 返回一个包含所有服务实例信息的列表
     * @throws NacosException 如果查询过程中发生错误，则抛出NacosException异常
     */
    @ApiOperation("服务实例")
    @GetMapping("/discovery/{id}")
    public ActionResult discovery(@PathVariable("id") String id) throws NacosException {
        Map result = asyncService.discovery(id);
        if(result.get("msg").equals("ok")){
            return ActionResult.success(result.get("list"));
        }
        return ActionResult.fail(result.get("msg")+"");
    }

    /**
     * 获取配置列表
     * @return 成功返回配置项
     */
    @ApiOperation("获取配置列表")
    @GetMapping("/getConfigs/{id}")
    public ActionResult getConfigs(@PathVariable("id") String id) {
        Map result = asyncService.getConfigs(id);
        if(result.get("msg").equals("ok")){
            return ActionResult.success(result.get("list"));
        }
        return ActionResult.fail(result.get("msg")+"");
    }

    /**
     * 修改配置接口
     * 通过接收前端传来的配置模型，更新Nacos配置服务中的配置项
     *
     * @param confModel
     * @return ActionResult
     */
    @ApiOperation("修改配置")
    @PostMapping("/updateConfig")
    public ActionResult updateConfig(@RequestBody @Valid ConfModel confModel) {
        Map result = asyncService.updateConfig(confModel);
        if(result.get("msg").equals("ok")){
            return ActionResult.success("修改成功");
        }
        return ActionResult.fail(result.get("msg")+"");
    }

    /*@ApiOperation("重启服务")
    @PostMapping("/restartFile/{serviceName}")
    public String restartFile(@PathVariable("serviceName") String serviceName){
        try {
            //重启服务
//            String remoteServiceName = "jky-"+"file";
            restartService(serviceName);
        } catch (Exception e) {
            e.printStackTrace();
            return "error";
        }
        return "ok";
    }*/

}