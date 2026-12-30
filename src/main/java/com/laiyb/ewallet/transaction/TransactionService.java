package com.laiyb.ewallet.transaction;

import com.laiyb.ewallet.user.User;
import com.laiyb.ewallet.user.UserRepository;
import com.laiyb.ewallet.wallet.Wallet;
import com.laiyb.ewallet.wallet.WalletRepository;
import jakarta.transaction.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;

@Service
public class TransactionService {
    private final WalletRepository wallets;
    private final UserRepository users;
    private final WalletTransactionRepository transactions;
    private final LedgerEntryRepository ledger;

    public TransactionService(WalletRepository wallets, UserRepository users,
                              WalletTransactionRepository transactions,
                              LedgerEntryRepository ledger) {
        this.wallets = wallets;
        this.users = users;
        this.transactions = transactions;
        this.ledger = ledger;
    }

    @Transactional
    public TransactionResponse topUp(Long userId, BigDecimal amount) {
        Wallet wallet = lockWallet(userId);
        wallet.credit(amount);

        var tx = transactions.save(new WalletTransaction(TransactionType.TOP_UP, amount));
        ledger.save(new LedgerEntry(tx.getId(), wallet.getId(), amount, wallet.getBalance()));
        return new TransactionResponse(tx.getId(), wallet.getBalance());
    }

    @Transactional
    public TransactionResponse transfer(Long senderId, String recipientEmail, BigDecimal amount) {
        User recipient = users.findByEmail(recipientEmail)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Recipient not found"));
        if (recipient.getId().equals(senderId)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Cannot transfer to yourself");
        }

//        Wallet from = lockWallet(senderId);
//        Wallet to = lockWallet(recipient.getId());
        Long recipientId = recipient.getId();
        Wallet from;
        Wallet to;
        if (senderId < recipientId) {
            from = lockWallet(senderId);
            to = lockWallet(recipientId);
        } else {
            to = lockWallet(recipientId);
            from = lockWallet(senderId);
        }
        from.debit(amount);
        to.credit(amount);

        var tx = transactions.save(new WalletTransaction(TransactionType.TRANSFER, amount));
        ledger.save(new LedgerEntry(tx.getId(), from.getId(), amount.negate(), from.getBalance()));
        ledger.save(new LedgerEntry(tx.getId(), to.getId(), amount, to.getBalance()));
        return new TransactionResponse(tx.getId(), from.getBalance());
    }

//    private Wallet walletOf(Long userId) {
//        return wallets.findByUserId(userId)
//                .orElseThrow(() -> new ResponseStatusException(
//                        HttpStatus.NOT_FOUND, "Wallet not found"));
//    }
    private Wallet lockWallet(Long userId) {
        return wallets.findByUserIdForUpdate(userId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Wallet not found"));
    }
}
