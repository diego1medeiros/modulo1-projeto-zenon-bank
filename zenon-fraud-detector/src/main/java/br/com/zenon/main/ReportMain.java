package br.com.zenon.main;

import br.com.zenon.fraud.TransactionReport;

public class ReportMain {

    static void main() {
        TransactionReport transactionReport = new TransactionReport();
       TransactionReport.Statistics statistics = transactionReport.genereteReport("data/PS_20174392719_1491204439457_log.csv");
        System.out.println("""
                Total de linhas: %d
                Total de fraudes: %d
                Valor Total transacionado: %.2f

                """.formatted(statistics.totalTransactions(),statistics.totalFrauds(),statistics.totalAmount()));
    }
}