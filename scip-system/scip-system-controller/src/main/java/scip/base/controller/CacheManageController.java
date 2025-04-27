package scip.base.controller;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import scip.base.ActionResult;
import scip.base.Pagination;
import scip.base.model.cacheManage.CacheManageInfoVO;
import scip.base.model.cacheManage.CacheManageListVO;
import scip.base.vo.PaginationVO;
import scip.util.DateUtil;
import scip.util.JsonUtil;
import scip.util.RedisUtil;
import scip.util.UserProvider;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 缓存管理
 *
 * @author scip
 * @version V1.0.0
 * @copyright scip
 */
@Api(tags = "缓存管理", value = "CacheManage")
@RestController
@RequestMapping("/CacheManage")
public class CacheManageController {

    @Autowired
    private RedisUtil redisUtil;
    @Autowired
    private UserProvider userProvider;

    @ApiOperation("获取缓存列表，分页")
    @GetMapping
    public ActionResult getList(Pagination page) {
        String tenantId = userProvider.get().getTenantId();
        List<CacheManageListVO> list = new ArrayList<>();
        Set<String> data = redisUtil.getAllKeys();
        // 可以先过滤
        Set<String> dataByTenantId= data.stream().filter(key -> {
            if (StringUtils.isEmpty(tenantId)) {
                return true;
            }
            return key.contains(tenantId);
        }).filter(key -> {
            if (ObjectUtils.isEmpty(page.getKeyword())) {
                return true;
            }
            return key.contains(page.getKeyword());
        }).collect(Collectors.toCollection(HashSet::new));

        long startPage = calculateStartPage(page);
        Set<String> dataByPage = dataByTenantId.stream().skip(startPage).limit(page.getPageSize())
                .collect(Collectors.toSet());
        for (String key : dataByPage) {
            try {
                if (!StringUtils.isEmpty(tenantId) && key.contains(tenantId)) {
                    CacheManageListVO model = new CacheManageListVO();
                    model.setName(key);
                    model.setCacheSize(String.valueOf(redisUtil.getString(key)).getBytes().length);
                    model.setOverdueTime(new Date((DateUtil.getTime(new Date()) + redisUtil.getLiveTime(key)) * 1000).getTime());
                    list.add(model);
                } else if (StringUtils.isEmpty(tenantId)) {
                    CacheManageListVO model = new CacheManageListVO();
                    model.setName(key);
                    model.setCacheSize(String.valueOf(redisUtil.getString(key)).getBytes().length);
                    model.setOverdueTime(new Date((DateUtil.getTime(new Date()) + redisUtil.getLiveTime(key)) * 1000).getTime());
                    list.add(model);
                }
            } catch (Exception e) {

            }
        }
        list = list.stream().sorted(Comparator.comparing(CacheManageListVO::getOverdueTime)).collect(Collectors.toList());
//        if (StringUtil.isNotEmpty(page.getKeyword())) {
//            list = list.stream().filter(t -> t.getName().contains(page.getKeyword())).collect(Collectors.toList());
//        }

//        ListVO vo = new ListVO();
//        vo.setList(list);
//
//        return ActionResult.success(vo);
        PaginationVO paginationVO = JsonUtil.getJsonToBean(page, PaginationVO.class);
        paginationVO.setTotal(dataByTenantId.size());
        return ActionResult.page(list, paginationVO);
    }

    private long calculateStartPage(Pagination page) {
        //获取开始页
        long startPage = 0;
        if (page.getCurrentPage() > 0) {
            startPage = (page.getCurrentPage() - 1) * page.getPageSize();
        }
        return startPage;
    }

    /**
     * 获取缓存信息
     *
     * @param name 主键值
     * @return
     */
    @ApiOperation("获取缓存信息")
    @GetMapping("/{name}")
    public ActionResult info(@PathVariable("name") String name) {
        String json = String.valueOf(redisUtil.getString(name));
        CacheManageInfoVO vo = new CacheManageInfoVO();
        vo.setName(name);
        vo.setValue(json);
        return ActionResult.success(vo);
    }

    /**
     * 清空所有缓存
     *
     * @return
     */
    @ApiOperation("清空所有缓存")
    @PostMapping("/Actions/ClearAll")
    public ActionResult clearAll() {
        String tenantId = userProvider.get().getTenantId();
        if ("".equals(tenantId)) {
            Set<String> keys = redisUtil.getAllKeys();
            for (String key : keys) {
                redisUtil.remove(key);
            }
        } else {
            Set<String> data = redisUtil.getAllKeys();
            String clientKey = UserProvider.getToken();
            System.out.println(clientKey);
            for (String key : data) {
                if (key.contains(tenantId)) {
                    redisUtil.remove(key);
                }
            }
        }
        return ActionResult.success("清理成功");
    }

    /**
     * 清空单个缓存
     *
     * @param name 主键值
     * @return
     */
    @ApiOperation("清空单个缓存")
    @GetMapping("/Delete/{name}")
    public ActionResult clear(@PathVariable("name") String name) {
        redisUtil.remove(name);
        return ActionResult.success("清空成功");
    }
}
