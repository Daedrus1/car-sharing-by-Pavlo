package mate.academy.pavlocarsharingservice.telegram;

import lombok.RequiredArgsConstructor;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class TelegramStartupTest implements ApplicationRunner {
    private final TelegramNotificationService telegram;

    @Override
    public void run(ApplicationArguments args) {
        telegram.sendMessage("🚀 Telegram подключён и работает!");
    }
}
