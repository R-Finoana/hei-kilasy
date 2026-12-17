package hei.school.infrastructure;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import hei.school.application.GradeNotifier;
import hei.school.application.GradePublished;
import hei.school.domain.PhoneNumber;

/** Adapter: simulated SMS, written in the logs until the provider is chosen. */
@Component
@Order(2)
public class SmsLogGradeNotifier implements GradeNotifier {

    private static final Logger log = LoggerFactory.getLogger(SmsLogGradeNotifier.class);

    @Override
    public void send(GradePublished event) {
        if (event.phone() == null || event.phone().isBlank()) {
            log.warn("[SMS] aucun numéro enregistré pour {}", event.exerciseTitle());
            return;
        }
        PhoneNumber phone = new PhoneNumber(event.phone());
        log.info("[SMS] {} : Votre note pour « {} » est disponible : {}/20.",
                phone.value(), event.exerciseTitle(), String.valueOf(event.grade()).replace('.', ','));
    }
}
