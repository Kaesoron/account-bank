package ru.iteco.accountbank;

import org.springframework.boot.autoconfigure.SpringBootApplication;
import ru.iteco.accountbank.model.UserDto;

import javax.validation.ConstraintViolation;
import javax.validation.Validation;
import javax.validation.Validator;
import javax.validation.ValidatorFactory;
import java.util.Set;

@SpringBootApplication
public class AccountBankApplication {

    public static void main(String[] args) {
        ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
        Validator validator = factory.getValidator();

        // Пример 1: Создание нового пользователя (id должен быть null)
        UserDto newUser = UserDto.builder()
                .id(1) // ошибка: при создании id должен быть null
                .name("") // ошибка: имя не должно быть пустым
                .email("invalid-email") // ошибка: невалидный email
                .build();

        Set<ConstraintViolation<UserDto>> violations = validator.validate(newUser, Create.class);
        if (!violations.isEmpty()) {
            violations.forEach(v -> System.out.println(v.getPropertyPath() + ": " + v.getMessage()));
        } else {
            System.out.println("Create validation passed");
        }

        // Пример 2: Обновление пользователя (id обязателен)
        UserDto updateUser = UserDto.builder()
                .id(null) // ошибка: id обязателен при обновлении
                .name("John Doe")
                .email("john@example.com")
                .build();

        violations = validator.validate(updateUser, Update.class);
        if (!violations.isEmpty()) {
            violations.forEach(v -> System.out.println(v.getPropertyPath() + ": " + v.getMessage()));
        } else {
            System.out.println("Update validation passed");
        }
    }

    // Группы валидации
    public interface Create {
    }

    public interface Update {
    }
}
