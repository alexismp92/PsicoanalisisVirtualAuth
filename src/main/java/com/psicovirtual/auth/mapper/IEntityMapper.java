package com.psicovirtual.auth.mapper;

import com.psicovirtual.auth.dto.auth.UserDTO;
import com.psicovirtual.auth.entities.*;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.factory.Mappers;

import java.util.Set;

@Mapper
public interface IEntityMapper {

    IEntityMapper INSTANCE = Mappers.getMapper(IEntityMapper.class);

    @Mapping(source = "roles", target = "roles")
    @Mapping(source = "status", target = "status")
    @Mapping(source = "language", target = "language")
    User UserDTOToEntity(UserDTO user,
                         Set<Role> roles,
                         UserStatus status,
                         Language language,
                         Country country);

}
