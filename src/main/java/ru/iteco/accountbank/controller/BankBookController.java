package ru.iteco.accountbank.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ru.iteco.accountbank.controller.dto.BankBookDto;
import ru.iteco.accountbank.controller.dto.ErrorDto;
import ru.iteco.accountbank.exception.BankBookException;
import ru.iteco.accountbank.service.BankBookService;

@RestController
@RequestMapping("/bank-book")
@RequiredArgsConstructor
public class BankBookController {

    private final BankBookService bankBookService;

    @GetMapping("/by-user-id/{userId}")
    public ResponseEntity<?> getByUserId(@PathVariable Integer userId) {
        try {
            return ResponseEntity.ok(bankBookService.getByUserId(userId));
        } catch (BankBookException e) {
            return ResponseEntity.badRequest().body(new ErrorDto("BAD_REQUEST", e.getMessage()));
        }
    }

    @GetMapping("/{bankBookId}")
    public ResponseEntity<?> getById(@PathVariable Integer bankBookId) {
        try {
            return ResponseEntity.ok(bankBookService.getById(bankBookId));
        } catch (BankBookException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new ErrorDto("NOT_FOUND", e.getMessage()));
        }
    }

    @PostMapping
    public ResponseEntity<?> create(@RequestBody BankBookDto dto) {
        try {
            return ResponseEntity.status(HttpStatus.CREATED).body(bankBookService.create(dto));
        } catch (BankBookException e) {
            return ResponseEntity.badRequest().body(new ErrorDto("BAD_REQUEST", e.getMessage()));
        }
    }

    @PutMapping
    public ResponseEntity<?> update(@RequestBody BankBookDto dto) {
        try {
            return ResponseEntity.ok(bankBookService.update(dto));
        } catch (BankBookException e) {
            return ResponseEntity.badRequest().body(new ErrorDto("BAD_REQUEST", e.getMessage()));
        }
    }

    @DeleteMapping("/{bankBookId}")
    public ResponseEntity<Void> delete(@PathVariable Integer bankBookId) {
        bankBookService.deleteById(bankBookId);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/by-user-id/{userId}")
    public ResponseEntity<Void> deleteByUserId(@PathVariable Integer userId) {
        bankBookService.deleteByUserId(userId);
        return ResponseEntity.noContent().build();
    }
}
