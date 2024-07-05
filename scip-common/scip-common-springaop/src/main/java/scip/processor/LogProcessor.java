package scip.processor;

import com.alibaba.fastjson.JSON;
import org.apache.camel.Exchange;
import org.apache.camel.Message;
import org.apache.camel.Processor;
import scip.base.entity.LogEntity;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

import static org.apache.camel.language.constant.ConstantLanguage.constant;

public class LogProcessor implements Processor {
    @Override
    public void process(Exchange exchange) throws Exception {
        LocalDate date = LocalDate.now();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyyMMdd");
        String logDate = date.format(formatter);
        Message camelMsg = exchange.getMessage();
        String record = camelMsg.getBody(String.class);
        exchange.getIn().setHeader(Exchange.FILE_NAME, constant("operation-" + logDate + ".log"));
        exchange.getIn().setBody(record + "\n");
    }
}
