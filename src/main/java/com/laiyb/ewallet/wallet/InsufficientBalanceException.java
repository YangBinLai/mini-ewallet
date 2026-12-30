package com.laiyb.ewallet.wallet;

public class InsufficientBalanceException extends RuntimeException {
    public InsufficientBalanceException() { super("Insufficient balance"); }
}
