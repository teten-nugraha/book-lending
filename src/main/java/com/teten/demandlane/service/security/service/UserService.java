package com.teten.demandlane.service.security.service;

import com.teten.demandlane.service.model.User;
import com.teten.demandlane.service.security.dto.AuthenticatedUserDto;
import com.teten.demandlane.service.security.dto.RegistrationRequest;
import com.teten.demandlane.service.security.dto.RegistrationResponse;

public interface UserService {

  User findByUsername(String username);

  RegistrationResponse registration(RegistrationRequest registrationRequest);

  AuthenticatedUserDto findAuthenticatedUserByUsername(String username);
}
