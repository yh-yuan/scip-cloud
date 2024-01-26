package scip.intercept;

import cn.dev33.satoken.stp.StpUtil;
import com.baomidou.mybatisplus.extension.plugins.handler.DataPermissionHandler;
import com.baomidou.mybatisplus.extension.plugins.handler.TenantLineHandler;
import edu.emory.mathcs.backport.java.util.Arrays;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import net.sf.jsqlparser.expression.Expression;
import net.sf.jsqlparser.expression.NotExpression;
import net.sf.jsqlparser.expression.NullValue;
import net.sf.jsqlparser.expression.StringValue;
import net.sf.jsqlparser.expression.operators.relational.IsNullExpression;
import net.sf.jsqlparser.schema.Column;
import scip.base.UserInfo;
import scip.util.jwt.JwtUtil;

import java.util.ArrayList;
import java.util.List;


@Slf4j
public class ScipTenantHandler implements TenantLineHandler {

    private List<String> ignoreTables = Arrays.asList(new String[]{"base_syslog","TABLES","COLUMNS","base_tenant"});

    @SneakyThrows
    @Override
    public Expression getTenantId() {
        UserInfo userInfo = this.getUserInfo();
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
        if(ignoreTables.contains(tableName)) {
            return true;
        }
        return false;
    }

    @Override
    public boolean ignoreInsert(List<Column> columns, String tenantIdColumn) {
        return TenantLineHandler.super.ignoreInsert(columns, tenantIdColumn);
    }

    private static UserInfo getUserInfo() {
        String token = "bearer " + StpUtil.getTokenValue();
        return JwtUtil.getUserInfo(token);
    }

}
