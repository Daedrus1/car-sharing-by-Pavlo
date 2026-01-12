package mate.academy.pavlocarsharingservice;

import mate.academy.pavlocarsharingservice.telegram.TelegramProperties;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

@EnableScheduling
@SpringBootApplication
@EnableConfigurationProperties(TelegramProperties.class)
public class PavloCarSharingServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(PavloCarSharingServiceApplication.class, args);
    }

    public class BcryptGen {
        public static void main(String[] args) {
            System.out.println(new BCryptPasswordEncoder().encode("admin123"));
        }
    }

}
