package bank;

import bank.adapters.TransactionFileExporter;
import bank.domain.AccountNumber;
import bank.domain.Transaction;
import bank.domain.TransactionStatus;
import bank.domain.TransactionType;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TransactionFileExporterTest {

    @TempDir
    Path tempDir;

    @Test
    void createsFileAndDirectory() throws IOException {
        Path path = tempDir.resolve("nested/transactions.csv");
        List<Transaction> transactions = List.of(
                new Transaction(1L, TransactionType.TRANSFER, new AccountNumber("1111111111"), 1000, TransactionStatus.SUCCESS),
                new Transaction(2L, TransactionType.DEPOSIT, new AccountNumber("2222222222"), 50.5, TransactionStatus.REJECTED)
        );

        new TransactionFileExporter().export(path, transactions);

        assertTrue(Files.exists(path));
        List<String> lines = Files.readAllLines(path);
        assertEquals(3, lines.size());
        assertEquals("id;from;to;amount;status", lines.get(0));
        assertEquals("1;1111111111;;1000.0;SUCCESS", lines.get(1));
        assertEquals("2;2222222222;;50.5;REJECTED", lines.get(2));
    }

    @Test
    void writesHeaderForEmptyList() throws IOException {
        Path path = tempDir.resolve("empty.csv");

        new TransactionFileExporter().export(path, List.of());

        assertEquals(List.of("id;from;to;amount;status"), Files.readAllLines(path));
    }
}
