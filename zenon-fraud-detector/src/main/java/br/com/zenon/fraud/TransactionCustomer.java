package br.com.zenon.fraud;

import java.math.BigDecimal;

public record NossoCliente(String nameOrig, BigDecimal oldbalanceOrg,
                           BigDecimal newbalanceOrig) {
}
