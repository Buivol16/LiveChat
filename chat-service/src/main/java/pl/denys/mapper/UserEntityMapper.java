package pl.denys.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Mappings;
import org.mapstruct.Named;
import pl.denys.dto.user.UserDTO;
import pl.denys.model.UserEntity;
import pl.denys.model.extra.UserExtra;

@Mapper
public interface UserEntityMapper {

    @Mappings({
            @Mapping(source = "id", target = "uuid"),
            @Mapping(source = "extra", target = "bio", qualifiedByName = "getUserBio")
    })
    UserDTO userEntityToUserDTO(UserEntity userEntity);

    @Mappings({
            @Mapping(source = "uuid", target = "id"),
            @Mapping(source = "userDTO", target = "extra", qualifiedByName = "setUserExtra")
    })
    UserEntity userDTOToUserEntity(UserDTO userDTO);

    @Named("getUserBio")
    default String getUserBio(UserExtra userExtra){
        if(userExtra == null){
            return null;
        }
        return userExtra.getBio();
    }

    @Named("setUserExtra")
    default UserExtra setUserExtra(UserDTO userDTO){
        var userEntity = new UserEntity(userDTO.getUuid());
        return new UserExtra(userEntity, userDTO.getBio());
    }
}
