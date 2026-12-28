package pl.denys.dto.user;

import lombok.Data;

@Data
public class UserDTO {
    private String uuid;
    private String username;
    private String firstName;
    private String lastName;
    private String email;
    private String bio;
}
