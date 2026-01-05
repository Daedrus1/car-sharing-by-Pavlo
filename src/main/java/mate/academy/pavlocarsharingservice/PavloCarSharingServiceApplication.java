package mate.academy.pavlocarsharingservice;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

@SpringBootApplication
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
