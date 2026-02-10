package ru.tsj.tsjserver.dto;

import lombok.*;
import ru.tsj.tsjserver.entity.Role;

@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Builder
public class UserUpdateRequest {
    private String password;
    private String fullName;
    private String email;
    private String phone;
    private Role role;
    private Boolean active;
}
