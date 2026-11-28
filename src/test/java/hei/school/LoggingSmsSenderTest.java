package hei.school;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

class LoggingSmsSenderTest {

    private final LoggingSmsSender sender = new LoggingSmsSender(false);

    @ParameterizedTest
    @CsvSource({
            "+261 32 00 000 00",
            "+261 33 00 000 01",
            "+261 34 00 000 02",
            "+261 35 00 000 03",
            "+261 36 00 000 04",
            "+261 37 00 000 05",
            "+261 38 00 000 06",
            "+261-34-00-000-07",
            "+261340000008"
    })
    void accepteLesPrefixesMalagasy(String phoneNumber) {
        assertDoesNotThrow(() -> sender.send(phoneNumber, "message"));
    }

    @ParameterizedTest
    @CsvSource({
            "+261 31 00 000 00",
            "+261 39 00 000 00",
            "+261 34 00 000 0",
            "+261 34 00 000 000",
            "261 34 00 000 00",
            "061 34 00 000 00",
            "+262 34 00 000 00",
            "+261 34 aa bbb cc"
    })
    void refuseLesAutresNumeros(String phoneNumber) {
        assertThrows(SmsSendingException.class, () -> sender.send(phoneNumber, "message"));
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = { "   ", "+" })
    void refuseLesNumerosVides(String phoneNumber) {
        assertThrows(SmsSendingException.class, () -> sender.send(phoneNumber, "message"));
    }

    @Test
    void simuleUnePanne() {
        LoggingSmsSender failingSender = new LoggingSmsSender(true);
        assertThrows(SmsSendingException.class,
                () -> failingSender.send("+261 34 00 000 02", "message"));
    }
}
