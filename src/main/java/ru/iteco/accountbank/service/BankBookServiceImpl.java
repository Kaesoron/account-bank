package ru.iteco.accountbank.service;

import org.springframework.stereotype.Service;
import ru.iteco.accountbank.controller.dto.BankBookDto;
import ru.iteco.accountbank.exception.BankBookException;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

@Service
public class BankBookServiceImpl implements BankBookService {

    private final Map<Integer, BankBookDto> storage = new HashMap<>();
    private final AtomicInteger idGenerator = new AtomicInteger(1);

    @Override
    public List<BankBookDto> getByUserId(Integer userId) {
        if (userId == null) throw new BankBookException("userId is required");
        return storage.values().stream()
                .filter(bb -> bb.getUserId().equals(userId))
                .collect(Collectors.toList());
    }

    @Override
    public BankBookDto getById(Integer bankBookId) {
        if (bankBookId == null) throw new BankBookException("bankBookId is required");
        BankBookDto bb = storage.get(bankBookId);
        if (bb == null) throw new BankBookException("BankBook with id=" + bankBookId + " not found");
        return bb;
    }

    @Override
    public BankBookDto create(BankBookDto bankBookDto) {
        if (bankBookDto.getUserId() == null || bankBookDto.getNumber() == null) {
            throw new BankBookException("userId and number are required");
        }

        // Проверяем совпадение номера и валюты
        List<BankBookDto> userBooks = getByUserId(bankBookDto.getUserId());
        for (BankBookDto existing : userBooks) {
            if (existing.getNumber().equals(bankBookDto.getNumber())) {
                if (existing.getCurrency().equals(bankBookDto.getCurrency())) {
                    throw new BankBookException("Счет с данной валютой уже имеется: id=" + existing.getId());
                }
            }
        }

        bankBookDto.setId(idGenerator.getAndIncrement());
        storage.put(bankBookDto.getId(), bankBookDto);
        return bankBookDto;
    }

    @Override
    public BankBookDto update(BankBookDto bankBookDto) {
        BankBookDto existing = getById(bankBookDto.getId());
        if (!existing.getNumber().equals(bankBookDto.getNumber())) {
            throw new BankBookException("Номер менять нельзя");
        }
        existing.setUserId(bankBookDto.getUserId());
        existing.setAmount(bankBookDto.getAmount());
        existing.setCurrency(bankBookDto.getCurrency());
        return existing;
    }

    @Override
    public void deleteById(Integer bankBookId) {
        storage.remove(bankBookId);
    }

    @Override
    public void deleteByUserId(Integer userId) {
        storage.values().removeIf(bb -> bb.getUserId().equals(userId));
    }
}