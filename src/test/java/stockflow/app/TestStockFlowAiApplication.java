package stockflow.app;

import org.springframework.boot.SpringApplication;

public class TestStockFlowAiApplication {

	public static void main(String[] args) {
		SpringApplication.from(StockFlowAiApplication::main).with(TestcontainersConfiguration.class).run(args);
	}

}
