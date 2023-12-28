package scip.generater.factory;

import scip.base.util.genUtil.functionForm.FlowFormUtil;
import scip.base.util.genUtil.functionForm.FormListUtil;
import scip.base.util.genUtil.functionForm.FormUtil;
import scip.base.util.genUtil.functionForm.FunctionFlowUtil;
import scip.generater.model.FormDesign.TemplateMethodEnum;
import scip.base.util.genUtil.functionForm.CodeGenerateUtil;
import org.springframework.stereotype.Component;

/**
 * 代码生成工厂类
 *
 * @author scip
 * @version V1.0.0
 * @copyright scip
 *
 */
@Component
public class CodeGenerateFactory {

	/**
	 * 根据模板路径对应实体
	 * @param templateMethod
	 * @return
	 */
	public CodeGenerateUtil getGenerator(String templateMethod){
		if (templateMethod.equals(TemplateMethodEnum.T2.getMethod())){
			return  FormListUtil.getFormListUtil();
		}else if (templateMethod.equals(TemplateMethodEnum.T4.getMethod())){
			return  FormUtil.getFormUtil();
		}else if (templateMethod.equals(TemplateMethodEnum.T3.getMethod())){
			return  FunctionFlowUtil.getFunctionFlowUtil();
		}else if (templateMethod.equals(TemplateMethodEnum.T5.getMethod())){
			return  FlowFormUtil.getFormUtil();
		}else {
			return null;
		}
	}
}
