package scip.message.service.impl;

import scip.message.entity.TemplateParamEntity;
import scip.message.mapper.TemplateParamMapper;
import scip.message.model.messagetemplateconfig.MessageTemplateConfigPagination;
import scip.message.service.TemplateParamService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

import org.springframework.stereotype.Service;
import org.springframework.beans.factory.annotation.Autowired;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;

import scip.util.*;

import java.util.*;

/**
 * 消息模板（新）
 * 版本： V3.2.0
 * 版权： scip
 * 作者： scip开发平台组
 * 日期： 2022-08-18
 */
@Service
public class TemplateParamServiceImpl extends ServiceImpl<TemplateParamMapper, TemplateParamEntity> implements TemplateParamService {


    @Autowired
    private UserProvider userProvider;


    @Override
    public QueryWrapper<TemplateParamEntity> getChild(MessageTemplateConfigPagination pagination, QueryWrapper<TemplateParamEntity> templateParamQueryWrapper) {
        boolean pcPermission = false;
        boolean appPermission = false;
        boolean isPc = ServletUtil.getHeader("scip-origin").equals("pc");
        if (isPc) {
        }

        return templateParamQueryWrapper;
    }

    @Override
    public TemplateParamEntity getInfo(String id) {
        QueryWrapper<TemplateParamEntity> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().eq(TemplateParamEntity::getId, id);
        return this.getOne(queryWrapper);
    }

    @Override
    public List<TemplateParamEntity> getDetailListByParentId(String id) {
        QueryWrapper<TemplateParamEntity> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().eq(TemplateParamEntity::getTemplateId, id);
        return this.list(queryWrapper);
    }

    @Override
    public List<TemplateParamEntity> getParamList(String id,List<String> params) {
        QueryWrapper<TemplateParamEntity> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().eq(TemplateParamEntity::getTemplateId, id);
        queryWrapper.lambda().in(TemplateParamEntity::getField,params);
        return this.list(queryWrapper);
    }

}