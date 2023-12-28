package scip.engine.model.flowengine.shuntjson.childnode;

import lombok.Data;

/**
 * 解析引擎
 *
 * @author scip
 * @version V1.0.0
 * @copyright 上海建科
 *
 */
@Data
public class ProperCond {
    private String fieldName;
    private String symbolName;
    private String logicName;
    //1.字段 2.公式
    private int fieldType = 1;
    //1.数据里面获取 //2.解析表达式
    private String field;
    //1.字段 2.自定义
    private int fieldValueType = 2;
    //1.数据里面获取 2.直接获取
    private Object fieldValue;
    private String symbol;
    private String logic;
    private String scipKey;
}
