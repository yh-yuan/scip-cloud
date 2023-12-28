package scip.base.util.genUtil.functionForm;

import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.annotation.DbType;
import com.baomidou.mybatisplus.core.toolkit.Constants;
import com.baomidou.mybatisplus.core.toolkit.StringPool;
import com.baomidou.mybatisplus.generator.InjectionConfig;
import com.baomidou.mybatisplus.generator.config.*;
import com.baomidou.mybatisplus.generator.config.po.TableField;
import com.baomidou.mybatisplus.generator.config.po.TableInfo;
import com.baomidou.mybatisplus.generator.config.rules.NamingStrategy;
import com.google.common.base.CaseFormat;
import scip.base.UserInfo;
import scip.base.entity.VisualdevEntity;
import scip.base.model.DownloadCodeForm;
import scip.config.ConfigValueUtil;
import scip.constant.MsgCode;
import scip.model.visualJson.*;
import scip.base.model.Template7.Template7Model;
import scip.base.util.SourceUtil;
import scip.base.util.genUtil.common.DataControlUtils;
import scip.base.util.genUtil.common.FunctionFormPublicUtil;
import scip.base.util.genUtil.custom.CustomGenerator;
import scip.base.util.VisualUtils;
import scip.constant.FileTypeConstant;
import scip.database.util.TenantDataSourceUtil;
import scip.file.FileApi;
import scip.generater.model.FormDesign.ColumnListDataModel;
import scip.generater.model.GenBaseInfo;
import scip.generater.model.GenFileNameSuffix;
import scip.database.model.entity.DbLinkEntity;
import scip.model.visualJson.analysis.*;
import scip.database.util.DataSourceUtil;
import scip.model.visualJson.config.ConfigModel;
import scip.model.visualJson.props.PropsBeanModel;
import scip.model.visualJson.props.PropsModel;
import scip.util.DateUtil;
import scip.util.JsonUtil;
import scip.util.StringUtil;
import scip.util.XSSEscape;
import scip.util.context.SpringContext;
import lombok.Cleanup;
import org.apache.commons.io.IOUtils;
import org.apache.velocity.Template;
import org.apache.velocity.VelocityContext;
import org.apache.velocity.app.Velocity;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.StringWriter;
import java.sql.SQLException;
import java.util.*;
import java.util.stream.Collectors;

/**
 *
 * 纯表单
 * @author scip
 * @version V1.0.0
 * @copyright scip
 *
 */
public class FormUtil implements CodeGenerateUtil {

	private static FormUtil formUtil = new FormUtil();

	private FormUtil(){

	}

	public static FormUtil getFormUtil(){
		return formUtil;
	}

    private static FileApi fileApi = SpringContext.getBean(FileApi.class);

	//------------------------------------界面----------------------------------
	/**
	 * 界面模板
	 *
	 * @param fileName         文件夹名称
	 * @param downloadCodeForm 文件名称
	 * @param model            模型
	 * @param templatePath     模板路径
	 * @param userInfo         用户
	 * @param configValueUtil  下载路径
	 */
	@Override
	public void htmlTemplates(String fileName, VisualdevEntity entity, DownloadCodeForm downloadCodeForm, FormDataModel model, String templatePath, UserInfo userInfo, ConfigValueUtil configValueUtil, String pKeyName) throws Exception{
		Map<String, Object> map = new HashMap<>(16);
		//formTempJson
		FormDataModel formData = JsonUtil.getJsonToBean(entity.getFormData(), FormDataModel.class);
		List<FieLdsModel> list = JsonUtil.getJsonToList(formData.getFields(), FieLdsModel.class);
		List<TableModel> tablesList = JsonUtil.getJsonToList(entity.getVisualTables(), TableModel.class);
		List<FormAllModel> formAllModel = new ArrayList<>();
		RecursionForm recursionForm = new RecursionForm();
		recursionForm.setTableModelList(tablesList);
		recursionForm.setList(list);
		FormCloumnUtil.recursionForm(recursionForm, formAllModel);

		//form的属性
		List<FormAllModel> mast = formAllModel.stream().filter(t -> FormEnum.mast.getMessage().equals(t.getScipKey())).collect(Collectors.toList());
		List<FormAllModel> table = formAllModel.stream().filter(t -> FormEnum.table.getMessage().equals(t.getScipKey())).collect(Collectors.toList());
		List<FormAllModel> mastTable = formAllModel.stream().filter(t -> FormEnum.mastTable.getMessage().equals(t.getScipKey())).collect(Collectors.toList());

		//form和model
		Template7Model temModel = new Template7Model();
		temModel.setServiceDirectory(fileApi.getPath(FileTypeConstant.CODETEMP));
		temModel.setCreateDate(DateUtil.daFormat(new Date()));
		temModel.setCreateUser(GenBaseInfo.AUTHOR);
		temModel.setCopyright(GenBaseInfo.COPYRIGHT);
		temModel.setClassName(DataControlUtils.captureName(downloadCodeForm.getClassName()));
		temModel.setVersion(GenBaseInfo.VERSION);
		temModel.setDescription(GenBaseInfo.DESCRIPTION);

		//取对应表的别名
		Map<String, String> tableNameRenames = FunctionFormPublicUtil.tableNameRename(downloadCodeForm, tablesList);

		//子表赋值
		List<Map<String, Object>> child = new ArrayList<>();
		for (int i = 0; i < table.size(); i++) {
			FormColumnTableModel childList = table.get(i).getChildList();
			List<FormColumnModel> tableList = childList.getChildList();
			String sClassName = tableNameRenames.get(childList.getTableName());
			for (FormColumnModel columnModel : tableList) {
				FieLdsModel fieLdsModel = columnModel.getFieLdsModel();
				SlotModel slot = fieLdsModel.getSlot();
				if (slot != null) {
					slot.setAppOptions(slot.getOptions());
					fieLdsModel.setSlot(slot);
				}
				List<TemplateJsonModel> templateJsonAll = new ArrayList<>();
				templateJsonAll.addAll(fieLdsModel.getConfig().getTemplateJson());
				List<TemplateJsonModel> templateJsonModelList = JsonUtil.getJsonToList(fieLdsModel.getTemplateJson(), TemplateJsonModel.class);
				templateJsonAll.addAll(templateJsonModelList);
				for (TemplateJsonModel templateJsonModel : templateJsonAll) {
					if (StringUtil.isNotEmpty(templateJsonModel.getRelationField())) {
						String[] fieldList = templateJsonModel.getRelationField().split("-");
						if (fieldList.length > 1) {
							templateJsonModel.setRelationField(sClassName.toLowerCase() + "-" + fieldList[1]);
						}
					}
				}
				for (TemplateJsonModel templateJsonModel : templateJsonModelList) {
					if (StringUtil.isNotEmpty(templateJsonModel.getRelationField())) {
						String[] fieldList = templateJsonModel.getRelationField().split("-");
						if (fieldList.length > 1) {
							templateJsonModel.setRelationField(sClassName.toLowerCase() + "List-" + fieldList[1]);
						}
					}
				}
				fieLdsModel.setTemplateJson(JsonUtil.getObjectToString(templateJsonModelList));
				fieLdsModel.getConfig().setTemplateJson(templateJsonAll);
			}
			childList.setChildList(tableList);
			Map<String, Object> childs = JsonUtil.entityToMap(childList);
			String className = DataControlUtils.captureName(sClassName);
			childs.put("className", className);
			child.add(childs);
		}
		//主表赋值
		for (int i = 0; i < mast.size(); i++) {
			FieLdsModel fieLdsModel = mast.get(i).getFormColumnModel().getFieLdsModel();
			ConfigModel configModel = fieLdsModel.getConfig();
			if (configModel.getDefaultValue() instanceof String) {
				configModel.setValueType("String");
			}
			if (configModel.getDefaultValue() == null) {
				configModel.setValueType("undefined");
			}
			fieLdsModel.setConfig(configModel);
			SlotModel slot = fieLdsModel.getSlot();
			String vmodel = fieLdsModel.getVModel();
			if (slot != null) {
				slot.setAppOptions(slot.getOptions());
				fieLdsModel.setSlot(slot);
			}
			if (StringUtil.isEmpty(vmodel)) {
				mast.remove(i);
				i--;
			}
		}
		mast.stream().forEach(ms->{
			PropsModel propsModel = ms.getFormColumnModel().getFieLdsModel().getProps();
			if (ObjectUtil.isNotEmpty(propsModel)){
				propsModel.setPropsModel(JsonUtil.getJsonToBean(propsModel.getProps(), PropsBeanModel.class));
			}
		});

		//表单子表模型
		List<ColumnListDataModel> formChildList = new ArrayList<>();
		//列表子表数据model
		Map<String, List<FormAllModel>> groupColumnDataMap = mastTable.stream().collect(Collectors.groupingBy(m -> m.getFormMastTableModel().getTable()));
		Iterator<Map.Entry<String,List<FormAllModel>>> entries = groupColumnDataMap.entrySet().iterator();
		while (entries.hasNext()){
			Map.Entry<String, List<FormAllModel>> formEntries = entries.next();
			Map<String, Object> objectMap = new HashMap<>();
			String className = DataControlUtils.captureName(tableNameRenames.get(formEntries.getKey()));
			ColumnListDataModel columnListDataModel =new ColumnListDataModel();
			columnListDataModel.setModelName(className);
			columnListDataModel.setModelUpName(DataControlUtils.captureName(className));
			columnListDataModel.setModelLowName(DataControlUtils.initialLowercase(className));
			List<FormAllModel> allModels = formEntries.getValue();
			allModels.stream().forEach(m->{
				String vModel = m.getFormMastTableModel().getField();
				m.getFormMastTableModel().getMastTable().getFieLdsModel().setVModel(vModel);
			});
			List<String> fields = allModels.stream().map(m ->
					m.getFormMastTableModel().getField()).collect(Collectors.toList());
			columnListDataModel.setFieldList(fields);
			columnListDataModel.setFieLdsModelList(allModels.stream().map(al->al.getFormMastTableModel()).collect(Collectors.toList()));
			columnListDataModel.setTableName(formEntries.getKey());
			formChildList.add(columnListDataModel);
			List<FormColumnModel> children = formEntries.getValue().stream().map(allModel -> allModel.getFormMastTableModel().getMastTable()).collect(Collectors.toList());

			FormColumnTableModel formColumnTableModel = new FormColumnTableModel();
			formColumnTableModel.setChildList(children);
			objectMap.put("children", formColumnTableModel);
			objectMap.put("genInfo", temModel);
			objectMap.put("package", GenBaseInfo.PACKAGE_NAME);
			objectMap.put("module", model.getAreasName());
			objectMap.put("className", className);
			objectMap.put("isMast","mast");
			childrenTemplates(fileApi.getLocalBasePath() + model.getServiceDirectory() + fileName, objectMap, templatePath, className, downloadCodeForm.getClassName());
		}
		//子表model
		for (int i = 0; i < table.size(); i++) {
			FormColumnTableModel childList = table.get(i).getChildList();
			Map<String, Object> objectMap = JsonUtil.entityToMap(childList);
			String className = DataControlUtils.captureName(tableNameRenames.get(childList.getTableName()));
			objectMap.put("children", childList);
			objectMap.put("genInfo", temModel);
			objectMap.put("package", GenBaseInfo.PACKAGE_NAME);
			objectMap.put("module", model.getAreasName());
			objectMap.put("className", className);
			childrenTemplates(fileApi.getLocalBasePath() + model.getServiceDirectory() + fileName, objectMap, templatePath, className, downloadCodeForm.getClassName());
		}

		//界面
		map.put("module", downloadCodeForm.getModule());
		map.put("className", DataControlUtils.captureName(model.getClassName()));
		map.put("formRef", model.getFormRef());
		map.put("formModel", model.getFormModel());
		map.put("size", model.getSize());
		map.put("labelPosition", model.getLabelPosition());
		map.put("generalWidth",model.getGeneralWidth());
		map.put("formStyle",model.getFormStyle());
		map.put("labelWidth", model.getLabelWidth());
		map.put("formRules", model.getFormRules());
		map.put("gutter", model.getGutter());
		map.put("disabled", model.getDisabled());
		map.put("span", model.getSpan());
		map.put("formBtns", model.getFormBtns());
		map.put("idGlobal", model.getIdGlobal());
		map.put("popupType", model.getPopupType());
		map.put("form", formAllModel);
		map.put("fullScreenWidth",model.getFullScreenWidth());
		map.put("groupColumnDataMap", groupColumnDataMap);
		map.put("genInfo", temModel);
		map.put("modelName", model.getClassName());
		map.put("package", GenBaseInfo.PACKAGE_NAME);
		map.put("formModelName",entity.getFullName());
		//共用
		map.put("children", child);
		map.put("fields", mast);
		map.put("mastTable",mastTable);
		map.put("columnChildren",formChildList);
		pKeyName = pKeyName.toLowerCase().trim().replaceAll("f_", "");
		map.put("pKeyName", pKeyName);
		String modelPathName = downloadCodeForm.getClassName().toLowerCase();
		map.put("modelPathName",modelPathName);
		map.put("formModelName",entity.getFullName());
		htmlTemplates(fileApi.getLocalBasePath() + model.getServiceDirectory() + fileName, map, templatePath);

	}

	/**
	 * 获取文件名
	 *
	 * @param path      路径
	 * @param template  模板名称
	 * @param className 文件名称
	 * @return
	 */
	private static String getFileName(String path, String template, String className) {
		String modelPath = XSSEscape.escapePath(path + File.separator + "java" + File.separator + "model" + File.separator + className.toLowerCase());
		String htmlPath = XSSEscape.escapePath(path + File.separator + "html" + File.separator + "web"+ File.separator + className.toLowerCase());
		File htmlfile = new File(htmlPath);
		File modelfile = new File(modelPath);
		if (!htmlfile.exists()) {
			htmlfile.mkdirs();
		}
		if (!modelfile.exists()) {
			modelfile.mkdirs();
		}
		if (template.contains("index.vue.vm")) {
			className = "index";
			return htmlPath + File.separator + className + ".vue";
		}
		if (template.contains("CrForm.java.vm")) {
			return modelPath + File.separator + className + "CrForm.java";
		}
		return null;
	}

	/**
	 * 界面的模板
	 *
	 * @param template 模板集合
	 * @return
	 */
	private static List<String> getTemplates(String template) {
		List<String> templates = new ArrayList<>();
		templates.add(template + File.separator + "html" + File.separator + "index.vue.vm");
		templates.add(template + File.separator + "java" + File.separator + "CrForm.java.vm");
		return templates;
	}

	/**
	 * 渲染html模板
	 *
	 * @param path         路径
	 * @param object       模板数据
	 * @param templatePath 模板路径
	 */
	private static void htmlTemplates(String path, Map<String, Object> object, String templatePath) throws Exception{
		List<String> templates = getTemplates(templatePath);
		//界面模板
		VelocityContext context = new VelocityContext();
		context.put("context", object);
		for (String template : templates) {
			try {
				// 渲染模板
				@Cleanup StringWriter sw = new StringWriter();
				Template tpl = Velocity.getTemplate(template, Constants.UTF_8);
				tpl.merge(context, sw);
				String className = object.get("className").toString();
				String fileNames = getFileName(path, template, className);
				if (fileNames != null) {
					File file = new File(scip.util.XSSEscape.escapePath(fileNames));
					if (!file.exists()) {
						file.createNewFile();
					}
					@Cleanup FileOutputStream fos = new FileOutputStream(file);
					IOUtils.write(sw.toString(), fos, Constants.UTF_8);
					IOUtils.closeQuietly(sw);
					IOUtils.closeQuietly(fos);
				}
			} catch (IOException e) {
				e.printStackTrace();
				System.out.println("渲染模板失败，表名：" + e);
			}
		}
	}

	/**
	 * 渲染html模板
	 *
	 * @param path         路径
	 * @param object       模板数据
	 * @param templatePath 模板路径
	 */
	private static void childrenTemplates(String path, Map<String, Object> object, String templatePath, String className, String model) throws Exception{
		List<String> templates = new ArrayList<>();
		templates.add(templatePath + File.separator + "java" + File.separator + "Model.java.vm");
		//界面模板
		VelocityContext context = new VelocityContext();
		context.put("context", object);
		for (String template : templates) {
			try {
				// 渲染模板
				@Cleanup StringWriter sw = new StringWriter();
				Template tpl = Velocity.getTemplate(template, Constants.UTF_8);
				tpl.merge(context, sw);
				String dirNames = path + File.separator + "java" + File.separator + "model" + File.separator + model.toLowerCase();
				String fileNames = dirNames + File.separator + className + "Model.java";
				if (fileNames != null) {
					File file = new File(scip.util.XSSEscape.escapePath(fileNames));
					if (!file.exists()) {
						File dirFile = new File(scip.util.XSSEscape.escapePath(dirNames));
						if (!dirFile.exists()) {
							dirFile.mkdirs();
						}
						file.createNewFile();
					}
					@Cleanup FileOutputStream fos = new FileOutputStream(file);
					IOUtils.write(sw.toString(), fos, Constants.UTF_8);
					IOUtils.closeQuietly(sw);
					IOUtils.closeQuietly(fos);
				}
			} catch (IOException e) {
				e.printStackTrace();
				System.out.println("渲染模板失败，表名：" + e);
			}
		}
	}
	//-------------------------代码----------------------------------

	/**
	 * 生成主表
	 *
	 * @param dataSourceUtil   数据源
	 * @param path             路径
	 * @param fileName         文件夹名称
	 * @param downloadCodeForm 文件名称
	 * @param entity           实体
	 * @param userInfo         用户
	 * @param configValueUtil  下载路径
	 */
	private static void setCode(DataSourceUtil dataSourceUtil, String path, String fileName, String templatePath, DownloadCodeForm downloadCodeForm, VisualdevEntity entity, UserInfo userInfo, ConfigValueUtil configValueUtil, DbLinkEntity linkEntity) throws SQLException {
		//tableJson
		List<TableModel> tableModelList = JsonUtil.getJsonToList(entity.getVisualTables(), TableModel.class);
		Map<String, Object> columndata = new HashMap<>(16);
		Template7Model model = new Template7Model();
		model.setTableName(downloadCodeForm.getClassName());
		model.setClassName(DataControlUtils.captureName(downloadCodeForm.getClassName()));
		model.setServiceDirectory(fileApi.getPath(FileTypeConstant.CODETEMP));
		model.setCreateDate(DateUtil.daFormat(new Date()));
		model.setCreateUser(GenBaseInfo.AUTHOR);
		model.setCopyright(GenBaseInfo.COPYRIGHT);
		model.setDescription(downloadCodeForm.getDescription());

		//formTempJson
		FormDataModel formData = JsonUtil.getJsonToBean(entity.getFormData(), FormDataModel.class);
		List<FieLdsModel> list = JsonUtil.getJsonToList(formData.getFields(), FieLdsModel.class);
		List<FormAllModel> formAllModel = new ArrayList<>();
		RecursionForm recursionForm = new RecursionForm();
		recursionForm.setTableModelList(JsonUtil.getJsonToList(entity.getVisualTables(), TableModel.class));
		recursionForm.setList(list);
		FormCloumnUtil.recursionForm(recursionForm, formAllModel);
		//主表数据
		List<FormAllModel> mast = formAllModel.stream().filter(t -> FormEnum.mast.getMessage().equals(t.getScipKey())).collect(Collectors.toList());
		List<FormAllModel> table = formAllModel.stream().filter(t -> FormEnum.table.getMessage().equals(t.getScipKey())).collect(Collectors.toList());
		List<FormAllModel> mastTable = formAllModel.stream().filter(t -> FormEnum.mastTable.getMessage().equals(t.getScipKey())).collect(Collectors.toList());

		//列表子表数据model
		Map<String, List<FormAllModel>> groupColumnDataMap = mastTable.stream().collect(Collectors.groupingBy(m -> m.getFormMastTableModel().getTable()));
		//取对应表的别名
		Map<String, String> tableNameRenames = FunctionFormPublicUtil.tableNameRename(downloadCodeForm, tableModelList);
		//表单子表模型
		List<ColumnListDataModel> formChildList = new ArrayList<>();
		//列表子表数据model
		Iterator<Map.Entry<String,List<FormAllModel>>> entries = groupColumnDataMap.entrySet().iterator();
		while (entries.hasNext()) {
			Map.Entry<String, List<FormAllModel>> formEntries = entries.next();
			String className = DataControlUtils.captureName(tableNameRenames.get(formEntries.getKey()));
			ColumnListDataModel columnListDataModel =new ColumnListDataModel();
			columnListDataModel.setModelName(className);
			columnListDataModel.setModelUpName(DataControlUtils.captureName(className));
			columnListDataModel.setModelLowName(DataControlUtils.initialLowercase(className));
			List<FormAllModel> allModels = formEntries.getValue();
			List<String> fields = allModels.stream().map(m ->
					m.getFormMastTableModel().getField()).collect(Collectors.toList());
			columnListDataModel.setFieldList(fields);
			columnListDataModel.setFieLdsModelList(allModels.stream().map(al->al.getFormMastTableModel()).collect(Collectors.toList()));
			columnListDataModel.setTableName(formEntries.getKey());
			formChildList.add(columnListDataModel);
		}
		formChildList.stream().forEach(f->{
			TableModel tableModel = tableModelList.stream().filter(t -> t.getTable().equalsIgnoreCase(f.getTableName())).findFirst().orElse(null);
			if (ObjectUtil.isNotEmpty(tableModel)){
				f.setMainKey(tableModel.getRelationField());
				f.setRelationField(tableModel.getTableField());
				f.setMainUpKey(DataControlUtils.captureName(tableModel.getRelationField()));
				f.setRelationUpField(DataControlUtils.captureName(tableModel.getTableField()));
			}
		});

		//主表的字段
		Optional<TableModel> first = tableModelList.stream().filter(t -> "1".equals(t.getTypeId())).findFirst();
		if(!first.isPresent()){
			throw new SQLException(MsgCode.COD001.get());
		}
		String tableName = first.get().getTable();
		String billNo = "";
		List<FieLdsModel> system = new ArrayList<>();
		for (int i = 0; i < mast.size(); i++) {
			FormAllModel mastModel = mast.get(i);
			FieLdsModel fieLdsModel = mastModel.getFormColumnModel().getFieLdsModel();
			PropsModel propsModel = fieLdsModel.getProps();
			if (StringUtil.isNotEmpty(fieLdsModel.getVModel())) {
				if (propsModel != null) {
					PropsBeanModel props = JsonUtil.getJsonToBean(propsModel.getProps(), PropsBeanModel.class);
					propsModel.setPropsModel(props);
				}
				fieLdsModel.setProps(propsModel);
				system.add(fieLdsModel);
			}
		}

		//列表子表
		List<FieLdsModel> childSystem = new ArrayList<>();
		for (int i = 0; i < mastTable.size(); i++) {
			FormAllModel mastModel = mastTable.get(i);
			FieLdsModel fieLdsModel = mastModel.getFormMastTableModel().getMastTable().getFieLdsModel();
			PropsModel propsModel = fieLdsModel.getProps();
			String vModel= fieLdsModel.getVModel();
			if (StringUtil.isNotEmpty(vModel)) {
				if (propsModel != null) {
					PropsBeanModel props = JsonUtil.getJsonToBean(propsModel.getProps(), PropsBeanModel.class);
					propsModel.setPropsModel(props);
				}
				fieLdsModel.setVModel(vModel.substring(vModel.lastIndexOf("scip_")).replace("scip_",""));
				fieLdsModel.setProps(propsModel);
				childSystem.add(fieLdsModel);
			}
		}

		//获取主表主键
		String pKeyName = VisualUtils.getpKey(linkEntity, tableName).toLowerCase().trim().replaceAll("f_", "");
		//子表的属性
		List<Map<String, Object>> child = new ArrayList<>();
		for (int i = 0; i < table.size(); i++) {
			FormColumnTableModel childList = table.get(i).getChildList();
			String className = DataControlUtils.captureName(tableNameRenames.get(childList.getTableName()));
			Map<String, Object> childs = JsonUtil.entityToMap(childList);
			Optional<TableModel> first1 = tableModelList.stream().filter(t -> t.getTable().equals(childList.getTableName())).findFirst();
			if(!first1.isPresent()){
				throw new SQLException(MsgCode.COD001.get());
			}
			TableModel tableModel = first1.get();
			//获取主表主键
			String chidKeyName = VisualUtils.getpKey(linkEntity, tableModel.getTable());
			String tableField = tableModel.getTableField().trim().replaceAll(":\"f_", ":\"");
			childs.put("tableField", tableField);
			String relationField = tableModel.getRelationField().trim().replaceAll(":\"f_", ":\"");
			childs.put("relationField", relationField);
			childs.put("className", className);
			String keyName = chidKeyName.trim().toLowerCase().replaceAll("f_", "");
			childs.put("chidKeyName", keyName);
			child.add(childs);
		}
		//后台
		columndata.put("module", downloadCodeForm.getModule());
		columndata.put("genInfo", model);
		columndata.put("modelName", model.getClassName());
		columndata.put("typeId", 1);
		columndata.put("system", system);
		columndata.put("childSystem",childSystem);
		columndata.put("child", child);
		columndata.put("billNo", billNo);
		columndata.put("pKeyName", pKeyName);
		columndata.put("fieldsSize",system.size());
		columndata.put("main",true);
		columndata.put("mast",mast);
		columndata.put("childtable",table);
		columndata.put("mastTable",mastTable);
		columndata.put("groupColumnDataMap",groupColumnDataMap);
		columndata.put("columnChildren",formChildList);
		//雪花
		columndata.put("snowflake",formData.getPrimaryKeyPolicy()==1);
		//数据源
		if (linkEntity != null){
			columndata.put("DS",linkEntity.getFullName());
		}
		CustomGenerator mpg = new CustomGenerator(columndata);
		// 全局配置
		GlobalConfig gc = new GlobalConfig();
		gc.setFileOverride(true);
		// 不需要ActiveRecord特性的请改为false
		gc.setActiveRecord(false);
		// XML 二级缓存
		gc.setEnableCache(false);
		// XML ResultMap
		gc.setBaseResultMap(false);
		// XML columList
		gc.setBaseColumnList(false);
		gc.setAuthor(userInfo.getUserName() + "/" + userInfo.getUserAccount());
		gc.setOpen(false);

		// 自定义文件命名，注意 %s 会自动填充表实体属性！
		gc.setEntityName(model.getClassName() + GenFileNameSuffix.ENTITY);
		gc.setMapperName(model.getClassName() + GenFileNameSuffix.MAPPER);
		gc.setXmlName(model.getClassName() + GenFileNameSuffix.MAPPER_XML);
		gc.setServiceName(model.getClassName() + GenFileNameSuffix.SERVICE);
		gc.setServiceImplName(model.getClassName() + GenFileNameSuffix.SERVICEIMPL);
		gc.setControllerName(model.getClassName() + GenFileNameSuffix.CONTROLLER);
		mpg.setGlobalConfig(gc);

		// 数据源配置
		DataSourceConfig dsc = SourceUtil.dbConfig(TenantDataSourceUtil.getTenantSchema(), linkEntity);
		if (dsc.getDbType().getDb().equalsIgnoreCase(DbType.ORACLE.getDb()) || dsc.getDbType().getDb().equalsIgnoreCase(DbType.KINGBASE_ES.getDb())) {
			String schema = linkEntity != null ? linkEntity.getUserName() : dataSourceUtil.getUserName();
			//oracle kingBase 默认 schema=username
			dsc.setSchemaName(schema);
		}
		mpg.setDataSource(dsc);

		// 策略配置
		StrategyConfig strategy = new StrategyConfig();
		strategy.setEntityLombokModel(true);
		// 表名生成策略
		strategy.setNaming(NamingStrategy.underline_to_camel);
		// 需要生成的表
		strategy.setInclude(tableName);
		strategy.setRestControllerStyle(true);
		mpg.setStrategy(strategy);

		// 包配置
		PackageConfig pc = new PackageConfig();
		pc.setParent(GenBaseInfo.PACKAGE_NAME);
		mpg.setPackageInfo(pc);


		// 自定义配置
		InjectionConfig cfg = new InjectionConfig() {
			@Override
			public void initMap() {
				// to do nothing
			}
		};
		List<FileOutConfig> focList = new ArrayList<>();
		String javaPath = fileApi.getLocalBasePath() + model.getServiceDirectory();
		focList.add(new FileOutConfig(templatePath + File.separator + "java" + File.separator + "Controller.java.vm") {
			@Override
			public String outputFile(TableInfo tableInfo) {
				return javaPath + fileName + File.separator + "java" + File.separator + "controller" + File.separator + tableInfo.getControllerName() + StringPool.DOT_JAVA;
			}
		});
		focList.add(new FileOutConfig(templatePath + File.separator + "java" + File.separator + "Entity.java.vm") {
			@Override
			public String outputFile(TableInfo tableInfo) {
				List<TableField> fieldAll = tableInfo.getFields();
				TableField mainTableField = fieldAll.stream().filter(tableField -> tableField.isKeyFlag()).findFirst().orElse(null);
				fieldAll=fieldAll.stream().filter(DataControlUtils.distinctByKey(t->t.getName())).collect(Collectors.toList());
				if(mainTableField != null){
					fieldAll.stream().filter(tableField -> tableField.getName().equals(mainTableField.getName())).forEach(t->t.setKeyFlag(mainTableField.isKeyFlag()));
				}
				for (TableField field : fieldAll) {
					String name = field.getName().toLowerCase().replaceAll("f_", "");
					field.setPropertyName(CaseFormat.LOWER_UNDERSCORE.to(CaseFormat.LOWER_CAMEL, name));
				}
				tableInfo.setFields(fieldAll);
				return javaPath + fileName + File.separator + "java" + File.separator + "entity" + File.separator + tableInfo.getEntityName() + StringPool.DOT_JAVA;
			}
		});

		focList.add(new FileOutConfig(templatePath + File.separator + "java" + File.separator + "Mapper.java.vm") {
			@Override
			public String outputFile(TableInfo tableInfo) {
				return javaPath + fileName + File.separator + "java" + File.separator + "mapper" + File.separator + tableInfo.getMapperName() + StringPool.DOT_JAVA;
			}
		});
		focList.add(new FileOutConfig(templatePath + File.separator + "java" + File.separator + "Mapper.xml.vm") {
			@Override
			public String outputFile(TableInfo tableInfo) {
				return javaPath + fileName + File.separator + "resources" + File.separator + "mapper" + File.separator + tableInfo.getMapperName() + StringPool.DOT_XML;
			}
		});
		focList.add(new FileOutConfig(templatePath + File.separator + "java" + File.separator + "Service.java.vm") {
			@Override
			public String outputFile(TableInfo tableInfo) {
				return javaPath + fileName + File.separator + "java" + File.separator + "service" + File.separator + tableInfo.getServiceName() + StringPool.DOT_JAVA;
			}
		});
		focList.add(new FileOutConfig(templatePath + File.separator + "java" + File.separator + "ServiceImpl.java.vm") {
			@Override
			public String outputFile(TableInfo tableInfo) {
				return javaPath + fileName + File.separator + "java" + File.separator + "service" + File.separator + "impl" + File.separator + tableInfo.getServiceImplName() + StringPool.DOT_JAVA;
			}
		});
		cfg.setFileOutConfigList(focList);
		mpg.setTemplate(new TemplateConfig().setXml(null).setMapper(null).setController(null).setEntity(null).setService(null).setServiceImpl(null));
		mpg.setCfg(cfg);
		// 执行生成
		mpg.execute(path);
	}

	/**
	 * 生成子表
	 *
	 * @param modelName       模块
	 * @param dataSourceUtil  数据源
	 * @param path            路径
	 * @param fileName        文件夹名称
	 * @param className       文件名称
	 * @param table           子表
	 * @param userInfo        用户
	 * @param configValueUtil 下载路径
	 */
	private static void childTable(DataSourceUtil dataSourceUtil, String path, String fileName, String templatePath, String modelName, String className, String table, UserInfo userInfo, ConfigValueUtil configValueUtil, DbLinkEntity linkEntity) {
		Map<String, Object> columndata = new HashMap<>(16);

		Template7Model model = new Template7Model();
		model.setClassName(table);
		model.setServiceDirectory(fileApi.getPath(FileTypeConstant.CODETEMP));
		model.setCreateDate(DateUtil.daFormat(new Date()));
		model.setCreateUser(GenBaseInfo.AUTHOR);
		model.setCopyright(GenBaseInfo.COPYRIGHT);
		model.setDescription(table);
		//数据源
		if (ObjectUtil.isNotEmpty(linkEntity)){
			columndata.put("DS",linkEntity.getFullName());
		}
		columndata.put("genInfo", model);
		CustomGenerator mpg = new CustomGenerator(columndata);
		// 全局配置
		GlobalConfig gc = new GlobalConfig();
		gc.setFileOverride(true);
		// 不需要ActiveRecord特性的请改为false
		gc.setActiveRecord(false);
		// XML 二级缓存
		gc.setEnableCache(false);
		// XML ResultMap
		gc.setBaseResultMap(false);
		// XML columList
		gc.setBaseColumnList(false);
		gc.setAuthor(model.getCreateUser());
		gc.setOpen(false);

		// 自定义文件命名，注意 %s 会自动填充表实体属性！
		gc.setEntityName(className + GenFileNameSuffix.ENTITY);
		gc.setMapperName(className + GenFileNameSuffix.MAPPER);
		gc.setXmlName(className + GenFileNameSuffix.MAPPER_XML);
		gc.setServiceName(className + GenFileNameSuffix.SERVICE);
		gc.setServiceImplName(className + GenFileNameSuffix.SERVICEIMPL);
		mpg.setGlobalConfig(gc);

		// 数据源配置
		DataSourceConfig dsc = SourceUtil.dbConfig(TenantDataSourceUtil.getTenantSchema(), linkEntity);
		if (dsc.getDbType().getDb().equalsIgnoreCase(DbType.ORACLE.getDb()) || dsc.getDbType().getDb().equalsIgnoreCase(DbType.KINGBASE_ES.getDb())) {
			String schema = linkEntity != null ? linkEntity.getUserName() : dataSourceUtil.getUserName();
			//oracle 默认 schema=username
			dsc.setSchemaName(schema);
		}
		mpg.setDataSource(dsc);

		// 策略配置
		StrategyConfig strategy = new StrategyConfig();
		strategy.setEntityLombokModel(true);
		// 表名生成策略
		strategy.setNaming(NamingStrategy.underline_to_camel);
		// 需要生成的表
		strategy.setInclude(table);
		strategy.setRestControllerStyle(true);
		mpg.setStrategy(strategy);

		// 包配置
		PackageConfig pc = new PackageConfig();
		pc.setParent(GenBaseInfo.PACKAGE_NAME);
		mpg.setPackageInfo(pc);

		// 自定义配置
		InjectionConfig cfg = new InjectionConfig() {
			@Override
			public void initMap() {
				// to do nothing
			}
		};
		List<FileOutConfig> focList = new ArrayList<>();
		String javaPath = fileApi.getLocalBasePath() + model.getServiceDirectory();
		focList.add(new FileOutConfig(templatePath + File.separator + "java" + File.separator + "Entity.java.vm") {
			@Override
			public String outputFile(TableInfo tableInfo) {
				List<TableField> fieldAll = tableInfo.getFields();
				TableField mainTableField = fieldAll.stream().filter(tableField -> tableField.isKeyFlag()).findFirst().orElse(null);
				fieldAll=fieldAll.stream().filter(DataControlUtils.distinctByKey(t->t.getName())).collect(Collectors.toList());
				if(mainTableField != null){
					fieldAll.stream().filter(tableField -> tableField.getName().equals(mainTableField.getName())).forEach(t->t.setKeyFlag(mainTableField.isKeyFlag()));
				}
				for (TableField field : fieldAll) {
					String name = field.getName().toLowerCase().replaceAll("f_", "");
					field.setPropertyName(CaseFormat.LOWER_UNDERSCORE.to(CaseFormat.LOWER_CAMEL, name));
				}
				tableInfo.setFields(fieldAll);
				return javaPath + fileName + File.separator + "java" + File.separator + "entity" + File.separator + tableInfo.getEntityName() + StringPool.DOT_JAVA;
			}
		});
		focList.add(new FileOutConfig(templatePath + File.separator + "java" + File.separator + "Mapper.java.vm") {
			@Override
			public String outputFile(TableInfo tableInfo) {
				return javaPath + fileName + File.separator + "java" + File.separator + "mapper" + File.separator + tableInfo.getMapperName() + StringPool.DOT_JAVA;
			}
		});
		focList.add(new FileOutConfig(templatePath + File.separator + "java" + File.separator + "Mapper.xml.vm") {
			@Override
			public String outputFile(TableInfo tableInfo) {
				return javaPath + fileName + File.separator + "resources" + File.separator + "mapper" + File.separator + tableInfo.getMapperName() + StringPool.DOT_XML;
			}
		});
		focList.add(new FileOutConfig(templatePath + File.separator + "java" + File.separator + "Service.java.vm") {
			@Override
			public String outputFile(TableInfo tableInfo) {
				return javaPath + fileName + File.separator + "java" + File.separator + "service" + File.separator + tableInfo.getServiceName() + StringPool.DOT_JAVA;
			}
		});
		focList.add(new FileOutConfig(templatePath + File.separator + "java" + File.separator + "ServiceImpl.java.vm") {
			@Override
			public String outputFile(TableInfo tableInfo) {
				return javaPath + fileName + File.separator + "java" + File.separator + "service" + File.separator + "impl" + File.separator + tableInfo.getServiceImplName() + StringPool.DOT_JAVA;
			}
		});
		cfg.setFileOutConfigList(focList);
		mpg.setTemplate(new TemplateConfig().setXml(null).setMapper(null).setController(null).setEntity(null).setService(null).setServiceImpl(null));
		mpg.setCfg(cfg);
		// 执行生成
		mpg.execute(path);
	}

	/**
	 * 生成表集合
	 *
	 * @param entity           实体
	 * @param dataSourceUtil   数据源
	 * @param fileName         文件夹名称
	 * @param downloadCodeForm 文件名称
	 * @param userInfo         用户
	 * @param configValueUtil  下载路径
	 */
	@Override
	public  void generate(VisualdevEntity entity, DataSourceUtil dataSourceUtil, String fileName, String templatePath, DownloadCodeForm downloadCodeForm, UserInfo userInfo, ConfigValueUtil configValueUtil, DbLinkEntity linkEntity) throws SQLException {
		List<TableModel> list = JsonUtil.getJsonToList(entity.getVisualTables(), TableModel.class);
		//生成代码
		int i = 0;
		for (TableModel model : list) {
			if ("1".equals(model.getTypeId())) {
				setCode(dataSourceUtil, fileApi.getLocalBasePath() + fileApi.getPath(FileTypeConstant.TEMPLATECODEPATH), fileName, templatePath, downloadCodeForm, entity, userInfo, configValueUtil, linkEntity);
			} else if ("0".equals(model.getTypeId())) {
				String name = downloadCodeForm.getSubClassName().split(",")[i];
				String className = DataControlUtils.captureName(name);
				childTable(dataSourceUtil, fileApi.getLocalBasePath() + fileApi.getPath(FileTypeConstant.TEMPLATECODEPATH), fileName, templatePath, downloadCodeForm.getModule(), className, model.getTable(), userInfo, configValueUtil, linkEntity);
				i++;
			}
		}
	}


}
