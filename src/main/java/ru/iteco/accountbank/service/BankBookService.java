package ru.iteco.accountbank.service;

import ru.iteco.accountbank.controller.dto.BankBookDto;

import java.util.List;

public interface BankBookService {
    List<BankBookDto> getByUserId(Integer userId);
    BankBookDto getById(Integer bankBookId);
    BankBookDto create(BankBookDto bankBookDto);
    BankBookDto update(BankBookDto bankBookDto);
    void deleteById(Integer bankBookId);
    void deleteByUserId(Integer userId);
}
