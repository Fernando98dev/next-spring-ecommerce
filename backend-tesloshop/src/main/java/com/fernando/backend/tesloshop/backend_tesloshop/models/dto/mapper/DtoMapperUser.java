package com.fernando.backend.tesloshop.backend_tesloshop.models.dto.mapper;

import com.fernando.backend.tesloshop.backend_tesloshop.models.dto.UserDto;
import com.fernando.backend.tesloshop.backend_tesloshop.models.entities.User;

public class DtoMapperUser {

    private User user;

    private DtoMapperUser() {
    }

    public static DtoMapperUser builder() {
        return new DtoMapperUser();
    }

    public DtoMapperUser setUser(User user) {
        this.user = user;
        return this;
    }

    public UserDto build() {
        if (user == null) {
            throw new RuntimeException("Debe pasar el entity user!");
        }
        boolean isAdmin = user.getRole()
                .equals("ADMIN");
        return new UserDto(this.user.getId(), user.getUsername(), user.getEmail(), isAdmin);
    }

}
