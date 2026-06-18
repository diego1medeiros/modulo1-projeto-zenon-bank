package br.com.zenon.fraud;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class ConnectionFactory {

   private ConnectionFactory(){}
   public static Connection getContection()  {

       try {
           return  DriverManager.getConnection("jdbc:mysql://localhost:3306/bank", "root", "senha123");
       } catch (SQLException e) {
           throw new RuntimeException("Erro de conexão " ,e);
       }
   }
}
