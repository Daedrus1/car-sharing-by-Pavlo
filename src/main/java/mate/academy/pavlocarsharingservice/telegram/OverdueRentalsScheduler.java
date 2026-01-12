package mate.academy.pavlocarsharingservice.telegram;

import java.time.LocalDate;
import java.util.List;
import lombok.RequiredArgsConstructor;
import mate.academy.pavlocarsharingservice.model.Rental;
import mate.academy.pavlocarsharingservice.repository.RentalRepository;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class OverdueRentalsScheduler {
    private final RentalRepository rentalRepository;
    private final TelegramNotificationService telegram;

    @Scheduled(cron = "0 * * * * *", zone = "Europe/Warsaw")
    public void notifyOverdueRentals() {
        LocalDate today = LocalDate.now();
        List<Rental> overdue = rentalRepository
                .findAllByActualReturnDateIsNullAndReturnDateBefore(today);

        if (overdue.isEmpty()) {
            telegram.sendMessage("📭 No rentals overdue today!");
            return;
        }

        for (Rental r : overdue) {
            telegram.sendMessage(
                    "⚠️ Rental overdue!\n"
                            + "rentalId: " + r.getId() + "\n"
                            + "userId: " + r.getUser().getId() + "\n"
                            + "carId: " + r.getCar().getId() + "\n"
                            + "expected return: " + r.getReturnDate()
            );
        }
    }
}