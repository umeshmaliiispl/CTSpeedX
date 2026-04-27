package com.iispl.entity;

import java.time.LocalDateTime;

public final class Batch {

	private final String transactionType;
	private final double transactionAmount;
	private final String transactionStatus;
	private final LocalDateTime transactionTimestamp;

	public Batch(String transactionType, double transactionAmount, String transactionStatus) {
		this.transactionType = transactionType;
		this.transactionAmount = transactionAmount;
		this.transactionStatus = transactionStatus;
		this.transactionTimestamp = LocalDateTime.now();
	}


	public String getTransactionType() {
		return transactionType;
	}

	public double getTransactionAmount() {
		return transactionAmount;
	}

	public String getTransactionStatus() {
		return transactionStatus;
	}

	public LocalDateTime getTransactionTimestamp() {
		return transactionTimestamp;
	}
}