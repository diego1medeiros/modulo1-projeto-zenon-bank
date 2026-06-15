package br.com.zenon.main;

import br.com.zenon.fraud.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class Main {

    static void main() {

        Transaction transaction1 = new Transaction(
                1,
                TransactionType.PAYMENT,
                new BigDecimal("9839.64"),
                new TransactionCustomer(
                        "C1231006815",
                        new BigDecimal("170136.0"),
                        new BigDecimal("160296.36")
                ),
                new TransactionCustomer(
                        "M1979787155",
                        new BigDecimal("0.0"),
                        new BigDecimal("0.0")
                ),
                false,
                false
        );

        Transaction transaction2 = new Transaction(
                743,
                TransactionType.TRANSFER.CASH_OUT,
                new BigDecimal("850002.52"),
                new TransactionCustomer(
                        "C1280323807",
                        new BigDecimal("850002.52"),
                        new BigDecimal("0.0")
                ),
                new TransactionCustomer(
                        "C873221189",
                        new BigDecimal("6510099.11"),
                        new BigDecimal("7360101.63")
                ),
                true,
                false
        );

        System.out.println("Transação 1:");
        System.out.println(transaction1);

        System.out.println();

        System.out.println("Transação 2:");
        System.out.println(transaction2);


        IO.println("______________________________________________________________________");

        TransactionIngestor transactionIngestor = new TransactionIngestor();
        List<Transaction> transactions = transactionIngestor.read("data/PS_20174392719_1491204439457_log.csv");
        System.out.println(transactions.size());
        transactions.stream().limit(10).forEach(System.out::println);

        List<Transaction> transactionsBadData = transactionIngestor.read("data/paysim_with_bad_data.csv");
        transactionsBadData.forEach(System.out::println);
        System.out.println(transactionsBadData.size());
        IO.println("______________________________________________________________________");

        FraudAnalyzer fraudAnalyzer = new FraudAnalyzer(transactions);

        long fruadCount = fraudAnalyzer.countFraudes();
        System.out.println("Total de fraudes " + fruadCount);

        List<BigDecimal> highestFruads = fraudAnalyzer.findHighestValueFradusAmounts(3);
        System.out.println("Top 3 fraudes de maior valor");
        highestFruads.forEach(amout-> System.out.println("- %.2f".formatted(amout)));

        System.out.println("Top 5 suspeitos");

        List<String> suspiciousClients = fraudAnalyzer.findTopSuspiciousClients(5);
        suspiciousClients.forEach(System.out::println);

        BigDecimal prejuizos = fraudAnalyzer.calculateTotalFraudLoss();
        System.out.println("Total de prejuizos " + prejuizos);

        Map<TransactionType,Long> fraudCountByType =fraudAnalyzer.countFraudsByType();
        System.out.println("Fraudes por Tipo");
        fraudCountByType.forEach((type, count)->System.out.println("- %s: %d".formatted(type,count)));

        IO.println("______________________________________________________________________");


        TransactionRepository listRepository;
        listRepository = new TransactionListRepository(transactions);

       long starTimeList = System.nanoTime();
        String notFoundOriginName = "C12345";
        listRepository.findByOriginName(notFoundOriginName).ifPresentOrElse(System.out::println,
                () -> System.out.println("Transação não encontrada para o cliente " + notFoundOriginName));

        String existingOriginName = "C1868032458";
        listRepository.findByOriginName(existingOriginName).ifPresentOrElse(System.out::println,
                () -> System.out.println("Transação não encontrada para o cliente " + existingOriginName));
        long endTimeList = System.nanoTime();
        System.out.println("tempo de busca - List(ms): " + (endTimeList - starTimeList)/1_000_000.0);


        listRepository = new TransactionMapRepository(transactions);

        long starTimeMap = System.nanoTime();
       // String existingOriginName = "C1868032458";
        listRepository.findByOriginName(existingOriginName).ifPresentOrElse(System.out::println,
                () -> System.out.println("Transação não encontrada para o cliente " + existingOriginName));

        long endTimeMap = System.nanoTime();
        System.out.println("tempo de busca - List(ms): " + (endTimeMap - starTimeMap)/1_000_000.0);

    }



}



