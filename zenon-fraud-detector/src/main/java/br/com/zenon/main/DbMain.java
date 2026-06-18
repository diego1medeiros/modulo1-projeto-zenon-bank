package br.com.zenon.main;


import br.com.zenon.fraud.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public class DbMain {

     void main() {
         ConnectionFactory.getContection();
         System.out.println("Conexão com DB criado! :)");

         TransactionSQLRepository repository = new TransactionSQLRepository();

         TransactionIngestor transactionIngestor = new TransactionIngestor();

         long starTimeSql = System.nanoTime();
         List<Transaction> transactions = transactionIngestor.read("data/PS_20174392719_1491204439457_log.csv");
         System.out.println(transactions.size());
         System.out.println("iniciando adição no banco de dados");
         transactions.forEach(repository::save);
         long endTimeSql = System.nanoTime();
         System.out.println("tempo de busca - List(ms): " + (endTimeSql - starTimeSql) / 1_000_000.0);

         repository.findByOriginName("C1000001")
                 .ifPresentOrElse(System.out::println, () -> System.out.println("transação não encontrada para: C1000001"));
         repository.findByOriginName("C1234")
                 .ifPresentOrElse(System.out::println, () -> System.out.println("transação não encontrada para: C1234"));



     }

}
