package br.com.zenon.fraud;


import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class TransactionSQLRepository implements TransactionRepository {

    private final List<Transaction> transactions = new ArrayList<>();

    @Override
    public Optional<Transaction> findByOriginName(String originName) {
        String sql = """
                SELECT id, step, `type`, amount, name_origin,
                old_balance_origin, new_balance_origin, name_recipient,
                old_balance_recipient, new_balance_recipient, is_fraud, is_flagged_fraud
                    FROM bank.transactions
                    WHERE name_origin = ?
                    LIMIT 1;
                """;

        try (Connection conn = ConnectionFactory.getContection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, originName);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    Transaction transaction = mapResultSetToTransaction(rs);
                    return Optional.of(transaction);
                } else {
                    System.out.println("Transação não encontrada para origin: " + originName);
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao buscar transação", e);
        }
        return Optional.empty();
    }

    private Transaction mapResultSetToTransaction(ResultSet rs) {
        try {
           return new  Transaction(
                    rs.getInt("step"),
                     TransactionType.valueOf(rs.getString("type")),
                     rs.getBigDecimal("amount"),
                     new TransactionCustomer(
                             rs.getString("name_origin"),
                             rs.getBigDecimal("old_balance_origin"),
                             rs.getBigDecimal("new_balance_origin")
                     ),
                     new TransactionCustomer(
                             rs.getString("name_recipient"),
                             rs.getBigDecimal("old_balance_recipient"),
                             rs.getBigDecimal("new_balance_recipient")
                     ),
                     rs.getBoolean("is_fraud"),
                     rs.getBoolean("is_flagged_fraud")
                         );
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }


    @Override
    public void save(Transaction transaction) {

        String sql = """
                INSERT into transactions(step ,`type`,amount,name_origin,old_balance_origin,new_balance_origin,name_recipient,
                old_balance_recipient,new_balance_recipient,is_fraud,is_flagged_fraud )
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?);
                """;

        try (Connection conn = ConnectionFactory.getContection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, transaction.step());
            ps.setString(2, transaction.type().name());
            ps.setBigDecimal(3, transaction.amount());

            ps.setString(4, transaction.origin().name());
            ps.setBigDecimal(5, transaction.origin().oldBalance());
            ps.setBigDecimal(6, transaction.origin().newBalance());

            ps.setString(7, transaction.recipient().name());
            ps.setBigDecimal(8, transaction.recipient().oldBalance());
            ps.setBigDecimal(9, transaction.recipient().newBalance());

            ps.setBoolean(10, transaction.isFraud());
            ps.setBoolean(11, transaction.isFlaggedFraud());

            ps.execute();

        } catch (SQLException e) {
            throw new RuntimeException("Erro ao salvar transação", e);
        }
    }



}

