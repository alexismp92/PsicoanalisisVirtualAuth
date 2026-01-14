package com.psicovirtual.auth.controller;

import com.psicovirtual.auth.dao.UserService;
import com.psicovirtual.auth.dto.user.UserDTO;
import com.psicovirtual.auth.exception.UserException;
import com.psicovirtual.auth.service.JwtService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.util.Set;

@Slf4j
@RequiredArgsConstructor
@Controller
@RequestMapping("/users")
@Tag(name = "User Service")
public class UserController {
    private final UserService userService;
    private final JwtService jwtService;


    @GetMapping
    @Operation(summary = "Get all the therapist based on number of pages and size", description = "Get all therapist")
    public ResponseEntity<Page<UserDTO>> getAllTherapists(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size){
        log.info("getting user by page {} and size {} ", page, size);
        return new ResponseEntity<>(this.userService.getAllTherapist(PageRequest.of(page,size)), HttpStatus.OK);
    }

    @GetMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Get a user by id", description = "Get a user by id")
    @SecurityRequirement(name = "BearerAuth")
    public ResponseEntity<UserDTO> getUser(@PathVariable(name = "id") long userId) throws UserException {
        log.info("getting user by id {}", userId);
        return new ResponseEntity<>(this.userService.getUserById(userId), HttpStatus.OK);
    }

    @PatchMapping("/{id}/documents")
    @PreAuthorize("#id == @jwtService.getCurrentUserId()")
    @Operation(summary = "Save document location", description = "Save document location by user id")
    @SecurityRequirement(name = "BearerAuth")  // <-- Add this
    public ResponseEntity<UserDTO> updateUserDocuments(
            @PathVariable(name = "id") Long id,
            @Valid @RequestBody Set<String> documents) throws Exception {
        log.info("updating user " + id);
        return new ResponseEntity<>(this.userService.updateUser(id, documents), HttpStatus.OK);
    }


    @PutMapping("/{id}")
    @PreAuthorize("#id == @jwtService.getCurrentUserId()")
    @Operation(summary = "Update a user by id", description = "Update a user by id")
    @SecurityRequirement(name = "BearerAuth")  // <-- Add this
    public ResponseEntity<UserDTO> updateUser(
            @PathVariable(name = "id") Long id,
            @Valid @RequestBody UserDTO userDTO) throws Exception {
        log.info("updating user " + userDTO);
       return new ResponseEntity<>(this.userService.updateUser(id, userDTO), HttpStatus.OK);
    }


}
