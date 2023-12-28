package scip.onlinedev.util;

import cn.hutool.core.util.ObjectUtil;
import scip.model.visualJson.FieLdsModel;
import scip.onlinedev.model.OnlineDevListModel.VisualColumnSearchVO;
import scip.permission.OrganizeApi;
import scip.permission.PositionApi;
import scip.permission.UserApi;
import scip.permission.entity.OrganizeEntity;
import scip.permission.entity.PositionEntity;
import scip.permission.entity.UserEntity;
import scip.util.*;
import scip.util.visiual.ScipKeyConsts;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 处理自动生成字段
 *
 * @author scip
 * @version V1.0.0
 * @copyright scip
 *
 */
@Component
public class AutoFeildsUtil {
    @Autowired
    private OrganizeApi organizeApi;
    @Autowired
    private UserApi userApi;
    @Autowired
    private PositionApi positionApi;

    /**
     * 列表系统自动生成字段转换
     *
     * @return String
     */
    public String autoFeilds(List<FieLdsModel> fieLdsModelList, String data) {
        for (FieLdsModel fieLdsModel : fieLdsModelList) {
            Map<String, Object> dataMap = JsonUtil.stringToMap(data);
            for (Map.Entry<String, Object> entry : dataMap.entrySet()) {
                    if (Objects.isNull(entry.getValue())){
                        continue;
                    }
                if (fieLdsModel.getVModel().equals(entry.getKey())) {
                    String scipKeyType = fieLdsModel.getConfig().getScipKey();
                    switch (scipKeyType) {
                        case ScipKeyConsts.CURRORGANIZE:
                        case ScipKeyConsts.CURRDEPT:
                            if("all".equals(fieLdsModel.getShowLevel())){
                                List<OrganizeEntity> organizeList = organizeApi.getOrganizeId(String.valueOf(entry.getValue()));
                                Collections.reverse(organizeList);
                                String value = organizeList.stream().map(OrganizeEntity::getFullName).collect(Collectors.joining("/"));
                                entry.setValue(value);
                            }else {
                                OrganizeEntity organizeEntity = organizeApi.getInfoById(String.valueOf(entry.getValue()));
                                entry.setValue(organizeEntity != null ? organizeEntity.getFullName() : "");
                            }
                            break;
                        case ScipKeyConsts.CREATEUSER:
                        case ScipKeyConsts.MODIFYUSER:
                            UserEntity userCreEntity = userApi.getInfoById(String.valueOf(entry.getValue()));
                            if (userCreEntity != null) {
                                entry.setValue(userCreEntity.getRealName());
                            }
                            break;
                        case ScipKeyConsts.CURRPOSITION:
                            String[] curPos = String.valueOf(entry.getValue()).split(",");
                            List<String> curPosList = new ArrayList<>();
                            for (String pos : curPos){
                                PositionEntity posEntity = positionApi.queryInfoById(pos);
                                String posName = Objects.nonNull(posEntity) ? posEntity.getFullName() : "";
                                curPosList.add(posName);
                            }
                            entry.setValue(curPosList.stream().collect(Collectors.joining(",")));
                            break;
                        case ScipKeyConsts.CREATETIME:
                        case ScipKeyConsts.MODIFYTIME:
                            if (ObjectUtil.isNotEmpty(entry.getValue())){
                                String dateStr=String.valueOf(entry.getValue());
                                dateStr=dateStr.length()>19?dateStr.substring(0,19):dateStr;
                                entry.setValue(dateStr);
                            }else {
                                entry.setValue(null);
                            }
                            break;
                        default:
                    }
                }
            }
            data = JsonUtilEx.getObjectToString(dataMap);
        }
        return data;
    }

    public FieLdsModel getTreeRelationSearch(List<FieLdsModel> FieLdsModels, String treeRelationField) {
        FieLdsModel fieLdsModel = new FieLdsModel();
        boolean treeIsChild = treeRelationField.toLowerCase().contains("tablefield");
        if (treeIsChild){
            String tableField = treeRelationField.substring(0,treeRelationField.indexOf("-"));
            String relationVmodel = treeRelationField.substring(treeRelationField.indexOf("-")+1);
            List<FieLdsModel> childFields = FieLdsModels.stream().filter(fieLd -> fieLd.getVModel().equals(tableField)).map(f -> f.getConfig().getChildren()).findFirst().orElse(new ArrayList<>());
            fieLdsModel = childFields.stream().filter(swap->relationVmodel.equalsIgnoreCase(swap.getVModel())).findFirst().orElse(null);
        } else {
            //递归出所有表单控件从中去除左侧树的控件属性
            List<FieLdsModel> allFields = new ArrayList<>();
            this.recursionFields(FieLdsModels,allFields);
            fieLdsModel = allFields.stream().filter(swap -> treeRelationField.equalsIgnoreCase(swap.getVModel())).findFirst().orElse(null);
        }
        return fieLdsModel;
    }

    private void recursionFields(List<FieLdsModel> fieLdsModelList,List<FieLdsModel> allFields){
        for (FieLdsModel fieLdsModel : fieLdsModelList){
            if (fieLdsModel.getConfig().getChildren()!=null){
               this.recursionFields(fieLdsModel.getConfig().getChildren(),allFields);
            }else {
                if (StringUtil.isNotEmpty(fieLdsModel.getVModel())){
                    allFields.add(fieLdsModel);
                }
            }
        }
    }

}
