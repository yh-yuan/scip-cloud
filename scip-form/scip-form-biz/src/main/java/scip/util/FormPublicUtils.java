package scip.util;

import scip.model.form.MultipleControlEnum;
import scip.model.visualJson.FieLdsModel;
import scip.model.visualJson.FormCloumnUtil;
import scip.model.visualJson.TableModel;
import scip.model.visualJson.analysis.FormAllModel;
import scip.model.visualJson.analysis.FormEnum;
import scip.model.visualJson.analysis.FormModel;
import scip.model.visualJson.analysis.RecursionForm;
import scip.model.visualJson.config.ConfigModel;
import scip.model.visualJson.props.PropsBeanModel;
import scip.util.visiual.ScipKeyConsts;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 在线开发公用
 *
 * @author scip
 * @version V1.0.0
 * @copyright scip
 *
 */
public class FormPublicUtils {

    /**
     * map key转小写
     *
     * @param requestMap
     * @return
     */
    public static Map<String, Object> mapKeyToLower(Map<String, ?> requestMap) {
        // 非空校验
        if (requestMap.isEmpty()) {
            return null;
        }
        // 初始化放转换后数据的Map
        Map<String, Object> responseMap = new HashMap<>(16);
        // 使用迭代器进行循环遍历
        Set<String> requestSet = requestMap.keySet();
        Iterator<String> iterator = requestSet.iterator();
        iterator.forEachRemaining(obj -> {
            // 判断Key对应的Value是否为Map
            if ((requestMap.get(obj) instanceof Map)) {
                // 递归调用，将value中的Map的key转小写
                responseMap.put(obj.toLowerCase(), mapKeyToLower((Map) requestMap.get(obj)));
            } else {
                // 直接将key小写放入responseMap
                responseMap.put(obj.toLowerCase(), requestMap.get(obj));
            }
        });

        return responseMap;
    }


    /**
     * 获取map中第一个数据值
     *
     * @param map 数据源
     * @return
     */
    public static Object getFirstOrNull(Map<String, Object> map) {
        Object obj = null;
        for (Map.Entry<String, Object> entry : map.entrySet()) {
            obj = entry.getValue();
            if (obj != null) {
                break;
            }
        }
        return obj;
    }

    /**
     * 去除列表里无用的控件
     *
     * @param fieldsModelList
     * @return
     */
    public static void removeUseless(List<FieLdsModel> fieldsModelList) {
        for (int i = 0; i < fieldsModelList.size(); i++) {
            if (fieldsModelList.get(i).getConfig().getScipKey() == null) {
                continue;
            }
            if (fieldsModelList.get(i).getConfig().getScipKey().equals(ScipKeyConsts.CHILD_TABLE)) {
                continue;
            }
        }
    }


    /**
     * 递归控件
     *
     * @param
     * @return
     */
    public static List<FieLdsModel> recursionFields(List<TableModel> tableModels, List<FieLdsModel> fieLdsModelList) {
        List<FieLdsModel> allFields = new ArrayList<>();
        List<FormAllModel> formAllModel = new ArrayList<>();
        RecursionForm recursionForm = new RecursionForm();
        recursionForm.setTableModelList(tableModels);
        recursionForm.setList(fieLdsModelList);
        FormCloumnUtil.recursionForm(recursionForm, formAllModel);
        //主表数据
        List<FormAllModel> mast = formAllModel.stream().filter(t -> FormEnum.mast.getMessage().equals(t.getScipKey())).collect(Collectors.toList());

        mast.stream().forEach(formModel -> allFields.add(formModel.getFormColumnModel().getFieLdsModel()));

        //列表子表数据
        List<FormAllModel> mastTable = formAllModel.stream().filter(t -> FormEnum.mastTable.getMessage().equals(t.getScipKey())).collect(Collectors.toList());

        mastTable.stream().forEach(formModel -> allFields.add(formModel.getFormMastTableModel().getMastTable().getFieLdsModel()));

        //子表
        List<FormAllModel> childTable = formAllModel.stream().filter(t -> FormEnum.table.getMessage().equals(t.getScipKey())).collect(Collectors.toList());
        childTable.stream().forEach(formModel -> {
            String scipKey = formModel.getScipKey();
            String vModel = formModel.getChildList().getTableModel();
            List<FieLdsModel> childs = formModel.getChildList().getChildList().stream().map(c -> c.getFieLdsModel()).collect(Collectors.toList());
            FieLdsModel fieLdsModel = new FieLdsModel();
            ConfigModel configModel = new ConfigModel();
            configModel.setScipKey(scipKey);
            configModel.setChildren(childs);
            configModel.setTableName(formModel.getChildList().getTableName());
            fieLdsModel.setConfig(configModel);
            fieLdsModel.setVModel(vModel);
            allFields.add(fieLdsModel);
        });
        return allFields;
    }

    /**
     * 判断字符串是否以某个字符开头
     *
     * @param var1 完整字符串
     * @param var2 统计字符
     * @return
     */
    public static Boolean getMultiple(String var1, String var2) {
        if (var1.startsWith(var2)) {
            return true;
        }
        return false;
    }

    /**
     * 数据字典处理（从缓存中取出）
     *
     * @param dataList
     * @param swapModel
     * @return
     */
    public static Map<String, Object> getDataMap(List<Map<String, Object>> dataList, FieLdsModel swapModel) {
        String label;
        String value;
        if (swapModel.getConfig().getScipKey().equals(ScipKeyConsts.CASCADER) || swapModel.getConfig().getScipKey().equals(ScipKeyConsts.TREESELECT)) {
            PropsBeanModel propsModel = swapModel.getProps().getPropsModel();
            if (propsModel != null) {
                label = swapModel.getProps().getPropsModel().getLabel();
                value = swapModel.getProps().getPropsModel().getValue();
            } else {
                label = swapModel.getProps().getProps().getLabel();
                value = swapModel.getProps().getProps().getValue();
            }
        } else {
            label = swapModel.getConfig().getProps().getLabel();
            value = swapModel.getConfig().getProps().getValue();
        }
        Map<String, Object> dataInterfaceMap = new HashMap<>();
        dataList.stream().forEach(data -> {
            dataInterfaceMap.put(String.valueOf(data.get(value)), String.valueOf(data.get(label)));
        });
        return dataInterfaceMap;
    }

    /**
     * 获取时间(+8)
     *
     * @param date
     * @param format
     * @return
     */
    public static String getDateByFormat(Long date, String format) {
        DateTimeFormatter ftf = DateTimeFormatter.ofPattern(format);
        String dateString = ftf.format(LocalDateTime.ofInstant(Instant.ofEpochMilli(date), ZoneId.of("+8")));
        return dateString;
    }

    /**
     * 递归表单控件
     *
     * @param modelList   所有控件
     * @param mainFields  主表
     * @param childFields 子表
     * @param models      二维码 条形码
     */
    public static void recurseFiled(List<FieLdsModel> modelList, List<FieLdsModel> mainFields, List<FieLdsModel> childFields, List<FormModel> models) {
        for (FieLdsModel fieLdsModel : modelList) {
            ConfigModel config = fieLdsModel.getConfig();
            String scipkey = config.getScipKey();
            List<FieLdsModel> childrenList = config.getChildren();
            boolean isscipKey = StringUtil.isEmpty(scipkey);
            if (FormEnum.row.getMessage().equals(scipkey) || FormEnum.card.getMessage().equals(scipkey)
                    || FormEnum.tab.getMessage().equals(scipkey) || FormEnum.collapse.getMessage().equals(scipkey)
                    || isscipKey) {
                if (childrenList.size() > 0) {
                    recurseFiled(childrenList, mainFields, childFields, models);
                } else {
                    mainFields.add(fieLdsModel);
                }
            } else if (FormEnum.table.getMessage().equals(scipkey)) {
                childFields.add(fieLdsModel);
            } else if (FormEnum.groupTitle.getMessage().equals(scipkey) || FormEnum.divider.getMessage().equals(scipkey) || FormEnum.scipText.getMessage().equals(scipkey)) {

            } else if (FormEnum.QR_CODE.getMessage().equals(scipkey) || FormEnum.BARCODE.getMessage().equals(scipkey)) {
                FormModel formModel = JsonUtil.getJsonToBean(fieLdsModel, FormModel.class);
                models.add(formModel);
            } else {
                mainFields.add(fieLdsModel);
            }
        }
    }

    public static void recurseOnlineFiled(List<FieLdsModel> modelList, List<FieLdsModel> mainFields, List<FieLdsModel> childFields) {
        for (FieLdsModel fieLdsModel : modelList) {
            ConfigModel config = fieLdsModel.getConfig();
            String scipkey = config.getScipKey();
            List<FieLdsModel> childrenList = config.getChildren();
            boolean isscipKey = StringUtil.isEmpty(scipkey);
            if (FormEnum.row.getMessage().equals(scipkey) || FormEnum.card.getMessage().equals(scipkey)
                    || FormEnum.tab.getMessage().equals(scipkey) || FormEnum.collapse.getMessage().equals(scipkey)
                    || isscipKey) {
                if (childrenList.size() > 0) {
                    recurseOnlineFiled(childrenList, mainFields, childFields);
                } else {
                    mainFields.add(fieLdsModel);
                }
            } else if (FormEnum.table.getMessage().equals(scipkey)) {
                childFields.add(fieLdsModel);
            } else if (FormEnum.groupTitle.getMessage().equals(scipkey) || FormEnum.divider.getMessage().equals(scipkey) || FormEnum.scipText.getMessage().equals(scipkey)) {

            } else {
                mainFields.add(fieLdsModel);
            }
        }
    }

    /**
     * @param redisMap   缓存集合
     * @param modelData  数据
     * @param isMultiple 是否多选
     * @return
     */
    public static String getDataInMethod(Map<String, Object> redisMap, Object modelData, Boolean isMultiple) {
        if (redisMap == null || redisMap.isEmpty()) {
            return modelData.toString();
        }
        String Separator = isMultiple ? ";" : "/";
        String s2;
        if (FormPublicUtils.getMultiple(String.valueOf(modelData), MultipleControlEnum.MULTIPLE_JSON_TWO.getMultipleChar())) {
            String[][] data = JsonUtil.getJsonToBean(String.valueOf(modelData), String[][].class);
            List<String> addList = new ArrayList<>();
            for (String[] AddressData : data) {
                List<String> adList = new ArrayList<>();
                for (String s : AddressData) {
                    adList.add(String.valueOf(redisMap.get(s)));
                }
                addList.add(String.join("/", adList));
            }
            s2 = String.join(";", addList);
        } else if (FormPublicUtils.getMultiple(String.valueOf(modelData), MultipleControlEnum.MULTIPLE_JSON_ONE.getMultipleChar())) {
            List<String> modelDataList = JsonUtil.getJsonToList(String.valueOf(modelData), String.class);
            modelDataList = modelDataList.stream().map(s -> String.valueOf(redisMap.get(s))).collect(Collectors.toList());
            s2 = String.join(Separator, modelDataList);
        } else {
            String[] modelDatas = String.valueOf(modelData).split(",");
            StringBuilder dynamicData = new StringBuilder();
            for (int i = 0; i < modelDatas.length; i++) {
                modelDatas[i] = String.valueOf(redisMap.get(modelDatas[i]));
                dynamicData.append(modelDatas[i] + Separator);
            }
            s2 = dynamicData.deleteCharAt(dynamicData.length() - 1).toString();
        }
        return StringUtil.isEmpty(s2) ? modelData.toString() : s2;
    }

    /**
     * @param mapList
     * @return List<Map < String, Object>>
     *
     * @Description 将map中的所有key转化为小写
     */
    public static List<Map<String, Object>> toLowerKeyList(List<Map<String, Object>> mapList) {
        List<Map<String, Object>> newMapList = new ArrayList<>();
        for (Map<String, Object> map : mapList) {
            Map<String, Object> resultMap = new HashMap(16);
            Set<String> sets = map.keySet();
            for (String key : sets) {
                resultMap.put(key.toLowerCase(), map.get(key));
            }
            newMapList.add(resultMap);
        }
        return newMapList;
    }
}

