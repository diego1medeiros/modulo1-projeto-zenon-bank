package br.com.zenon.fraud;

import javax.print.DocFlavor;
import java.io.FileInputStream;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.*;

public class TransactionIngestor {

    private static final int FRAUD_LIMIT = 100_000;

    public List<Transaction> read(String filname) {

        Path path = Path.of(filname);
        try {
            List<String> lines = Files.readAllLines(path);

            return lines.stream().skip(1).limit(FRAUD_LIMIT).map(this::parseTransaction).filter(Optional::isPresent).map(Optional::get).toList();

        } catch (Exception e) {
            throw new RuntimeException("Erro ao ler o arquivo " + filname, e);
        }
    }

   /* public List<Transaction> readOldSchool(String filname) {

        ArrayList<Transaction> transactions = new ArrayList<>();

        try (FileInputStream fis = new FileInputStream(filname);
             Scanner scanner = new Scanner(fis)) {
            int lineCount = 0;
            while (scanner.hasNextLine()) {
                String line = scanner.nextLine();

                lineCount++;

                if (lineCount == 1) {
                    continue;
                }
                if (lineCount > 1001) {
                    break;
                }

                var transaction = parseTransaction(line);
                transactions.add(transaction);

            }

        } catch (Exception e) {
            throw new RuntimeException("Erro ao ler o arquivo " + filname, e);
        }
        return transactions;
    }*/

    private Optional<Transaction> parseTransaction(String line) {
        try {
            String[] chunks = line.split(",");
            int step = Integer.parseInt(chunks[0]);
            TransactionType type = TransactionType.valueOf(chunks[1]);

            if (chunks[2] == null || chunks[2].trim().isEmpty()) throw new IllegalArgumentException(" o valor de ammout nao pode ser nulo nem vazio");
            BigDecimal amount = new BigDecimal(chunks[2]);

            TransactionCustomer origin = new TransactionCustomer(chunks[3], new BigDecimal(chunks[4]), new BigDecimal(chunks[5]));
            TransactionCustomer recipient = new TransactionCustomer(chunks[6], new BigDecimal(chunks[7]), new BigDecimal(chunks[8]));
            boolean isFraud = "1".equals(chunks[9]);
            boolean isFlaggedFraud = "1".equals(chunks[10]);

            return Optional.of(new Transaction(step, type, amount, origin, recipient, isFraud, isFlaggedFraud));
        } catch (Exception e) {
            System.err.println("Erro ao fazer parse: " + line + e);
        }
        return Optional.empty();
    }


}
