package com.goprepared.api.service;

import com.goprepared.api.domain.Journey;
import com.goprepared.api.repository.ChecklistItemRepository;
import com.goprepared.api.repository.JourneyRepository;
import java.time.LocalDate;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
public class ReminderJobService {

    private final JourneyRepository journeyRepository;
    private final ChecklistItemRepository checklistItemRepository;
    private final NotificationService notificationService;

    @Scheduled(cron = "0 0 8 * * *")
    @Transactional
    public void sendDailyReminders() {
        LocalDate today = LocalDate.now();
        for (Journey journey : journeyRepository.findAll()) {
            long total = checklistItemRepository.countByJourney(journey);
            long done = checklistItemRepository.countByJourneyAndCompletedTrue(journey);
            if (total > 0 && done < total) {
                notificationService.notify(
                        journey.getUser(),
                        journey,
                        "CHECKLIST",
                        "Checklist still open",
                        journey.getTitle() + " has " + (total - done) + " incomplete items.");
            }
            if (journey.getEventDate() != null) {
                long days = java.time.temporal.ChronoUnit.DAYS.between(today, journey.getEventDate());
                if (days == 3 || days == 1) {
                    notificationService.notify(
                            journey.getUser(),
                            journey,
                            "REMINDER",
                            journey.getTitle() + " is in " + days + " day" + (days == 1 ? "" : "s"),
                            "Review your preparation deck and checklist before the day.");
                }
            }
        }
        log.info("Reminder job completed");
    }
}
