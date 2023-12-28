package scip.util;

import com.alibaba.fastjson.JSONObject;
import scip.util.model.RuleModel;
import scip.util.model.RuleModelList;
import lombok.Cleanup;
import org.apache.commons.io.IOUtils;
import org.apache.ibatis.io.Resources;

import java.io.InputStream;
import java.util.List;

public class ReaderUtil {

    /**
     * 读取JSON得到自定义规则
     */
    public static List<RuleModelList> getRuleList() throws Exception {
        @Cleanup InputStream inputStream = Resources.getResourceAsStream("rule.json");
        JSONObject json = JSONObject.parseObject(IOUtils.toString(inputStream, "UTF-8"));
        RuleModel jsonToList = JsonUtil.getJsonToBean(json, RuleModel.class);
        return jsonToList.getRuleList();
    }

}
