package bank;

import bank.adapters.JsonStorage;
import bank.dto.AccountDto;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertTrue;

class JsonStorageSaveTest {

    @TempDir
    Path tempDir;

    @Test
    void savesAccountsAsJson() throws IOException {
        Path path = tempDir.resolve("data/accounts.json");
        List<AccountDto> accounts = List.of(
                new AccountDto("0000000001", "Alice", 1000, "DebitAccount")
        );

        new JsonStorage().saveAccounts(path, accounts);

        assertTrue(Files.exists(path));
        String json = Files.readString(path);
        assertTrue(json.contains("\"number\" : \"0000000001\""));
        assertTrue(json.contains("\"owner\" : \"Alice\""));
    }
}
