package scip.onlinedev;

import scip.base.entity.VisualdevEntity;
import scip.exception.DataException;
import scip.onlinedev.fallback.OnlineDevApiFallback;
import scip.onlinedev.model.VisualdevModelDataInfoVO;
import scip.utils.FeignName;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.io.IOException;
import java.sql.SQLException;
import java.text.ParseException;

@FeignClient(name = FeignName.VUSUALDEV_SERVER_NAME,fallback = OnlineDevApiFallback.class,path ="/OnlineDev")
public interface OnlineDevApi {

	@PostMapping("/getDetailsDataInfo/{id}/{visualdevId}")
	VisualdevModelDataInfoVO getDetailsDataInfo(@PathVariable("id") String id, @PathVariable("visualdevId") String visualdevId);

	@PostMapping("/infoDataChange/{id}/{visualdevId}")
	VisualdevModelDataInfoVO infoDataChange(@PathVariable("id") String id, @PathVariable("visualdevId") String visualdevId) throws SQLException, DataException, ParseException, IOException;
}
