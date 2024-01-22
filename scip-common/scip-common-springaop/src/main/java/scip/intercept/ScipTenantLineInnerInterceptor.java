package scip.intercept;

import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
import com.baomidou.mybatisplus.extension.plugins.handler.TenantLineHandler;
import com.baomidou.mybatisplus.extension.plugins.inner.TenantLineInnerInterceptor;
import net.sf.jsqlparser.expression.Expression;
import net.sf.jsqlparser.expression.Parenthesis;
import net.sf.jsqlparser.expression.StringValue;
import net.sf.jsqlparser.expression.operators.conditional.AndExpression;
import net.sf.jsqlparser.expression.operators.conditional.OrExpression;
import net.sf.jsqlparser.expression.operators.relational.EqualsTo;
import net.sf.jsqlparser.expression.operators.relational.IsNullExpression;
import net.sf.jsqlparser.schema.Column;
import net.sf.jsqlparser.schema.Table;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class ScipTenantLineInnerInterceptor extends TenantLineInnerInterceptor {

    public ScipTenantLineInnerInterceptor(TenantLineHandler tenantLineHandler) {
        super(tenantLineHandler);
    }


    @Override
    protected Expression builderExpression(Expression currentExpression, List<Table> tables) {
        if (CollectionUtils.isEmpty(tables)) {
            return currentExpression;
        } else {
            List<Table> tempTables = (List)tables.stream().filter((x) -> {
                return !super.getTenantLineHandler().ignoreTable(x.getName());
            }).collect(Collectors.toList());
            if (CollectionUtils.isEmpty(tempTables)) {
                return currentExpression;
            } else {
                List<Expression> equalsTos = new ArrayList<>();
                        Expression tenantId = super.getTenantLineHandler().getTenantId();
                if(tenantId instanceof IsNullExpression) {
                    equalsTos = tempTables.stream().map((item) -> {
                        ((IsNullExpression) tenantId).setLeftExpression(this.getAliasColumn(item));
                        return tenantId;
                    }).collect(Collectors.toList());
                } else {
                    equalsTos = (List) tempTables.stream().map((item) -> {
                        return new EqualsTo(this.getAliasColumn(item), tenantId);
                    }).collect(Collectors.toList());
                }
                Expression injectExpression = (Expression)equalsTos.get(0);
                if (equalsTos.size() > 1) {
                    for(int i = 1; i < equalsTos.size(); ++i) {
                        injectExpression = new AndExpression((Expression)injectExpression, (Expression)equalsTos.get(i));
                    }
                }

                if (currentExpression == null) {
                    return (Expression)injectExpression;
                } else {
                    return currentExpression instanceof OrExpression ? new AndExpression(new Parenthesis(currentExpression), (Expression)injectExpression) : new AndExpression(currentExpression, (Expression)injectExpression);
                }
            }
        }
    }
    @Override
    protected Column getAliasColumn(Table table) {
        StringBuilder column = new StringBuilder();
        if (table.getAlias() != null) {
            column.append(table.getAlias().getName());
        } else {
            column.append(table.getName());
        }

        column.append(".").append(super.getTenantLineHandler().getTenantIdColumn());
        return new Column(column.toString());
    }

}


