package com.psicovirtual.auth.mapper;

import com.psicovirtual.auth.dto.auth.UserRegistrationDTO;
import com.psicovirtual.auth.dto.user.UserDTO;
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
    @Mapping(source = "country", target = "country")
    @Mapping(source = "phones", target = "phones")
    @Mapping(source = "documents", target = "documents")
    @Mapping(source = "educations", target = "educations")
    User UserRegistrationDTOToEntity(UserRegistrationDTO user,
                         Set<Role> roles,
                         UserStatus status,
                         Language language,
                         Country country,
                         Set<Phone> phones,
                         Set<Document> documents,
                         Set<Education> educations);

    User userDTOToUser(UserDTO userDTO);

    UserDTO entityToUserDTO(User user);

}
