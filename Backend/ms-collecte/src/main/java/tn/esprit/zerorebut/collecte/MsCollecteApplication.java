package tn.esprit.zerorebut.collecte;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class MsCollecteApplication {
    public static void main(String[] args) {
        SpringApplication.run(MsCollecteApplication.class, args);
    }
}
