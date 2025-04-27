package scip.base.service.impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.ObjectUtils;
import scip.base.Page;
import scip.base.UserInfo;
import scip.base.model.UserOnlineModel;
import scip.base.service.UserOnlineService;
import scip.consts.DeviceType;
import scip.util.AuthUtil;
import scip.util.CacheKeyUtil;
import scip.util.RedisUtil;
import scip.util.StringUtil;
import scip.util.UserProvider;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 在线用户
 *
 * @author scip
 * @version V1.0.0
 * @copyright scip
 *
 */
@Service
public class UserOnlineServiceImpl implements UserOnlineService {

    @Autowired
    private RedisUtil redisUtil;
    @Autowired
    private UserProvider userProvider;
    @Autowired
    private CacheKeyUtil cacheKeyUtil;

    @Override
    public List<UserOnlineModel> getList(Page page) {
        List<UserOnlineModel> userOnlineList = new ArrayList<>();
        List<String> tokens = UserProvider.getLoginUserListToken();
        for (String token : tokens) {
            UserInfo userInfo = UserProvider.getUser(token);
            if(userInfo.getId() != null){
                if(userInfo.getLoginDevice().equals(DeviceType.TEMPUSER.getDevice())){
                    //临时用户不显示
                    continue;
                }
                UserOnlineModel userOnlineModel = new UserOnlineModel();
                userOnlineModel.setUserId(userInfo.getUserId());
                userOnlineModel.setUserName((userInfo.getUserName()) + "/" + userInfo.getUserAccount());
                userOnlineModel.setLoginIPAddress(userInfo.getLoginIpAddress());
                userOnlineModel.setLoginTime(userInfo.getLoginTime());
                userOnlineModel.setLoginPlatForm(userInfo.getLoginPlatForm());
                userOnlineModel.setTenantId(userInfo.getTenantId());
                userOnlineModel.setToken(token);
                userOnlineModel.setDevice(userInfo.getLoginDevice());
                userOnlineList.add(userOnlineModel);
            }
        }
        userOnlineList = userOnlineList.stream().collect(Collectors.collectingAndThen(
                        Collectors.toMap(
                                person -> person.getUserId() + person.getLoginIPAddress(),
                                Function.identity(),
                                (existing, replacement) -> existing.getLoginTime().compareTo(replacement.getLoginTime())>0 ? existing : replacement),
                        map -> new ArrayList<>(map.values())
                ));
        String tenantId =userProvider.get().getTenantId();
        if(!ObjectUtils.isEmpty(tenantId)){
            userOnlineList = userOnlineList.stream().filter(t -> String.valueOf(t.getTenantId()).equals(String.valueOf(tenantId))).collect(Collectors.toList());
        }
        if(!StringUtil.isEmpty(page.getKeyword())){
            userOnlineList=userOnlineList.stream().filter(t->t.getUserName().contains(page.getKeyword())).collect(Collectors.toList());
        }
        userOnlineList.sort(Comparator.comparing(UserOnlineModel::getLoginTime).reversed());
       return userOnlineList;
    }

    @Override
    public void delete(String... token) {
        AuthUtil.kickoutByToken(token);
    }
}
