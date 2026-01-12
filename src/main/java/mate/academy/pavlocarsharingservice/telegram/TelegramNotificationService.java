package mate.academy.pavlocarsharingservice.telegram;

import java.net.URI;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.util.UriComponentsBuilder;

@Service
@RequiredArgsConstructor
public class TelegramNotificationService {
    private final TelegramProperties props;
    private final RestClient restClient = RestClient.create();

    public void sendMessage(String text) {
        if (!props.enabled()) {
            return;
        }
        if (props.botToken() == null || props.botToken().isBlank()
                || props.chatId() == null || props.chatId().isBlank()) {
            return;
        }

        URI uri = UriComponentsBuilder
                .fromHttpUrl("https://api.telegram.org")
                .pathSegment("bot" + props.botToken(), "sendMessage")
                .build()
                .toUri();

        restClient.post()
                .uri(uri)
                .body(java.util.Map.of(
                        "chat_id", props.chatId(),
                        "text", text
                ))
                .retrieve()
                .toBodilessEntity();
    }

}
