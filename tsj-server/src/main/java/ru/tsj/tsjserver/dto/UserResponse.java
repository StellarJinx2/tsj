package ru.tsj.tsjserver.dto;

import lombok.*;
import ru.tsj.tsjserver.entity.Role;

@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Builder
public class UserResponse {
    private Long id;
    private String username;
    private String fullName;
    private String email;
    private String phone;
    private Role role;
    private boolean active;
}
