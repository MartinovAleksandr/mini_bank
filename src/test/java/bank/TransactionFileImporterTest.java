package bank;

import bank.adapters.TransactionFileImporter;
import bank.dto.TransactionDto;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TransactionFileImporterTest {

    @TempDir
    Path tempDir;

    @Test
    void skipsHeaderAndParsesLines() throws IOException {
        Path path = tempDir.resolve("transactions.csv");
        Files.write(path, List.of(
                "id;from;to;amount;status",
                "1;1111111111;2222222222;1000.0;SUCCESS",
                "2;3333333333;;50,5;REJECTED".replace(',', '.')
        ));

        List<TransactionDto> loaded = new TransactionFileImporter().load(path);

        assertEquals(2, loaded.size());
        assertEquals(new TransactionDto(1, "1111111111", "2222222222", 1000.0, "SUCCESS"), loaded.get(0));
        assertEquals(new TransactionDto(2, "3333333333", "", 50.5, "REJECTED"), loaded.get(1));
    }

    @Test
    void skipsMalformedLines() throws IOException {
        Path path = tempDir.resolve("bad.csv");
        Files.write(path, List.of(
                "id;from;to;amount;status",
                "1;1111111111;;100;SUCCESS",
                "not-a-number;2222222222;;50;SUCCESS",
                "2;2222222222;;abc;SUCCESS",
                "3;2222222222;;10;UNKNOWN",
                "broken"
        ));

        List<TransactionDto> loaded = new TransactionFileImporter().load(path);

        assertEquals(1, loaded.size());
        assertEquals(1L, loaded.get(0).id());
    }

    @Test
    void emptyFileAfterHeaderReturnsEmptyList() throws IOException {
        Path path = tempDir.resolve("empty.csv");
        Files.write(path, List.of("id;from;to;amount;status"));

        assertTrue(new TransactionFileImporter().load(path).isEmpty());
    }

    @Test
    void countsSuccessfulLines() throws IOException {
        Path path = tempDir.resolve("count.csv");
        Files.write(path, List.of(
                "id;from;to;amount;status",
                "1;1111111111;;100;SUCCESS",
                "2;2222222222;;100;REJECTED",
                "3;3333333333;;100;SUCCESS"
        ));

        assertEquals(2, new TransactionFileImporter().countSuccessful(path));
    }
}
