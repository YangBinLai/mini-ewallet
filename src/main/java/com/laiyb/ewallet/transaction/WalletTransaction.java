package com.laiyb.ewallet.transaction;

import jakarta.persistence.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.math.BigDecimal;

@Entity
@Table(name = "transactions")
public class WalletTransaction {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)   // stops Hibernate expecting a MySQL ENUM column
    private TransactionType type;
    @Column(precision = 19, scale = 2)
    private BigDecimal amount;

    protected WalletTransaction() {}

    public WalletTransaction(TransactionType type, BigDecimal amount) {
        this.type = type;
        this.amount = amount;
    }
    public Long getId() { return id; }
}
