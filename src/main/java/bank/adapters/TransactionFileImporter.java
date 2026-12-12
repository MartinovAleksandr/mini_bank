package bank.adapters;

import bank.domain.TransactionStatus;
import bank.dto.TransactionDto;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

public class TransactionFileImporter {

    public List<TransactionDto> load(Path path) throws IOException {
        List<String> lines = Files.readAllLines(path);
        List<TransactionDto> result = new ArrayList<>();
        for (int i = 1; i < lines.size(); i++) {
            String line = lines.get(i).trim();
            if (line.isEmpty()) {
                continue;
            }
            String[] parts = line.split(";", -1);
            if (parts.length < 5) {
                continue;
            }
            try {
                long id = Long.parseLong(parts[0].trim());
                double amount = Double.parseDouble(parts[3].trim());
                String status = parts[4].trim();
                TransactionStatus.valueOf(status);
                result.add(new TransactionDto(id, parts[1].trim(), parts[2].trim(), amount, status));
            } catch (IllegalArgumentException ignored) {
                // malformed line is skipped
            }
        }
        return result;
    }

    public long countSuccessful(Path path) throws IOException {
        try (Stream<String> lines = Files.lines(path)) {
            return lines.filter(line -> line.contains("SUCCESS")).count();
        }
    }
}
