package scip.base.util.genUtil.functionForm;

import scip.base.UserInfo;
import scip.base.entity.VisualdevEntity;
import scip.base.model.DownloadCodeForm;
import scip.config.ConfigValueUtil;
import scip.database.model.entity.DbLinkEntity;
import scip.database.util.DataSourceUtil;
import scip.model.visualJson.FormDataModel;


import java.sql.SQLException;

/**
 * 代码生成实现接口
 *
 * @author scip
 * @version V1.0.0
 * @copyright scip
 *
 */
public interface CodeGenerateUtil {
	/**
	 * 生成前端页面
	 *
	 * @param fileName
	 * @param entity
	 * @param downloadCodeForm
	 * @param model
	 * @param templatePath
	 * @param userInfo
	 * @param configValueUtil
	 * @param pKeyName
	 */
	 void htmlTemplates(String fileName, VisualdevEntity entity, DownloadCodeForm downloadCodeForm, FormDataModel model, String templatePath, UserInfo userInfo, ConfigValueUtil configValueUtil, String pKeyName) throws Exception;


	/**
	 * 生成后端代码
	 *
	 * @param entity
	 * @param dataSourceUtil
	 * @param fileName
	 * @param templatePath
	 * @param downloadCodeForm
	 * @param userInfo
	 * @param configValueUtil
	 * @param linkEntity
	 * @throws SQLException
	 */
	 void generate(VisualdevEntity entity, DataSourceUtil dataSourceUtil, String fileName, String templatePath, DownloadCodeForm downloadCodeForm, UserInfo userInfo, ConfigValueUtil configValueUtil, DbLinkEntity linkEntity) throws SQLException;


}
