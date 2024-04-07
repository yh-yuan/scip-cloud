package scip.generater.service.impl;

import cn.hutool.core.io.FileUtil;
import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.google.common.base.CaseFormat;
import org.apache.dubbo.config.annotation.DubboReference;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import org.springframework.util.ObjectUtils;
import scip.base.DataSourceApi;
import scip.base.UserInfo;
import scip.base.entity.VisualdevEntity;
import scip.base.mapper.VisualdevMapper;
import scip.base.model.ColumnDataModel;
import scip.base.model.DownloadCodeForm;
import scip.base.service.VisualdevService;
import scip.base.util.VisualUtils;
import scip.base.util.genUtil.app.AppGenModel;
import scip.base.util.genUtil.app.AppGenUtil;
import scip.base.util.genUtil.custom.VelocityEnum;
import scip.base.util.genUtil.functionForm.CodeGenerateUtil;
import scip.base.util.genUtil.workFlow.WorkGenModel;
import scip.base.util.genUtil.workFlow.WorkGenUtil;
import scip.config.ConfigValueUtil;
import scip.constant.FileTypeConstant;
import scip.database.model.entity.DbLinkEntity;
import scip.database.util.DataSourceUtil;
import scip.file.FileApi;
import scip.file.FileUploadApi;
import scip.generater.factory.CodeGenerateFactory;
import scip.generater.service.VisualdevGenService;
import scip.model.FileListVO;
import scip.model.upload.UploadFileModel;
import scip.model.visualJson.FieLdsModel;
import scip.model.visualJson.FormDataModel;
import scip.model.visualJson.TableModel;
import scip.provider.file.FileUploadProvider;
import scip.util.JsonUtil;
import scip.util.StringUtil;
import scip.util.UserProvider;

import java.util.*;

/**
 * 可视化开发功能表
 *
 * @author scip
 * @version V1.0.0
 * @copyright scip
 *
 */
@Service
public class VisualdevGenServiceImpl extends ServiceImpl<VisualdevMapper, VisualdevEntity> implements VisualdevGenService {


    @Autowired
    private FileUploadApi fileUploadApi;
    @Autowired
    private UserProvider userProvider;
    @Autowired
    private DataSourceUtil dataSourceUtil;
    @Autowired
    private DataSourceApi dataSourceApi;
    @Autowired
    private VisualdevService visualdevService;
    @Autowired
    private FileApi fileApi;
    @DubboReference
    private FileUploadProvider fileUploadProvider;
    @Autowired
    private ConfigValueUtil configValueUtil;
    @Autowired
    private CodeGenerateFactory CodeGenerateFactory;

    @Override
    public String codeGengerate(String id, DownloadCodeForm downloadCodeForm) throws Exception {
        UserInfo userInfo = userProvider.get();
        VisualdevEntity entity = visualdevService.getInfo(id);
        DbLinkEntity linkEntity = null;
        if (!ObjectUtils.isEmpty(entity) && !ObjectUtils.isEmpty(entity.getDbLinkId())) {
            linkEntity = dataSourceApi.getInfo(entity.getDbLinkId());
        }
        if (entity != null) {
            if (!StringUtil.isEmpty(entity.getVisualTables())) {
                FormDataModel model = JsonUtil.getJsonToBean(entity.getFormData(), FormDataModel.class);
                model.setModule(downloadCodeForm.getModule());
                model.setClassName(downloadCodeForm.getClassName());
                model.setAreasName(downloadCodeForm.getModule());
                model.setServiceDirectory(fileApi.getPath(FileTypeConstant.CODETEMP));

                List<FieLdsModel> filterFeildList = JsonUtil.getJsonToList(model.getFields(), FieLdsModel.class);
                model.setFields(JSON.toJSONString(filterFeildList));

                String fileName = entity.getFullName() + System.currentTimeMillis();
                //初始化模板
                String templatecodepath = fileApi.getLocalBasePath() + fileApi.getPath(FileTypeConstant.TEMPLATECODEPATH);
                VelocityEnum.init.initVelocity(templatecodepath);

                List<TableModel> list = JsonUtil.getJsonToList(entity.getVisualTables(), TableModel.class);
                //获取主表
                String mainTable = list.get(0).getTable();
                //获取主键
                String pKeyName = VisualUtils.getpKey(linkEntity, mainTable).toLowerCase().trim().replaceAll("f_", "");

                //获取其他子表的主键
                Map<String, Object> childpKeyMap = new HashMap<>(16);
                for (TableModel tableModel : list) {
                    String childKey = VisualUtils.getpKey(linkEntity, tableModel.getTable());
                    if (childKey.length() > 2) {
                        if ("f_".equals(childKey.substring(0, 2).toLowerCase())) {
                            childKey = childKey.substring(2);
                        }
                    }
                    childpKeyMap.put(tableModel.getTable(), childKey);
                }
                //判断子表名称
                List<String> childTb = new ArrayList();
                if (!StringUtil.isEmpty(downloadCodeForm.getSubClassName())) {
                    childTb = Arrays.asList(downloadCodeForm.getSubClassName().split(","));
                }

                Set<String> set = new HashSet<>(childTb);
                boolean result = childTb.size() == set.size() ? true : false;
                if (!result) {
                    return "名称不能重复";
                }
                String folder = fileApi.getPath(FileTypeConstant.TEMPLATECODEPATH);
                if (entity.getType() == 3) {
                    //工作流生成器
                    downloadCodeForm.setModule("form");
                    String templatePath = "TemplateCode1";
                    WorkGenModel workGenModel = new WorkGenModel();
                    workGenModel.setEntity(entity);
                    String keyName = CaseFormat.LOWER_UNDERSCORE.to(CaseFormat.LOWER_CAMEL, pKeyName);
                    workGenModel.setPKeyName(keyName);
                    workGenModel.setServiceDirectory(fileApi.getLocalBasePath() + fileApi.getPath(FileTypeConstant.CODETEMP));
                    workGenModel.setTemplateCodePath(fileApi.getLocalBasePath() + folder);
                    List<FileListVO> fileList = fileUploadProvider.getVisualList(folder + templatePath + "/");
                    for (FileListVO fileListVO : fileList) {
                        String[] split = fileListVO.getFileName().split("/");
                        String filePath = templatecodepath + templatePath + "/" + split[split.length - 2] + "/";
                        String folderName = folder + templatePath + "/" + split[split.length - 2] + "/";
                        String objectName = split[split.length - 1];
                        UploadFileModel uploadFileModel = new UploadFileModel(filePath, folderName, objectName);
                        byte[] fileByte = fileUploadApi.downFileByte(uploadFileModel);
                        FileUtil.writeBytes(fileByte, filePath + objectName);
                    }
                    workGenModel.setDownloadCodeForm(downloadCodeForm);
                    workGenModel.setUserInfo(userInfo);
                    workGenModel.setTemplatePath(templatePath);
                    workGenModel.setFileName(fileName);
                    workGenModel.setLinkEntity(linkEntity);
                    workGenModel.setDataSourceUtil(dataSourceUtil);
                    workGenModel.setModel(model);
                    WorkGenUtil workGenUtil = new WorkGenUtil();
                    workGenUtil.generate(workGenModel);
                    workGenUtil.htmlTemplates(workGenModel);
                }
                String templatesPath = null ;
                if (entity.getType() == 4 ) {
                    switch (entity.getWebType()){
                        case 1:
                            templatesPath = entity.getEnableFlow() == 1 ? "TemplateCode5" : "TemplateCode4";
                            break;
                        case 2:
                            templatesPath = entity.getEnableFlow() == 1 ? "TemplateCode3" : "TemplateCode2";
                            break;
                        case 3:
                            templatesPath = "TemplateCode3";
                        default:
                            break;
                    }

                    List<FileListVO> fileList = fileUploadProvider.getVisualList(folder + templatesPath + "/");
                    for (FileListVO fileListVO : fileList) {
                        String[] split = fileListVO.getFileName().split("/");
                        String filePath = templatecodepath + templatesPath + "/" + split[split.length - 2] + "/";
                        String folderName = folder + templatesPath + "/" + split[split.length - 2] + "/";
                        String objectName = split[split.length - 1];
                        UploadFileModel uploadFileModel = new UploadFileModel(filePath, folderName, objectName);
                        byte[] fileByte = fileUploadApi.downFileByte(uploadFileModel);
                        FileUtil.writeBytes(fileByte, filePath + objectName);
                    }
                    String column = StringUtil.isNotEmpty(entity.getColumnData())?entity.getColumnData():"{}";
                    ColumnDataModel columnDataModel = JsonUtil.getJsonToBean(column, ColumnDataModel.class);
                    boolean groupTable = "3".equals(String.valueOf(columnDataModel.getType()));
                    CodeGenerateUtil generator = CodeGenerateFactory.getGenerator(templatesPath);
                    generator.htmlTemplates(fileName, entity, downloadCodeForm, model, templatesPath, userInfo, configValueUtil, pKeyName);
                    generator.generate(entity, dataSourceUtil, fileName, templatesPath, downloadCodeForm, userInfo, configValueUtil,linkEntity);
                    entity.setColumnData(entity.getAppColumnData());
                    AppGenModel appGenModel = new AppGenModel();
                    appGenModel.setEntity(entity);
                    String keyName = CaseFormat.LOWER_UNDERSCORE.to(CaseFormat.LOWER_CAMEL, pKeyName);
                    appGenModel.setPKeyName(keyName);
                    appGenModel.setServiceDirectory(configValueUtil.getServiceDirectoryPath());
                    appGenModel.setTemplateCodePath(configValueUtil.getTemplateCodePath());
                    appGenModel.setDownloadCodeForm(downloadCodeForm);
                    appGenModel.setUserInfo(userInfo);
                    appGenModel.setTemplatePath(templatesPath);
                    appGenModel.setFileName(fileName);
                    appGenModel.setLinkEntity(linkEntity);
                    appGenModel.setDataSourceUtil(dataSourceUtil);
                    appGenModel.setGroupTable(groupTable);
                    appGenModel.setModel(model);
                    AppGenUtil appGenUtil = new AppGenUtil();
                    appGenUtil.htmlTemplates(appGenModel);
                }
                return fileName;
            }
        }
        return null;
    }

}
