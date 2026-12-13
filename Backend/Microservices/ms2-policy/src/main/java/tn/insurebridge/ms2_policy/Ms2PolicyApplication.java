package tn.insurebridge.ms2_policy;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.servers.Server;
import org.springframework.cloud.openfeign.EnableFeignClients;

@OpenAPIDefinition(
		servers = {
				@Server(url = "http://localhost:8089", description = "API Gateway")
		}
)

@EnableFeignClients
@SpringBootApplication
public class Ms2PolicyApplication {

	public static void main(String[] args) {
		SpringApplication.run(Ms2PolicyApplication.class, args);
	}

}