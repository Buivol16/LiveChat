package pl.denys.service.profile;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.mapstruct.factory.Mappers;
import org.springframework.cloud.stream.function.StreamBridge;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import pl.denys.dto.user.UserDTO;
import pl.denys.mapper.UserEntityMapper;
import pl.denys.repository.userentity.UserEntityRepository;
import pl.denys.util.AuthenticationContextHolderHelper;

@Service
@RequiredArgsConstructor
@Slf4j
public class ProfileService {
    private final StreamBridge streamBridge;
    private final UserEntityRepository userEntityRepository;

    private final UserEntityMapper userEntityMapper = Mappers.getMapper(UserEntityMapper.class);

    public ResponseEntity getMyUserDTO(){
        var userId = AuthenticationContextHolderHelper.getAuthentication().getName();
        var found = userEntityRepository.findById(userId);
        if (found.isEmpty()) return ResponseEntity.notFound().build();
        var userDTO = userEntityMapper.userEntityToUserDTO(found.get());
        return ResponseEntity.ok(userDTO);
    }

    public ResponseEntity updateMyUser(UserDTO userDTO) {
        var userId = AuthenticationContextHolderHelper.getAuthentication().getName();
        userDTO.setUuid(userId);
        var userEntity = userEntityMapper.userDTOToUserEntity(userDTO);
        userEntityRepository.save(userEntity);
        return ResponseEntity.ok().build();
    }
}
