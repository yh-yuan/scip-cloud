package scip.base.controller;

import cn.hutool.json.JSONArray;
import com.alibaba.fastjson.JSONObject;
import io.swagger.annotations.Api;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import scip.base.PermissionRedisApi;
import scip.base.ZY.dto.PermissionRedisModel;
import scip.base.mapper.SysconfigMapper;
import scip.util.RedisUtil;

import javax.annotation.Resource;
import java.util.List;


/**
 * 系统控制器
 *
 * @author ：scip
 * @version V1.0.0
 * @copyright 上海建科
 *
 */

@Api(tags = "保存数据到Redis", value = "permissionRedis")
@RestController
@RequestMapping("/permissionRedis")
public class PermissionRedisController implements PermissionRedisApi {

    @Resource
    private SysconfigMapper sysconfigMapper;

    @Autowired
    private RedisUtil redisUtil;

    @Override
//    @PostConstruct
    @GetMapping("/queryPermission")
    public void queryPermission() {
        List<PermissionRedisModel> permissionRedisModels = sysconfigMapper.queryPermission();
        // 创建一个空的JSONArray
        JSONArray jsonArray = new JSONArray();

        // 打印创建的JSONArray
//        System.out.println(jsonArray.toString());
        for (PermissionRedisModel permissionRedisModel:permissionRedisModels) {
            // 创建JSONObject并添加到JSONArray
            JSONObject obj1 = new JSONObject();
            obj1.put("menuId", permissionRedisModel.getModuleId());
            obj1.put("apiName", permissionRedisModel.getApiName());
            if (StringUtils.isNotEmpty(permissionRedisModel.getConditionJson())){
                JSONArray jsonArray2= new JSONArray( permissionRedisModel.getConditionJson());
                obj1.put(permissionRedisModel.getRoleId(),jsonArray2);
            }
            jsonArray.put(obj1);

        }
        redisUtil.insert("permission", jsonArray.toString());
        Object obj = redisUtil.getString("permission");
        System.out.println(obj);
    }
}
