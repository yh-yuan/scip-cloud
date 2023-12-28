package scip.onlinedev.fallback;


import scip.onlinedev.OnlineDevApi;
import scip.onlinedev.model.VisualdevModelDataInfoVO;
import org.springframework.stereotype.Component;


@Component
public class OnlineDevApiFallback implements OnlineDevApi {


	@Override
	public VisualdevModelDataInfoVO getDetailsDataInfo(String id, String visualdevId) {
		return null;
	}

	@Override
	public VisualdevModelDataInfoVO infoDataChange(String id, String visualdevId) {
		return null;
	}
}
