package br.com.zenon.fraud;

import javax.print.DocFlavor;
import java.io.FileInputStream;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class TransactionIngestor {

    public List<Transaction> read(String filname) {

        Path path = Path.of(filname);
        try {
            List<String> lines = Files.readAllLines(path);

            return lines.stream().skip(1).limit(1000).map(this::parseTransaction).toList();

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

    private Transaction parseTransaction(String line) {
        String[] chunks = line.split(",");
        int step = Integer.parseInt(chunks[0]);
        TransactionType type = TransactionType.valueOf(chunks[1]);
        BigDecimal amout = new BigDecimal(chunks[2]);
        TransactionCustomer origin = new TransactionCustomer(chunks[3], new BigDecimal(chunks[4]), new BigDecimal(chunks[5]));
        TransactionCustomer recipient = new TransactionCustomer(chunks[6], new BigDecimal(chunks[7]), new BigDecimal(chunks[8]));
        boolean isFraud = "1".equals(chunks[9]);
        boolean isFlaggedFraud = "1".equals(chunks[10]);

        return new Transaction(step, type, amout, origin, recipient, isFraud, isFlaggedFraud);

    }


}
