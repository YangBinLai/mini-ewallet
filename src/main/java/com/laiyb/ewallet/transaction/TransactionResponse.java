package com.laiyb.ewallet.transaction;

import java.math.BigDecimal;

public record TransactionResponse(Long transactionId, BigDecimal balance) {}

