package hei.school;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
public class SmsNotifier {

    private static final Logger log = LoggerFactory.getLogger(SmsNotifier.class);

    private final SmsSender smsSender;

    public SmsNotifier(SmsSender smsSender) {
        this.smsSender = smsSender;
    }

    public void notifyGrade(String phoneNumber, String title, String gradeText) {
        if (phoneNumber == null || phoneNumber.isBlank()) {
            log.warn("[SMS] aucun numéro enregistré pour {}", title);
            return;
        }
        try {
            smsSender.send(phoneNumber, "Votre note pour « " + title + " » est disponible : " + gradeText + "/20.");
        } catch (RuntimeException ex) {
            log.warn("[SMS] échec de l'envoi à {} : {}", phoneNumber, ex.getMessage());
        }
    }
}
