package bank;

import bank.adapters.JsonStorage;
import bank.dto.AccountDto;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class JsonStorageRoundTripTest {

    @TempDir
    Path tempDir;

    @Test
    void roundTripPreservesMeaning() throws IOException {
        Path path = tempDir.resolve("round-trip.json");
        JsonStorage storage = new JsonStorage();
        List<AccountDto> source = List.of(
                new AccountDto("0000000001", "Alice", 1000.0, "DebitAccount")
        );

        storage.saveAccounts(path, source);
        List<AccountDto> restored = storage.loadAccounts(path);

        assertEquals(source, restored);
    }

    @Test
    void roundTripSupportsEmptyList() throws IOException {
        Path path = tempDir.resolve("empty.json");
        JsonStorage storage = new JsonStorage();

        storage.saveAccounts(path, List.of());

        assertTrue(storage.loadAccounts(path).isEmpty());
    }

    @Test
    void roundTripSupportsDifferentAccountTypes() throws IOException {
        Path path = tempDir.resolve("types.json");
        JsonStorage storage = new JsonStorage();
        List<AccountDto> source = List.of(
                new AccountDto("0000000011", "Debit", 100.0, "DebitAccount"),
                new AccountDto("0000000012", "Savings", 2000.0, "SavingsAccount"),
                new AccountDto("0000000013", "Credit", -500.0, "CreditAccount")
        );

        storage.saveAccounts(path, source);

        assertEquals(source, storage.loadAccounts(path));
    }

    @Test
    void invalidJsonIsRejected() throws IOException {
        Path path = tempDir.resolve("broken.json");
        Files.writeString(path, "{ not json ");

        assertThrows(IOException.class, () -> new JsonStorage().loadAccounts(path));
    }

    @Test
    void missingFileIsReported() {
        Path path = tempDir.resolve("missing.json");

        assertThrows(FileNotFoundException.class, () -> new JsonStorage().loadAccounts(path));
    }
}
