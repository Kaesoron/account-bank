package ru.iteco.accountbank.controller.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ErrorDto {
    private String code;
    private String message;

    public static ErrorDto NOT_FOUND(String msg) {
        return new ErrorDto("NOT_FOUND", msg);
    }

    public static ErrorDto BAD_REQUEST(String msg) {
        return new ErrorDto("BAD_REQUEST", msg);
    }
}
