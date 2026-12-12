package bank.adapters;

import bank.domain.Transaction;
import bank.dto.TransactionDto;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class TransactionFileExporter {
    private static final String HEADER = "id;from;to;amount;status";

    public void export(Path path, List<Transaction> transactions) throws IOException {
        Path parent = path.getParent();
        if (parent != null) {
            Files.createDirectories(parent);
        }
        List<String> lines = new ArrayList<>();
        lines.add(HEADER);
        transactions.stream()
                .map(TransactionDto::fromDomain)
                .map(dto -> dto.id() + ";" + dto.from() + ";" + dto.to() + ";" + dto.amount() + ";" + dto.status())
                .forEach(lines::add);
        Files.write(path, lines);
    }
}
