package ru.iteco.accountbank.model;

import lombok.Builder;
import lombok.Data;

import javax.validation.constraints.Email;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Null;

@Data
@Builder
public class UserDto {

    // При создании id должно быть null, при обновлении — не null
    @Null(groups = Create.class)
    @NotNull(groups = Update.class)
    private Integer id;

    @NotBlank(message = "Name must not be blank", groups = {Create.class, Update.class})
    private String name;

    @Email(message = "Email must be valid", groups = {Create.class, Update.class})
    @NotBlank(message = "Email must not be blank", groups = {Create.class, Update.class})
    private String email;

    // Интерфейсы для групп валидации
    public interface Create {}
    public interface Update {}

}
