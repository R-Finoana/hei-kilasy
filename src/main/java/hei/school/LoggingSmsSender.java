package hei.school;

import java.util.regex.Pattern;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class LoggingSmsSender implements SmsSender {

    private static final Logger log = LoggerFactory.getLogger(LoggingSmsSender.class);
    private static final Pattern MADAGASCAR_NUMBER = Pattern.compile("^\\+2613[2-8]\\d{7}$");

    private final boolean simulateFailure;

    public LoggingSmsSender(@Value("${sms.simulate-failure:false}") boolean simulateFailure) {
        this.simulateFailure = simulateFailure;
    }

    @Override
    public void send(String phoneNumber, String message) {
        if (phoneNumber == null) {
            throw new SmsSendingException("Numéro SMS absent");
        }
        String normalized = phoneNumber.replaceAll("[\\s.-]", "");
        if (!MADAGASCAR_NUMBER.matcher(normalized).matches()) {
            throw new SmsSendingException("Numéro SMS invalide : " + phoneNumber);
        }
        if (simulateFailure) {
            throw new SmsSendingException("Panne SMS simulée");
        }
        log.info("[SMS] {} : {}", phoneNumber, message);
    }
}
