package com.urbancompany.dto.response;

import com.urbancompany.model.User;
import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserResponse {

    private Long userId;
    private String name;
    private String email;
    private String phone;
    private User.Role role;
    private boolean active;
    private LocalDateTime createdAt;
}
