package tn.esprit.zerorebut.msdons.config;

import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableFeignClients(basePackages = "tn.esprit.zerorebut.msdons.client")
public class FeignConfig {
}
