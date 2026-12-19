package spring_ai_enterprise;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class SpringAiEnterpriseApplication {

	public static void main(String[] args) {
		SpringApplication.run(SpringAiEnterpriseApplication.class, args);
	}

}
