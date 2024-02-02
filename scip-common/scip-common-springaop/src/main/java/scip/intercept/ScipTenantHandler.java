package scip.intercept;

import cn.dev33.satoken.stp.StpUtil;
import com.baomidou.mybatisplus.extension.plugins.handler.TenantLineHandler;
import edu.emory.mathcs.backport.java.util.Arrays;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import net.sf.jsqlparser.expression.Expression;
import net.sf.jsqlparser.expression.StringValue;
import net.sf.jsqlparser.expression.operators.relational.IsNullExpression;
import net.sf.jsqlparser.schema.Column;
import scip.base.UserInfo;
import scip.util.jwt.JwtUtil;

import java.util.List;
import java.util.Objects;


@Slf4j
public class ScipTenantHandler implements TenantLineHandler {

    private List<String> ignoreTables = Arrays.asList(new String[]{"TABLES","COLUMNS","base_tenant"});

    @SneakyThrows
    @Override
    public Expression getTenantId() {
        UserInfo userInfo = getUserInfo();
        if(userInfo.getIsAdministrator()){
            return new IsNullExpression();
        } else if (userInfo.getTenantId() != null && userInfo.getTenantId().equals("") == false) {
            return new StringValue(userInfo.getTenantId());
        }
        return new IsNullExpression();
    }

    @Override
    public String getTenantIdColumn() {
        return "F_TenantId";
    }

    @Override
    public boolean ignoreTable(String tableName) {
//        UserInfo userInfo = getUserInfo();
//        if(userInfo.getIsAdministrator()){
//           return true;
//        }
        if(ignoreTables.contains(tableName)) {
            return true;
        }
        if (Objects.nonNull(MybatisTenantContext.get())){
            log.info(":{是否做租户隔离}",MybatisTenantContext.get());
            return MybatisTenantContext.get();
        }
        return false;
    }

    @Override
    public boolean ignoreInsert(List<Column> columns, String tenantIdColumn) {
        return TenantLineHandler.super.ignoreInsert(columns, tenantIdColumn);
    }

    public static UserInfo getUserInfo() {
        String token = "bearer " + StpUtil.getTokenValue();
        return JwtUtil.getUserInfo(token);
    }

}
