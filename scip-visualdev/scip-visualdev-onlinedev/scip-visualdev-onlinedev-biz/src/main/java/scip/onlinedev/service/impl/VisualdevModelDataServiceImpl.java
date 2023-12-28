package scip.onlinedev.service.impl;


import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import scip.base.ActionResult;
import scip.base.DataSourceApi;
import scip.base.UserInfo;
import scip.base.entity.VisualdevEntity;
import scip.base.model.*;
import scip.base.service.VisualdevService;
import scip.base.util.VisualUtils;
import scip.constant.MsgCode;
import scip.database.model.entity.DbLinkEntity;
import scip.exception.DataException;
import scip.model.flow.DataModel;
import scip.model.visualJson.FormDataModel;
import scip.model.visualJson.TableModel;
import scip.model.visualJson.analysis.FormModel;
import scip.model.visualJson.props.PropsBeanModel;
import scip.onlinedev.util.onlineDevUtil.OnlineDevInfoUtils;
import scip.onlinedev.util.onlineDevUtil.OnlineSwapDataUtils;
import scip.util.*;
import scip.util.visiual.ScipKeyConsts;
import scip.exception.WorkFlowException;
import scip.onlinedev.entity.VisualdevModelDataEntity;
import scip.onlinedev.mapper.VisualdevModelDataMapper;
import scip.onlinedev.model.*;
import scip.onlinedev.model.OnlineDevListModel.VisualColumnSearchVO;
import scip.model.visualJson.FieLdsModel;
import scip.onlinedev.service.VisualDevListService;
import scip.onlinedev.service.VisualdevModelDataService;
import scip.onlinedev.util.*;
import scip.onlinedev.util.onlineDevUtil.OnlinePublicUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.sql.SQLException;
import java.text.ParseException;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 0代码功能数据表
 * 版本： V3.0.0
 * 版权： 上海建科
 * 作者： 管理员/admin
 * 日期： 2020-07-24 11:59
 */
@Service
public class VisualdevModelDataServiceImpl extends ServiceImpl<VisualdevModelDataMapper, VisualdevModelDataEntity> implements VisualdevModelDataService {

    @Autowired
    private UserProvider userProvider;
    @Autowired
    private DataSourceApi dataSourceApi;
    @Autowired
    private VisualdevService visualdevService;
    @Autowired
    private VisualDevListService visualDevListService;
    @Autowired
    private OnlineSwapDataUtils onlineSwapDataUtils;
    @Autowired
    private OnlineDevInfoUtils onlineDevInfoUtils;
    @Autowired
    private VisualUtils visualUtils;
    @Autowired
    private OnlineDevDbUtil onlineDevDbUtil;
    @Autowired
    private FlowFormDataUtil flowFormDataUtil;


    @Override
    public List<VisualdevModelDataEntity> getList(String modelId) {
        QueryWrapper<VisualdevModelDataEntity> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().eq(VisualdevModelDataEntity::getVisualDevId, modelId);
        return this.list(queryWrapper);
    }

    @Override
    public List<FormDataField> fieldList(String id) {
        VisualdevEntity entity = visualdevService.getInfo(id);
        FormDataModel formData = JsonUtil.getJsonToBean(entity.getFormData(), FormDataModel.class);

        List<FieLdsModel> fieLdsModelList = JsonUtil.getJsonToList(formData.getFields(), FieLdsModel.class);
        List<FieLdsModel> childFieldModelList = new ArrayList<>();
        List<FieLdsModel> mainFieldModelList = new ArrayList<>();
        List<FormModel> models = new ArrayList<>();

        OnlinePublicUtils.recurseFiled(fieLdsModelList, mainFieldModelList,childFieldModelList,models);

        List<FormDataField> formDataFieldList = mainFieldModelList.stream().filter(fieLdsModel -> !"".equals(fieLdsModel.getVModel())
            && StringUtil.isNotEmpty(fieLdsModel.getVModel())
            && !ScipKeyConsts.RELATIONFORM.equals(fieLdsModel.getConfig().getScipKey())).map(fieLdsModel -> {
            FormDataField formDataField = new FormDataField();
            formDataField.setLabel(fieLdsModel.getConfig().getLabel());
            formDataField.setVModel(fieLdsModel.getVModel());
            return formDataField;
        }).collect(Collectors.toList());


        return formDataFieldList;
    }

    @Override
    public List<Map<String, Object>> getPageList(VisualdevEntity entity, PaginationModel paginationModel) {
        String json = null;
        if (StringUtil.isNotEmpty(paginationModel.getKeyword())) {
            Map<String, Object> map = new HashMap<>();
            map.put(paginationModel.getRelationField(), paginationModel.getKeyword());
            json = JsonUtil.getObjectToString(map);
        }
        paginationModel.setQueryJson(json);
        VisualDevJsonModel visualJsonModel = OnlinePublicUtils.getVisualJsonModel(entity);

        //判断请求客户端来源
        String header = ServletUtil.getHeader("scip-origin");

        if (!"pc".equals(header)){
            visualJsonModel.setColumnData(visualJsonModel.getAppColumnData());
        }
        List<Map<String, Object>> dataList = visualDevListService.getRelationFormList(visualJsonModel, paginationModel);
        return dataList;
    }

    @Override
    public List<Map<String, Object>> exportData(String[] keys, PaginationModelExport paginationModelExport, VisualDevJsonModel visualDevJsonModel) {
        PaginationModel paginationModel =new PaginationModel();
        BeanUtil.copyProperties(paginationModelExport,paginationModel);
        List<String> keyList = Arrays.asList(keys);
        List<Map<String,Object>> noSwapDataList;
        ColumnDataModel columnDataModel = visualDevJsonModel.getColumnData();
        List<VisualColumnSearchVO> searchVOList = new ArrayList<>();
        List<TableModel> visualTables = visualDevJsonModel.getVisualTables();
        TableModel mainTable = visualTables.stream().filter(vi -> vi.getTypeId().equals("1")).findFirst().orElse(null);
        //封装查询条件
        if (StringUtil.isNotEmpty(paginationModel.getQueryJson())){
            Map<String, Object> keyJsonMap = JsonUtil.stringToMap(paginationModel.getQueryJson());
            searchVOList= JsonUtil.getJsonToList(columnDataModel.getSearchList(),VisualColumnSearchVO.class);
            searchVOList =	searchVOList.stream().map(searchVO->{
                searchVO.setValue(keyJsonMap.get(searchVO.getVModel()));
                return searchVO;
            }).filter(vo->vo.getValue()!=null && StringUtil.isNotEmpty(String.valueOf(vo.getValue()))).collect(Collectors.toList());
            //左侧树查询
            boolean b =false;
            if (columnDataModel.getTreeRelation()!=null){
                b = keyJsonMap.keySet().stream().anyMatch(t -> t.equalsIgnoreCase(String.valueOf(columnDataModel.getTreeRelation())));
            }
            if (b && keyJsonMap.size()>searchVOList.size()){
                String relation =String.valueOf(columnDataModel.getTreeRelation());
                VisualColumnSearchVO vo =new VisualColumnSearchVO();
                vo.setSearchType("1");
                vo.setVModel(relation);
                vo.setValue(keyJsonMap.get(relation));
                searchVOList.add(vo);
            }
        }
        //判断有无表
        List<VisualColumnSearchVO> searchVOS = new ArrayList<>();
        if (visualDevJsonModel.getVisualTables().size()>0){
            //当前用户信息
            UserInfo userInfo = userProvider.get();
            //菜单id
            String moduleId = paginationModel.getMenuId();
            for (VisualColumnSearchVO vo : searchVOList){
                String vModel = vo.getVModel();
                if (vModel.startsWith("tableField")){
                    vo.setField(vModel.substring(vModel.lastIndexOf("-")+1));
                    vo.setTable(vo.getConfig().getRelationTable());
                } else if (vModel.contains("scip_")){
                    String fieldName = vModel.substring(vModel.lastIndexOf("scip_" )).replace("scip_", "" );
                    String tableName = vModel.substring(vModel.indexOf("_" ) + 1, vModel.lastIndexOf("_scip" ));
                    vo.setTable(tableName);
                    vo.setField(fieldName);
                } else {
                    vo.setField(vModel);
                    vo.setTable(mainTable.getTable());
                }
                searchVOS.add(vo);
            }
            noSwapDataList =visualDevListService.getListWithTable(visualDevJsonModel,paginationModel,userInfo,moduleId,searchVOS,keyList);
        }else{
            noSwapDataList =visualDevListService.getWithoutTableData(visualDevJsonModel.getId());
            noSwapDataList = visualDevListService.getList(noSwapDataList, searchVOList, paginationModel);
        }

        //数据转换
        FormDataModel formDataModel = visualDevJsonModel.getFormData();
        List<FieLdsModel> fieLdsModels = JsonUtil.getJsonToList(formDataModel.getFields(),FieLdsModel.class);
        List<FieLdsModel> fields = new ArrayList<>();
        OnlinePublicUtils.recursionFields(fields, fieLdsModels);
        noSwapDataList = onlineSwapDataUtils.getSwapList(noSwapDataList, fields,visualDevJsonModel.getId(),false,new ArrayList<>());

        return noSwapDataList;
    }


    @Override
    public VisualdevModelDataEntity getInfo(String id) {
        QueryWrapper<VisualdevModelDataEntity> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().eq(VisualdevModelDataEntity::getId, id);
        return this.getOne(queryWrapper);
    }

    @Override
    public VisualdevModelDataInfoVO infoDataChange(String id, VisualdevEntity visualdevEntity) throws IOException, ParseException, DataException, SQLException {
        FormDataModel formDataModel = JsonUtil.getJsonToBean(visualdevEntity.getFormData(), FormDataModel.class);
        List<FieLdsModel> modelList = JsonUtil.getJsonToList(formDataModel.getFields(), FieLdsModel.class);

        VisualdevModelDataEntity visualdevModelDataEntity = this.getInfo(id);

        List<FieLdsModel> childFieldModelList = new ArrayList<>();
        List<FieLdsModel> mainFieldModelList = new ArrayList<>();
        //二维码 条形码
        List<FormModel> models = new ArrayList<>();
        OnlinePublicUtils.recurseFiled(modelList, mainFieldModelList,childFieldModelList,models);
        mainFieldModelList=	mainFieldModelList.stream().map(fieLdsModel -> {
            if(ObjectUtil.isNotEmpty(fieLdsModel.getProps())){
                if (ObjectUtil.isNotEmpty(fieLdsModel.getProps().getProps())){
                    PropsBeanModel propsBeanModel = JsonUtil.getJsonToBean(fieLdsModel.getProps().getProps(), PropsBeanModel.class);
                    fieLdsModel.getProps().setPropsModel(propsBeanModel);
                }
            }
            return fieLdsModel;
        }).collect(Collectors.toList());

        if (visualdevModelDataEntity != null) {
            Map<String, Object>  DataMap = JsonUtil.stringToMap(visualdevModelDataEntity.getData());
            Map<String, Object> childTableMap = DataMap.entrySet().stream().filter(m -> m.getKey().contains("tableField"))
                .collect(Collectors.toMap((e) -> (String) e.getKey(),
                (e) -> ObjectUtil.isNotEmpty(e.getValue()) ? e.getValue() : ""));
            Map<String, Object> mainTableMap = DataMap.entrySet().stream().filter(m -> !m.getKey().contains("tableField"))
                .collect(Collectors.toMap((e) -> (String) e.getKey(),
                    (e) -> ObjectUtil.isNotEmpty(e.getValue()) ? e.getValue() : ""));
            mainTableMap = onlineDevInfoUtils.swapChildTableDataInfo(mainFieldModelList, mainTableMap,models);

            for (Map.Entry<String,Object> entry : childTableMap.entrySet()){
                List<Map<String, Object>> listMap = JsonUtil.getJsonToListMap(String.valueOf(entry.getValue()));
                FieLdsModel fieLdsModel = childFieldModelList.stream().filter(child -> child.getVModel().equalsIgnoreCase(entry.getKey())).findFirst().orElse(null);
                if (ObjectUtil.isNotEmpty(fieLdsModel)){
                    List<Map<String,Object>> tableValueList = new ArrayList<>();
                    if (Objects.nonNull(listMap)){
                        for (Map<String, Object> map : listMap){
                            Map<String,Object> childFieldMap  = onlineDevInfoUtils.swapChildTableDataInfo(fieLdsModel.getConfig().getChildren(),map,models);
                            tableValueList.add(childFieldMap);
                        }
                    }
                    Map<String,Object> childFieldsMap = new HashMap<>();
                    childFieldsMap.put(entry.getKey(),tableValueList);
                    mainTableMap.putAll(childFieldsMap);
                }
            }
            String objectToString = JsonUtilEx.getObjectToString(mainTableMap);
            VisualdevModelDataInfoVO vo = new VisualdevModelDataInfoVO();
            vo.setData(objectToString);
            vo.setId(id);
            return vo;
        }
        return null;
    }

    @Override
    public ActionResult visualCreate(VisualdevEntity visualdevEntity, DataModel dataModel) throws WorkFlowException {
        if (!StringUtil.isEmpty(visualdevEntity.getVisualTables()) && !OnlineDevData.TABLE_CONST.equals(visualdevEntity.getVisualTables())) {
            flowFormDataUtil.create(dataModel);
        } else {
            VisualdevModelDataEntity entity = new VisualdevModelDataEntity();
            entity.setData(JsonUtilEx.getObjectToString(dataModel.getDataNewMap()));
            entity.setVisualDevId(visualdevEntity.getId());
            entity.setId(dataModel.getMainId());
            entity.setSortcode(RandomUtil.parses());
            entity.setCreatortime(new Date());
            entity.setCreatoruserid(userProvider.get().getUserId());
            entity.setEnabledmark(1);
            this.save(entity);
        }
        return ActionResult.success(MsgCode.SU001.get());
    }

    @Override
    public ActionResult visualUpdate(VisualdevEntity visualdevEntity, DataModel dataModel) throws WorkFlowException {
        if (StringUtil.isEmpty(visualdevEntity.getVisualTables()) || OnlineDevData.TABLE_CONST.equals(visualdevEntity.getVisualTables())) {
            VisualdevModelDataEntity entity = new VisualdevModelDataEntity();
            entity.setData(JsonUtilEx.getObjectToString(dataModel.getDataNewMap()));
            entity.setVisualDevId(visualdevEntity.getId());
            entity.setId(dataModel.getMainId());
            entity.setLastmodifytime(new Date());
            entity.setLastmodifyuserid(userProvider.get().getUserId());
            this.updateById(entity);
        } else {
            flowFormDataUtil.update(dataModel);
        }
            return ActionResult.success(MsgCode.SU004.get());
    }


    @Transactional(rollbackFor = Exception.class)
    @Override
    public void delete(VisualdevModelDataEntity entity) {
        if (entity != null) {
            this.removeById(entity.getId());
        }
    }

    @Override
    public boolean tableDelete(String id,VisualDevJsonModel visualDevJsonModel) throws Exception {
        DbLinkEntity linkEntity = dataSourceApi.getInfo(visualDevJsonModel.getDbLinkId());
        return onlineDevDbUtil.deleteTable(id, visualDevJsonModel, linkEntity);
    }

    @Override
    public ActionResult tableDeleteMore(List<String> ids, VisualDevJsonModel visualDevJsonModel) throws Exception {
        DbLinkEntity linkEntity = dataSourceApi.getInfo(visualDevJsonModel.getDbLinkId());
        return onlineDevDbUtil.deleteTables(ids, visualDevJsonModel, linkEntity);
    }

}
