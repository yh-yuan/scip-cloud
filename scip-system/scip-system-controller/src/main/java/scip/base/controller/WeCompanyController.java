package scip.base.controller;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.util.ObjectUtils;
import org.springframework.web.bind.annotation.*;
import scip.base.ActionResult;
import scip.base.controller.util.PooledHttpClientUtils;
import scip.base.model.base.SystemBaeModel;
import scip.database.exception.EmsCustomizeException;
import scip.database.exception.EmsStatusCodeEnum;
import scip.util.RedisUtil;

import javax.annotation.Resource;
import java.util.HashMap;
import java.util.Map;

/**
 * 企业微信
 *
 * @author scip
 * @version V1.0.0
 * @copyright scip
 *
 */
@Slf4j
@Api(tags = "企业微信", value = "WeCompany")
@RestController
@RequestMapping("/WeCompany")
public class WeCompanyController {

	@Value("${config.WeComUrl}")
	private String WE_COM_URL;

	@Value("${config.WeCorpId}")
	private String CORP_ID;

	@Value("${config.WeCorpSecret}")
	private String CORP_SECRET;

	@Resource
	private RedisUtil redisUtil;


	/**
	 * 获取部门人员
	 * @return
	 */
	@ApiOperation("获取部门人员列表")
	@PostMapping("/getDepartmentPerson")
	public ActionResult getDepartmentPerson(@RequestBody SystemBaeModel systemBaeModel) {
		Map<String, String> headerMap = new HashMap<>();
		Map<String, Object> params = new HashMap<>();
		String accessToken = getWeToken();
		String url = WE_COM_URL+"cgi-bin/user/simplelist?access_token="+accessToken+"&department_id="+systemBaeModel.getId()+"&fetch_child=";
		String result = PooledHttpClientUtils.doGet(url, headerMap, params);
		JSONObject jsonObject = JSONObject.parseObject(result);
		if ("0".equals(jsonObject.getString("errcode")) == false) {
			throw new EmsCustomizeException(EmsStatusCodeEnum.NO_DATA, jsonObject.toJSONString());
		}
		JSONArray jsonArray = jsonObject.getJSONArray("userlist");
		return ActionResult.success(jsonArray);
	}

	/**
	 * 获取部门列表
	 * @return
	 */
	@ApiOperation("获取部门列表")
	@PostMapping("/getDepartmentList")
	public ActionResult getDepartmentList() {
		Map<String, String> headerMap = new HashMap<>();
		Map<String, Object> params = new HashMap<>();
		String accessToken = getWeToken();
		String url = WE_COM_URL+"cgi-bin/department/list?access_token="+accessToken+"&id=&no_fetch_child=";
		String result = PooledHttpClientUtils.doGet(url, headerMap, params);
		JSONObject jsonObject = JSONObject.parseObject(result);
		if ("0".equals(jsonObject.getString("errcode")) == false) {
			throw new EmsCustomizeException(EmsStatusCodeEnum.NO_DATA, jsonObject.toJSONString());
		}
		JSONArray jsonArray = jsonObject.getJSONArray("department");
		return ActionResult.success(jsonArray);
	}
	private String getWeToken(){
		try {
			Object token = redisUtil.getString("we_company_login");
			if (ObjectUtils.isEmpty(token)) {
				Map<String, String> headerMap = new HashMap<>();
				Map<String, Object> params = new HashMap<>();
				String url = WE_COM_URL+"cgi-bin/gettoken?corpid="+CORP_ID+"&corpsecret="+CORP_SECRET;
				String result = PooledHttpClientUtils.doGet(url, headerMap, params);
				JSONObject jsonObject = JSONObject.parseObject(result);
				if ("0".equals(jsonObject.getString("errcode")) == false) {
					throw new EmsCustomizeException(EmsStatusCodeEnum.NO_DATA, jsonObject.toJSONString());
				}
				redisUtil.insert("we_company_login", jsonObject.getString("access_token"), 600);
				return jsonObject.getString("access_token");
			} else {
				return token + "";
			}
		} catch (Exception exception) {
			log.error(exception.getMessage());
			throw new EmsCustomizeException(EmsStatusCodeEnum.USER_REQUEST_PARAMETER_ERROR, exception.getMessage());
		}
	}

}
