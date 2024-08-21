package scip.route;

import org.apache.camel.builder.RouteBuilder;
import org.springframework.stereotype.Service;
import scip.processor.LogProcessor;

@Service
public class LogRoute extends RouteBuilder {
    @Override
    public void configure() throws Exception {
        from("direct:operation-log")
                .process(new LogProcessor())
                .to("file://log/operation-log?fileExist=Append");

        from("direct:access-log")
                .process(new LogProcessor())
                .to("file://log/access-log?fileExist=Append");
    }
}
