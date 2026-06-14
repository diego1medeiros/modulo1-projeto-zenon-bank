package br.com.zenon.fraud;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class FraudAnalyzer {

    private final List<Transaction> transactions;

    public FraudAnalyzer(List<Transaction> transactions) {
        Objects.requireNonNull(transactions);
        this.transactions = transactions;

    }

    public long countFraudes() {
        return fraudStrean().count();
    }

    public List<BigDecimal> findHighestValueFradusAmounts(int limit) {
        return highValueFraudStream()
                .map(Transaction::amount).limit(limit).toList();
    }


    public List<String> findTopSuspiciousClients(int limit) {
        return highValueFraudStream().map(transaction -> transaction.origin().name()).distinct().limit(limit).toList();
    }

    public BigDecimal calculateTotalFraudLoss() {
        return fraudStrean()
                .map(Transaction::amount).reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public Map<TransactionType, Long> countFraudsByType() {
        return fraudStrean()
                .collect(Collectors.groupingBy(Transaction::type,Collectors.counting()));

    }

    private Stream<Transaction> fraudStrean() {
        return transactions.stream().filter(Transaction::isFraud);
    }

    private Stream<Transaction> highValueFraudStream() {
        return fraudStrean()
                .sorted(Comparator.comparing(Transaction::amount).reversed());
    }
}



