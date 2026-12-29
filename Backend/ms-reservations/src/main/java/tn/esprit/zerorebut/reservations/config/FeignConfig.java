package tn.esprit.zerorebut.reservations.config;

import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableFeignClients(basePackages = "tn.esprit.zerorebut.reservations.client")
public class FeignConfig {
}
