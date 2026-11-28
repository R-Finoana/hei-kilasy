package hei.school;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;

import org.junit.jupiter.api.Test;

class SmsNotifierTest {

    @Test
    void envoieLeMessageAvecLaNoteCalculee() {
        SmsSender sender = mock(SmsSender.class);
        SmsNotifier notifier = new SmsNotifier(sender);

        notifier.notifyGrade("+261 34 00 000 02", "Tri à bulles", "14,4");

        verify(sender).send("+261 34 00 000 02",
                "Votre note pour « Tri à bulles » est disponible : 14,4/20.");
    }

    @Test
    void ignoreUnePanneDuFournisseur() {
        SmsSender sender = mock(SmsSender.class);
        doThrow(new SmsSendingException("panne")).when(sender).send(anyString(), anyString());
        SmsNotifier notifier = new SmsNotifier(sender);

        assertDoesNotThrow(() -> notifier.notifyGrade("+261 34 00 000 02", "Tri à bulles", "14,4"));
    }

    @Test
    void ignoreUnNumeroAbsent() {
        SmsSender sender = mock(SmsSender.class);

        new SmsNotifier(sender).notifyGrade(null, "Tri à bulles", "14,4");

        verifyNoInteractions(sender);
    }
}
