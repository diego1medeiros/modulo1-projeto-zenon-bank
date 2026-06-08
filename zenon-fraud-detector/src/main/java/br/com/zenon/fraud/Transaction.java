package br.com.zenon.model;

public record Transaction(step, type, amount, nameOrig, oldbalanceOrg,
                          newbalanceOrig, nameDest, oldbalanceDest, newbalanceDest, isFraud, isFlaggedFraud) {
}
