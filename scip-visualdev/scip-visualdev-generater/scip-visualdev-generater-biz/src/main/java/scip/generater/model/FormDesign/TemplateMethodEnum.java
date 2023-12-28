package scip.generater.model.FormDesign;
/**
 *
 * 模板路径
 * @author scip
 * @version V1.0.0
 * @copyright scip
 *
 */
public enum TemplateMethodEnum {
	T2("TemplateCode2"),
	T3("TemplateCode3"),
	T4("TemplateCode4"),
	T5("TemplateCode5");

	TemplateMethodEnum(String method) {
		this.method = method;
	}

	public String getMethod() {
		return method;
	}

	public void setMethod(String method) {
		this.method = method;
	}

	private String method;
}
