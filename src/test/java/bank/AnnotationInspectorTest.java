package bank;

import bank.annotations.AnnotationInspector;
import bank.application.BankService;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.assertTrue;

class AnnotationInspectorTest {

    @Test
    void printsClassMetadataAndRoles() {
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        PrintStream original = System.out;
        try {
            System.setOut(new PrintStream(buffer, true, StandardCharsets.UTF_8));

            new AnnotationInspector().inspect(BankService.class);
        } finally {
            System.setOut(original);
        }

        String output = buffer.toString(StandardCharsets.UTF_8);
        assertTrue(output.contains("Class: bank.application.BankService"));
        assertTrue(output.contains("Audited: true"));
        assertTrue(output.contains("openAccount"));
        assertTrue(output.contains("closeAccount -> ADMIN"));
    }
}
