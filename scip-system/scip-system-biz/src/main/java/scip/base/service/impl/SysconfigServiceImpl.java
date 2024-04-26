package scip.base.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.ObjectUtils;
import scip.base.UserInfo;
import scip.base.entity.SysConfigEntity;
import scip.base.mapper.SysconfigMapper;
import scip.base.service.SysconfigService;
import scip.model.BaseSystemInfo;
import scip.util.CacheKeyUtil;
import scip.util.JsonUtil;
import scip.util.RedisUtil;
import scip.util.UserProvider;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 系统配置
 *
 * @author scip
 * @version V1.0.0
 * @copyright scip
 */
@Service
public class SysconfigServiceImpl extends ServiceImpl<SysconfigMapper, SysConfigEntity> implements SysconfigService {

    @Autowired
    private RedisUtil redisUtil;
    @Autowired
    private CacheKeyUtil cacheKeyUtil;
    @Autowired
    private UserProvider userProvider;

    @Override
    public List<SysConfigEntity> getList(String type) {
        List<SysConfigEntity> list = new ArrayList<>();
        if ("WeChat".equals(type)) {
            String cacheKey = cacheKeyUtil.getWechatConfig();
            if (redisUtil.exists(cacheKey)) {
                list = JsonUtil.getJsonToList(String.valueOf(redisUtil.getString(cacheKey)), SysConfigEntity.class);
            } else {
                QueryWrapper<SysConfigEntity> queryWrapper = new QueryWrapper<>();
                list = this.list(queryWrapper).stream().filter(t -> "QYHConfig".equals(t.getCategory()) || "MPConfig".equals(t.getCategory())).collect(Collectors.toList());
                if(list.size()>0){
                    redisUtil.insert(cacheKey, JsonUtil.getObjectToString(list));
                }
            }
        }
        if ("SysConfig".equals(type)) {
            String cacheKey = cacheKeyUtil.getSystemInfo();
            if (redisUtil.exists(cacheKey)) {
                list = JsonUtil.getJsonToList(String.valueOf(redisUtil.getString(cacheKey)), SysConfigEntity.class);
            } else {
                QueryWrapper<SysConfigEntity> queryWrapper = new QueryWrapper<>();
                list = this.list(queryWrapper).stream().filter(t -> !"QYHConfig".equals(t.getCategory()) && !"MPConfig".equals(t.getCategory())).collect(Collectors.toList());
                if(list.size()>0) {
                    redisUtil.insert(cacheKey, JsonUtil.getObjectToString(list));
                }
            }
        }
        return list;
    }

    @Override
    public List<SysConfigEntity> selectAllBaseInfo() {
        QueryWrapper<SysConfigEntity> queryWrapper = new QueryWrapper<>();
      return  this.list(queryWrapper).stream().filter(v->v.getTenantId()==null).collect(Collectors.toList());
    }

    @Override
    public BaseSystemInfo getWeChatInfo() {
        Map<String, String> objModel = new HashMap<>();
        List<SysConfigEntity> list = this.getList("WeChat");
        for (SysConfigEntity entity : list) {
            objModel.put(entity.getFkey(), entity.getValue());
        }
        BaseSystemInfo baseSystemInfo = JsonUtil.getJsonToBean(objModel, BaseSystemInfo.class);
        return baseSystemInfo;
    }

    @Override
    public BaseSystemInfo getSysInfo() {
        Map<String, String> objModel = new HashMap<>();
        List<SysConfigEntity> list = this.getList("SysConfig");
        for (SysConfigEntity entity : list) {
            objModel.put(entity.getFkey(), entity.getValue());
        }
        BaseSystemInfo baseSystemInfo = JsonUtil.getJsonToBean(objModel, BaseSystemInfo.class);
        return baseSystemInfo;
    }

    @Override
    @Transactional
    public void save(List<SysConfigEntity> entitys) {
        UserInfo userInfo = userProvider.get();
        String cacheKey = cacheKeyUtil.getSystemInfo();
        redisUtil.remove(cacheKey);
        String tenantId = "";
        if(!ObjectUtils.isEmpty(userInfo.getTenantId())){
            tenantId = userInfo.getTenantId();
        }
        this.baseMapper.deleteFig(tenantId);
        for (SysConfigEntity entity : entitys) {
            entity.setCategory("SysConfig");
            if(!ObjectUtils.isEmpty(tenantId)){
                entity.setTenantId(tenantId);
            }
            this.baseMapper.insert(entity);
        }
    }

    @Override
    @Transactional
    public boolean saveMp(List<SysConfigEntity> entitys) {
        UserInfo userInfo = userProvider.get();
        String cacheKey = cacheKeyUtil.getWechatConfig();
        int flag = 0;
        redisUtil.remove(cacheKey);
        String tenantId = "";
        if(!ObjectUtils.isEmpty(userInfo.getTenantId())){
            tenantId = userInfo.getTenantId();
        }
        this.baseMapper.deleteMpFig(tenantId);
        for (SysConfigEntity entity : entitys) {
            entity.setCategory("MPConfig");
            if(!ObjectUtils.isEmpty(tenantId)){
                entity.setTenantId(tenantId);
            }
            if (this.baseMapper.insert(entity) > 0) {
                flag++;
            }
        }
        if (entitys.size() == flag) {
            return true;
        }
        return false;
    }

    @Override
    @Transactional
    public void saveQyh(List<SysConfigEntity> entitys) {
        UserInfo userInfo = userProvider.get();
        String cacheKey = cacheKeyUtil.getWechatConfig();
        redisUtil.remove(cacheKey);
        String tenantId = "";
        if(!ObjectUtils.isEmpty(userInfo.getTenantId())){
            tenantId = userInfo.getTenantId();
        }
        this.baseMapper.deleteQyhFig(tenantId);
        for (SysConfigEntity entity : entitys) {
            entity.setCategory("QYHConfig");
            if(!ObjectUtils.isEmpty(tenantId)){
                entity.setTenantId(tenantId);
            }
            this.baseMapper.insert(entity);
        }
    }

    /**
     * 私有租户的系统配置,取租户id不为null的第一个系统配置
     *
     * @return
     */
    @Override
    public BaseSystemInfo getSysInfoForLocal(String tenantId) {
        Map<String, String> objModel = new HashMap<>();
        List<SysConfigEntity> list = this.getListForTenantId("SysConfig", tenantId);

        for (SysConfigEntity entity : list) {
            objModel.put(entity.getFkey(), entity.getValue());
        }
        BaseSystemInfo baseSystemInfo = JsonUtil.getJsonToBean(objModel, BaseSystemInfo.class);
        return baseSystemInfo;
    }

    @Override
    public List<SysConfigEntity> getListForTenantId(String type, String tenantId) {
        List<SysConfigEntity> list = new ArrayList<>();
        if ("WeChat".equals(type)) {
            String cacheKey = cacheKeyUtil.getWechatConfig();
            if (redisUtil.exists(cacheKey)) {
                list = JsonUtil.getJsonToList(String.valueOf(redisUtil.getString(cacheKey)), SysConfigEntity.class);
            } else {
                QueryWrapper<SysConfigEntity> queryWrapper = new QueryWrapper<>();
                Map<String, List<SysConfigEntity>> map = new HashMap<>();
                if(ObjectUtils.isEmpty(tenantId)){
                    map = this.list(queryWrapper).stream().filter(t -> !"QYHConfig".equals(t.getCategory()) && !"MPConfig".equals(t.getCategory())
                                    && t.getTenantId()==null).collect(Collectors.groupingBy(SysConfigEntity::getTenantId));
                }else{
                    map = this.list(queryWrapper).stream().filter(t -> !"QYHConfig".equals(t.getCategory()) && !"MPConfig".equals(t.getCategory())
                                    && t.getTenantId().equals(tenantId)).collect(Collectors.groupingBy(SysConfigEntity::getTenantId));
                }

                if (!map.keySet().isEmpty()) { // 检查Map是否为空，防止NullPointerException
                    String firstKey = map.keySet().iterator().next();
                    // 现在firstKey就是Map的第一个键
                    list = map.get(firstKey);
                }
                if(list.size()>0){
                    redisUtil.insert(cacheKey, JsonUtil.getObjectToString(list));
                }
            }
        }
        if ("SysConfig".equals(type)) {
            String cacheKey = cacheKeyUtil.getSystemInfo();
            if (redisUtil.exists(cacheKey)) {
                list = JsonUtil.getJsonToList(String.valueOf(redisUtil.getString(cacheKey)), SysConfigEntity.class);
            } else {
                System.out.println(tenantId);
                QueryWrapper<SysConfigEntity> queryWrapper = new QueryWrapper<>();

                List<SysConfigEntity>  allList=this.list(queryWrapper);
                System.out.println(allList.size());
                if(ObjectUtils.isEmpty(tenantId)){
                    list =allList.stream().filter(t -> !"QYHConfig".equals(t.getCategory()) && !"MPConfig".equals(t.getCategory())
                            && t.getTenantId()==null).collect(Collectors.toList());
                }else{
                    list =allList.stream().filter(t -> !"QYHConfig".equals(t.getCategory()) && !"MPConfig".equals(t.getCategory())
                            && tenantId.equals(t.getTenantId())).collect(Collectors.toList());
                }

                if(list.size()>0){
                    redisUtil.insert(cacheKey, JsonUtil.getObjectToString(list));
                }
            }
        }
        return list;
    }

    @Override
    public BaseSystemInfo getSysInfoForCloud() {
        Map<String, String> objModel = new HashMap<>();
        List<SysConfigEntity> list = this.getListForCloud("SysConfig");

        for (SysConfigEntity entity : list) {
            objModel.put(entity.getFkey(), entity.getValue());
        }
        BaseSystemInfo baseSystemInfo = JsonUtil.getJsonToBean(objModel, BaseSystemInfo.class);
        return baseSystemInfo;
    }

    /**
     * 公有租户获取租户id为null的系统配置
     * @param type
     * @return
     */
    @Override
    public List<SysConfigEntity> getListForCloud(String type) {
        List<SysConfigEntity> list = new ArrayList<>();
        if ("WeChat".equals(type)) {
            String cacheKey = cacheKeyUtil.getWechatConfig();
            if (redisUtil.exists(cacheKey)) {
                list = JsonUtil.getJsonToList(String.valueOf(redisUtil.getString(cacheKey)), SysConfigEntity.class);
            } else {
                QueryWrapper<SysConfigEntity> queryWrapper = new QueryWrapper<>();
                list = this.list(queryWrapper).stream().filter(t ->( "QYHConfig".equals(t.getCategory()) || "MPConfig".equals(t.getCategory()))&&t.getTenantId()==null).collect(Collectors.toList());
                if(list.size()>0) {
                    redisUtil.insert(cacheKey, JsonUtil.getObjectToString(list));
                }
            }
        }
        if ("SysConfig".equals(type)) {
            String cacheKey = cacheKeyUtil.getSystemInfo();
            if (redisUtil.exists(cacheKey)) {
                list = JsonUtil.getJsonToList(String.valueOf(redisUtil.getString(cacheKey)), SysConfigEntity.class);
            } else {
                QueryWrapper<SysConfigEntity> queryWrapper = new QueryWrapper<>();
                list = this.list(queryWrapper).stream().filter(t -> !"QYHConfig".equals(t.getCategory()) && !"MPConfig".equals(t.getCategory())&&t.getTenantId()==null).collect(Collectors.toList());
                if(list.size()>0) {
                    redisUtil.insert(cacheKey, JsonUtil.getObjectToString(list));
                }
            }
        }
        return list;
    }




}
