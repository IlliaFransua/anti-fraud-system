package antifraud.user;

import antifraud.user.dto.UserRequest;
import antifraud.user.dto.UserResponse;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface UserMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "password", ignore = true)
    @Mapping(target = "role", ignore = true)
    @Mapping(target = "locked", ignore = true)
    User toEntity(UserRequest request);

    UserResponse toResponse(User user);
}
