package mate.academy.pavlocarsharingservice.telegram;

import java.net.URI;
import java.util.Map;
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
                .queryParam("chat_id", props.chatId())
                .queryParam("text", text)
                .build(true)
                .toUri();

        restClient.post()
                .uri(uri)
                .body(Map.of())
                .retrieve()
                .toBodilessEntity();
    }
}
