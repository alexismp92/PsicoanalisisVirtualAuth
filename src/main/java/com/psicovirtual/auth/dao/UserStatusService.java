package com.psicovirtual.auth.dao;

import com.psicovirtual.auth.entities.UserStatus;
import com.psicovirtual.auth.exception.NotFoundException;
import com.psicovirtual.auth.dao.repository.IUserStatusRepo;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@Slf4j
@RequiredArgsConstructor
public class UserStatusService {
    private final IUserStatusRepo iUserStatusRepo;

    public UserStatus getUserStatus(String statusName) throws NotFoundException {
        log.info("searching user status: " + statusName);
        return this.iUserStatusRepo.findByStatusName(statusName).orElseThrow(()-> new NotFoundException("user status " + statusName + " not found"));
    }

}
