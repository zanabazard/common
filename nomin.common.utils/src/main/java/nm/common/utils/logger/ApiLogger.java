package nm.common.utils.logger;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class ApiLogger implements Logable {

	public ApiLogger() {

	}

	@Override
	public Logger getLogger() {
		return LoggerFactory.getLogger(this.getClass());
	}
}
