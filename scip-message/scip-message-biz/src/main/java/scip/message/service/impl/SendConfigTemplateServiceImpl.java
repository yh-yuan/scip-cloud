package scip.message.service.impl;



import scip.message.entity.SendConfigTemplateEntity;
import scip.message.entity.TemplateParamEntity;
import scip.message.mapper.SendConfigTemplateMapper;
import scip.message.model.sendmessageconfig.SendMessageConfigPagination;
import scip.message.service.SendConfigTemplateService;
import scip.service.*;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import scip.util.RandomUtil;

import java.math.BigDecimal;

import cn.hutool.core.util.ObjectUtil;
import scip.permission.model.authorize.AuthorizeConditionModel;


import java.util.stream.Collectors;


import org.springframework.stereotype.Service;
import com.baomidou.mybatisplus.core.metadata.IPage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;

import java.text.SimpleDateFormat;

import scip.util.*;

import java.util.*;

/**
 * 消息发送配置
 * 版本： V3.2.0
 * 版权： scip
 * 作者： scip开发平台组
 * 日期： 2022-08-19
 */
@Service
public class SendConfigTemplateServiceImpl extends ServiceImpl<SendConfigTemplateMapper, SendConfigTemplateEntity> implements SendConfigTemplateService {


    @Autowired
    private UserProvider userProvider;


    @Override
    public QueryWrapper<SendConfigTemplateEntity> getChild(SendMessageConfigPagination pagination, QueryWrapper<SendConfigTemplateEntity> sendConfigTemplateQueryWrapper) {
        boolean pcPermission = false;
        boolean appPermission = false;
        boolean isPc = ServletUtil.getHeader("scip-origin").equals("pc");
        if (isPc) {
        }

        return sendConfigTemplateQueryWrapper;
    }

    @Override
    public SendConfigTemplateEntity getInfo(String id) {
        QueryWrapper<SendConfigTemplateEntity> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().eq(SendConfigTemplateEntity::getId, id);
        return this.getOne(queryWrapper);
    }

    @Override
    public List<SendConfigTemplateEntity> getDetailListByParentId(String id) {
        QueryWrapper<SendConfigTemplateEntity> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().eq(SendConfigTemplateEntity::getSendConfigId, id);
        return this.list(queryWrapper);
    }

    @Override
    public List<SendConfigTemplateEntity> getDetailListByAccoutId(String id) {
        QueryWrapper<SendConfigTemplateEntity> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().eq(SendConfigTemplateEntity::getAccountConfigId, id);
        return this.list(queryWrapper);
    }

    @Override
    public List<SendConfigTemplateEntity> getConfigTemplateListByConfigId(String id){
        QueryWrapper<SendConfigTemplateEntity> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().eq(SendConfigTemplateEntity::getSendConfigId, id);
        queryWrapper.lambda().eq(SendConfigTemplateEntity::getEnabledMark,1);
        return this.list(queryWrapper);
    }

    @Override
    public boolean isUsedAccount(String accountId){
        QueryWrapper<SendConfigTemplateEntity> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().eq(SendConfigTemplateEntity::getAccountConfigId,accountId);
        if(this.list(queryWrapper) != null && this.list(queryWrapper).size()>0){
            return true;
        }else {
            return false;
        }
    }

    @Override
    public boolean isUsedTemplate(String templateId){
        QueryWrapper<SendConfigTemplateEntity> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().eq(SendConfigTemplateEntity::getTemplateId,templateId);
        if(this.list(queryWrapper) != null && this.list(queryWrapper).size()>0){
            return true;
        }else {
            return false;
        }
    }
}