package scip.base.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;
import scip.base.entity.BaseApiEntity;
import scip.base.entity.ModuleDataAuthorizeSchemeEntity;
import scip.base.entity.ModuleEntity;
import scip.base.entity.VisualdevReleaseEntity;
import scip.base.mapper.BaseApiMapper;
import scip.base.model.VisualDevJsonModel;
import scip.base.model.baseApi.vo.PaginationModuleApiVO;
import scip.base.service.BaseApiService;
import scip.base.service.ModuleDataAuthorizeSchemeService;
import scip.base.service.ModuleService;
import scip.base.service.VisualdevReleaseService;
import scip.model.visualJson.FieLdsModel;
import scip.model.visualJson.FormDataModel;
import scip.onlinedev.util.onlineDevUtil.OnlinePublicUtils;
import scip.permission.AuthorizeApi;
import scip.permission.entity.AuthorizeEntity;
import scip.util.JsonUtil;
import scip.util.StringUtil;
import scip.util.visiual.ScipKeyConsts;

import javax.annotation.Resource;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class BaseApiServiceImpl extends ServiceImpl<BaseApiMapper, BaseApiEntity> implements BaseApiService {

    @Resource
    private ModuleService moduleService;
    @Resource
    private ModuleDataAuthorizeSchemeService moduleDataAuthorizeSchemeService;
    @Resource
    private AuthorizeApi authorizeApi;
    @Resource
    private VisualdevReleaseService visualdevReleaseService;

    @Override
    public List<Map<String, Object>> getList(PaginationModuleApiVO pagination) {

        QueryWrapper<BaseApiEntity> queryWrapper = new QueryWrapper<>();

        //关键字查询
        if (!StringUtil.isEmpty(pagination.getKeyword())) {
            queryWrapper.lambda().and(
                    t -> t.like(BaseApiEntity::getApiname, pagination.getKeyword())
                            .or().like(BaseApiEntity::getApiaddress, pagination.getKeyword())
            );
        }
        // 排序
        queryWrapper.lambda().orderByDesc(BaseApiEntity::getLastmodifytime);
        Page<BaseApiEntity> page = new Page<>(pagination.getCurrentPage(), pagination.getPageSize());
        IPage<BaseApiEntity> iPage = this.page(page, queryWrapper);
        List<BaseApiEntity> apiList = pagination.setData(iPage.getRecords(), iPage.getTotal());
        Map<String, String> mapMenu = moduleService.getList().stream().collect(Collectors.toMap(ModuleEntity::getId, ModuleEntity::getFullName));
        Map<String, String> mapScheme = moduleDataAuthorizeSchemeService.getList().stream().collect(Collectors.toMap(ModuleDataAuthorizeSchemeEntity::getId, ModuleDataAuthorizeSchemeEntity::getFullName));
        Map<String, List<AuthorizeEntity>> mapAuth = authorizeApi.getListByObjectType("api", "scheme").stream()
                .collect(Collectors.groupingBy(AuthorizeEntity::getObjectId));

        VisualdevReleaseEntity visualdevEntity = visualdevReleaseService.getById(pagination.getModelId());
        VisualDevJsonModel visualJsonModel = OnlinePublicUtils.getVisualJsonModel(visualdevEntity);
        FormDataModel formData = visualJsonModel.getFormData();
        List<FieLdsModel> jsonToList = JsonUtil.getJsonToList(formData.getFields(), FieLdsModel.class);

        List<FieLdsModel> allFieLds = new ArrayList<>();
        OnlinePublicUtils.recursionFields(allFieLds, jsonToList);

        Map<String, String> tableFieldAndTableName = new HashMap<>(8);
        Map<String, String> tableNameAndTableField = new HashMap<>(8);
        allFieLds.stream().filter(f -> f.getConfig().getScipKey().equals(ScipKeyConsts.CHILD_TABLE)).forEach(f -> {
            tableFieldAndTableName.put(f.getVModel(), f.getConfig().getTableName());
            tableNameAndTableField.put(f.getConfig().getTableName(), f.getVModel());
        });
        //表对应的fileId,作为json key
        String table = "base_authorize";
        String tableField = tableNameAndTableField.get(table);
        return changeRealData(tableField, apiList, mapMenu, mapScheme, mapAuth);

    }

    /**
     * @param apiList   接口列表
     * @param mapMenu   菜单哈希
     * @param mapScheme 菜单权限哈希
     * @param mapAuth   接口数据范围哈希
     */
    private  List<Map<String, Object>> changeRealData(String tableField, List<BaseApiEntity> apiList, Map<String, String> mapMenu, Map<String, String> mapScheme, Map<String, List<AuthorizeEntity>> mapAuth)  {
        List<Map<String, Object>> realData = new ArrayList<>();
        for (BaseApiEntity entity : apiList) {

            String originalKeys = entity.getObjectid();
            // 移除方括号
            originalKeys = originalKeys.substring(1, originalKeys.length() - 1);
            String[] stringArray = originalKeys.split(",");
            // 初始化一个字符串用于构建中文菜单路径
            StringBuilder menuStrBuilder = new StringBuilder();

            // 遍历并替换英文键为中文，用斜杠连接
            for (String key : stringArray) {
                //移除双引号
                key=  key.substring(1, key.length() - 1);
                if (menuStrBuilder.length() > 0) { // 如果不是第一个元素，则添加斜杠
                    menuStrBuilder.append("/");
                }
                menuStrBuilder.append(mapMenu.getOrDefault(key.trim(), " ")); // 添加转换后的中文或原始值
            }
            entity.setObjectid(menuStrBuilder.toString());

            //方案id转换成名称
            List<AuthorizeEntity> schemes = mapAuth.getOrDefault(entity.getId(),new ArrayList<>());
            List<Map<String,String>> schemeNameList=new ArrayList<>();
            for (AuthorizeEntity scheme : schemes) {
                Map<String, String> schemeData = new HashMap<>();
                String name = mapScheme.get(scheme.getItemId());
//                schemeData.put("F_ObjectId",name);
                schemeData.put("F_ItemId",name);
//                scheme.setItemId(name);
                schemeNameList.add(schemeData);
            }
            Map<String, Object> data = new HashMap<>();
            data.put("id",entity.getId());
            data.put("F_ApiAddress",entity.getApiaddress());
//            data.put("F_CreatorUserId",entity.getCreatoruserid());
//            data.put("F_CreatorTime",entity.getCreatortime());
            data.put("F_KeyWord",entity.getKeyword());
            data.put("F_ObjectId",entity.getObjectid());
            data.put(tableField, schemeNameList);
            realData.add(data);
        }
        return realData;
    }

}
