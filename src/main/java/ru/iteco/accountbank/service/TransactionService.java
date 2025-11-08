package ru.iteco.accountbank.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import ru.iteco.accountbank.model.entity.BankBookEntity;
import ru.iteco.accountbank.model.entity.UserEntity;
import ru.iteco.accountbank.repository.BankBookRepository;
import ru.iteco.accountbank.repository.CurrencyRepository;
import ru.iteco.accountbank.repository.UserRepository;

import javax.transaction.Transactional;
import java.math.BigDecimal;
import java.util.Optional;

@Service
public class TransactionService {

    private final BankBookRepository bankBookRepository;
    private final UserRepository userRepository;

    public TransactionService(BankBookRepository bankBookRepository, UserRepository userRepository) {
        this.bankBookRepository = bankBookRepository;
        this.userRepository = userRepository;
    }

    public enum TransactionStatus {
        PROCESSING,
        SUCCESSFUL,
        DECLINED
    }

    @Transactional
    public TransactionStatus transferBetweenBankBooks(Integer sourceBankBookId, Integer targetBankBookId, BigDecimal amount) {
        Optional<BankBookEntity> sourceOpt = bankBookRepository.findById(sourceBankBookId);
        Optional<BankBookEntity> targetOpt = bankBookRepository.findById(targetBankBookId);

        if (sourceOpt.isEmpty() || targetOpt.isEmpty()) {
            return TransactionStatus.DECLINED;
        }

        BankBookEntity source = sourceOpt.get();
        BankBookEntity target = targetOpt.get();

        // Проверка валюты
        if (!source.getCurrency().getId().equals(target.getCurrency().getId())) {
            return TransactionStatus.DECLINED;
        }

        // Проверка баланса
        if (source.getAmount().compareTo(amount) < 0) {
            return TransactionStatus.DECLINED;
        }

        source.setAmount(source.getAmount().subtract(amount));
        target.setAmount(target.getAmount().add(amount));

        bankBookRepository.save(source);
        bankBookRepository.save(target);

        return TransactionStatus.SUCCESSFUL;
    }

    @Transactional
    public TransactionStatus transferBetweenUsers(Integer sourceUserId, Integer targetUserId, BigDecimal amount, Integer currencyId) {
        Optional<UserEntity> sourceUserOpt = userRepository.findById(sourceUserId);
        Optional<UserEntity> targetUserOpt = userRepository.findById(targetUserId);

        if (sourceUserOpt.isEmpty() || targetUserOpt.isEmpty()) {
            return TransactionStatus.DECLINED;
        }

        UserEntity sourceUser = sourceUserOpt.get();
        UserEntity targetUser = targetUserOpt.get();

        // Найти счет у исходного пользователя
        Optional<BankBookEntity> sourceBankBookOpt = sourceUser.getBankBooks().stream()
                .filter(b -> b.getCurrency().getId().equals(currencyId))
                .findFirst();

        // Найти счет у целевого пользователя
        Optional<BankBookEntity> targetBankBookOpt = targetUser.getBankBooks().stream()
                .filter(b -> b.getCurrency().getId().equals(currencyId))
                .findFirst();

        if (sourceBankBookOpt.isEmpty() || targetBankBookOpt.isEmpty()) {
            return TransactionStatus.DECLINED;
        }

        BankBookEntity sourceBankBook = sourceBankBookOpt.get();
        BankBookEntity targetBankBook = targetBankBookOpt.get();

        // Проверка баланса
        if (sourceBankBook.getAmount().compareTo(amount) < 0) {
            return TransactionStatus.DECLINED;
        }

        sourceBankBook.setAmount(sourceBankBook.getAmount().subtract(amount));
        targetBankBook.setAmount(targetBankBook.getAmount().add(amount));

        bankBookRepository.save(sourceBankBook);
        bankBookRepository.save(targetBankBook);

        return TransactionStatus.SUCCESSFUL;
    }
}