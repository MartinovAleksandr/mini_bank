package bank;

import bank.adapters.JsonStorage;
import bank.dto.AccountDto;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class JsonStorageLoadTest {

    @TempDir
    Path tempDir;

    @Test
    void loadsAccountsFromJson() throws IOException {
        Path path = tempDir.resolve("accounts.json");
        Files.writeString(path, """
                [
                  {"number":"0000000001","owner":"Alice","balance":1000.0,"type":"DebitAccount"},
                  {"number":"0000000002","owner":"Bob","balance":250.5,"type":"CreditAccount"}
                ]
                """);

        List<AccountDto> loaded = new JsonStorage().loadAccounts(path);

        assertEquals(List.of(
                new AccountDto("0000000001", "Alice", 1000.0, "DebitAccount"),
                new AccountDto("0000000002", "Bob", 250.5, "CreditAccount")
        ), loaded);
    }
}
