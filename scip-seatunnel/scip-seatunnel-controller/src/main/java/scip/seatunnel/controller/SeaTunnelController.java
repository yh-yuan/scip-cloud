package scip.seatunnel.controller;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;
import scip.base.ActionResult;

import scip.seatunnel.entity.BaseDblink;
import scip.seatunnel.mapper.BaseDblinkMapper;
import scip.seatunnel.model.JobState;
import scip.seatunnel.model.Params;
import scip.util.JsonUtil;
import scip.util.StringUtil;
import scip.util.wxutil.HttpUtil;

import javax.annotation.Resource;
import java.sql.*;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@RestController
@RequestMapping("/seaTunnel")
public class SeaTunnelController {

    @Resource
    BaseDblinkMapper baseDblinkMapper;

//    @Value("${config.file-storage.seatunnel.url}")
    private String serverUrl;  // "http://192.168.123.11:5801"

//    @Value("${xxl.admin.register.log-query-address}")
//    private String xxlJobLogUrl;

//    @Value("${config.file-storage.minio[0].end-point}")
    private String minioEndpoint;

//    @Value("${config.file-storage.minio[0].access-key}")
    private String minioAccessKey;

//    @Value("${config.file-storage.minio[0].secret-key}")
    private String minioSecretKey;
    private final ConcurrentHashMap<Long, JobState> sharedMap = new ConcurrentHashMap<>();
    private final Map<String, String> dbTypeMap = new HashMap<String, String>() {
        {
            put("MySQL", "com.mysql.cj.jdbc.Driver");
            put("DM", "dm.jdbc.driver.DmDriver");
        }
    };

    @PostMapping("/doJob")
    public ActionResult dataAsync(@RequestBody Params params) {
        if (StringUtil.isEmpty(params.getDblinkId())) {
            return ActionResult.fail("数据库id不能为空");
        }

//        DbLinkEntity entity = dataSourceApi.getInfo(params.getDblinkId());
//        List<String> allTables = dataSourceApi.getAllTables(params.getDblinkId());
//        List<String> allTables = Arrays.asList("base_dblink", "base_module");
        BaseDblink baseDblink = baseDblinkMapper.selectByPrimaryKey(params.getDblinkId());

        String url = "jdbc:mysql://"
                + baseDblink.getFHost() + ":"
                + baseDblink.getFPort() + "/"
                + baseDblink.getFServicename()
                + "?user=" + baseDblink.getFUsername() + "&password=" + baseDblink.getFPassword();
        List<String> allTables = getTables(url, baseDblink.getFUsername(), baseDblink.getFPassword());
        String obj = JsonUtil.getObjectToString(JsonGenerate(allTables, baseDblink, url));

        JSONObject jsonObject = HttpUtil.httpRequest(serverUrl + "/hazelcast/rest/maps/submit-job", "POST", obj);

        JobState jobState = new JobState();
        jobState.setTaskId(params.getTaskId());
        jobState.setJobConfig(obj);
        sharedMap.put(jsonObject.getLongValue("jobId"), jobState);
        return ActionResult.success(jsonObject);
    }

    private static List<String> getTables(String url, String user, String password) {

        try (Connection conn = DriverManager.getConnection(url, user, password)) {
            DatabaseMetaData meta = conn.getMetaData();
//            ResultSet rs = meta.getTables(null, null, "%", new String[]{"TABLE"});
            ResultSet rs = meta.getTables(null, null, "%", new String[]{"TABLE", "VIEW", "SYSTEM TABLE", "GLOBAL TEMPORARY", "LOCAL TEMPORARY", "ALIAS", "SYNONYM"});

            while (rs.next()) {
                System.out.println(rs.getString("TABLE_NAME"));
            }

            rs.close();
            return null;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return java.util.Collections.emptyList();
    }

    @GetMapping("/runningJobs")
    public ActionResult runningJobs() {
        JSONObject jsonObject = HttpUtil.httpRequest(serverUrl + "/hazelcast/rest/maps/running-jobs", "GET", "");
        return ActionResult.success(jsonObject);
    }
// 写xxljob 暂时未实现
//    @GetMapping("/testCheckJobState")
//    @Scheduled(cron = "0 0/5 * * * ?") // 每5分钟执行一次，cron表达式
//    private void checkJobState() {
//        if (sharedMap.size() > 1000) {
//            log.error("任务Map过大，请检查");
//        }
//        try {
//            JSONObject result = HttpUtil.httpRequest(serverUrl + "/hazelcast/rest/maps/finished-jobs", "GET", null);
//            JSONArray jobResultArr = result.getJSONArray("list");
//            for (int i = 0; i < jobResultArr.size(); i++) {
//                // 获取第i个元素
//                JSONObject jsonObject = jobResultArr.getJSONObject(i);
//                String jobId = jsonObject.getString("jobId");
//
//                long lJobId = Long.parseLong(jobId);
//                JobState jobState = sharedMap.get(lJobId);
//                if (jobState != null) {
//                    //读取
//                    String jobStatus = jsonObject.getString("jobStatus");
//                    String errorMsg = jsonObject.getString("errorMsg");
//                    String metrics = jsonObject.getString("metrics");
//
//                    //写入日志参数
//                    JSONObject requestBody = new JSONObject();
//                    requestBody.put("jobConfig", jobState.getJobConfig());
//                    int code = 200;
//                    String msg = metrics + " 创建时间:" + jsonObject.getString("createTime") + " 结束时间:" + jsonObject.getString("finishTime");
//                    if (!jobStatus.equals("FINISHED")) {
//                        code = 0;
//                        msg += " error: " + errorMsg;
//                    }
//                    requestBody.put("code", code);
//                    requestBody.put("msg", msg);
//                    HttpUtil.httpRequest(xxlJobLogUrl + "/write/" + jobState.getTaskId(), "POST", requestBody.toString());
//
//                    sharedMap.remove(lJobId);
//                }
//            }
//        } catch (Exception e) {
//
//        }
//
//    }

    @GetMapping("/jobStatus")
    public ActionResult JobStatus() {
        JSONObject result = HttpUtil.httpRequest(serverUrl + "/hazelcast/rest/maps/finished-jobs", "GET", null);

        return ActionResult.success(result);
    }


    @GetMapping("/stopJob/{jobId}")
    public ActionResult stopJob(@PathVariable("jobId") String jobId) {
        String obj = "{\"jobId\":" + jobId + ",\"isStopWithSavePoint\":false}";
        JSONObject jsonObject = HttpUtil.httpRequest(serverUrl + "/hazelcast/rest/maps/stop-job", "POST", obj);

        return ActionResult.success(jsonObject);
    }

    private JSONObject JsonGenerate(List<String> allTables, BaseDblink baseDblink, String jdbcUrl) {


        JSONObject root = new JSONObject();


        root.put("env", JSONObject.parse("{\"job.mode\":\"batch\",\"parallelism\":1}"));
        JSONArray source = new JSONArray();
        source.add(sourceGenerate(allTables, baseDblink, jdbcUrl));
        root.put("source", source);
        JSONArray sink = new JSONArray();
        sink.add(sinkGenerate(baseDblink.getFId()));
        root.put("sink", sink);

        return root;
    }

    private JSONObject sourceGenerate(List<String> allTables, BaseDblink baseDblink, String jdbcUrl) {

        JSONObject source = new JSONObject();
        source.put("plugin_name", "Jdbc");
        source.put("url", jdbcUrl);
        source.put("driver", dbTypeMap.get(baseDblink.getFDbtype()));
        source.put("user", baseDblink.getFUsername());
        source.put("password", baseDblink.getFPassword());
        source.put("table_list", new JSONArray());
        JSONArray table_list = (JSONArray) source.get("table_list");
        for (String table : allTables) {

            table_list.add(new JSONObject().fluentPut("table_path", baseDblink.getFServicename() + "." + table));
        }

        return source;
    }

    private JSONObject sinkGenerate(String dbLinkId) {
        JSONObject sink = new JSONObject();
        sink.put("plugin_name", "S3File");
        sink.put("bucket", "s3a://scip");
        sink.put("path", "/dbBack/" + dbLinkId + "/${table_name}");

        sink.put("fs.s3a.endpoint", minioEndpoint);
        sink.put("fs.s3a.aws.credentials.provider", "org.apache.hadoop.fs.s3a.SimpleAWSCredentialsProvider");

        sink.put("access_key", minioAccessKey);
        sink.put("secret_key", minioSecretKey);
        sink.put("file_format_type", "csv");
        sink.put("custom_filename", true);
        sink.put("file_name_expression", "${transactionId}___${now}");
        sink.put("filename_time_format", "yyyy.MM.dd");
        sink.put("hadoop_s3_properties", JSONObject.parse("{\"fs.s3a.impl.disable.cache\":true}"));//todo 2.3.4bug link:https://github.com/apache/seatunnel/pull/6698 日后修复可去除该配置
        return sink;
    }
}
