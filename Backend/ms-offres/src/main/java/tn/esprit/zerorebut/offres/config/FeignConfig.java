package tn.esprit.zerorebut.offres.config;

import feign.Request;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.concurrent.TimeUnit;

/**
 * Active les clients OpenFeign du package client.
 * Dans une classe séparée (et non sur la classe main) pour que les tests @WebMvcTest ne la chargent pas.
 */
@Configuration
@EnableFeignClients(basePackages = "tn.esprit.zerorebut.offres.client")
public class FeignConfig {

    /** Délais courts : si MS1 ne répond pas, on échoue vite au lieu de bloquer la requête. */
    @Bean
    public Request.Options feignOptions() {
        return new Request.Options(3, TimeUnit.SECONDS, 5, TimeUnit.SECONDS, true);
    }
}
