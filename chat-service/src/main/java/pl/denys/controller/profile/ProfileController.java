package pl.denys.controller.profile;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import pl.denys.dto.user.UserDTO;
import pl.denys.service.profile.ProfileService;

@Slf4j
@RestController
@RequestMapping("/profile")
@RequiredArgsConstructor
public class ProfileController {
    private final ProfileService service;

    @GetMapping
    public ResponseEntity getMyProfile(){
        return service.getMyUserDTO();
    }

    @PutMapping
    public ResponseEntity updateMyProfile(@RequestBody UserDTO userDTO){
        return service.updateMyUser(userDTO);
    }
}
