package com.teten.demandlane.service.security.dto;

import com.teten.demandlane.service.model.UserRole;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class AuthenticatedUserDto {
  Long id;
  private String name;

  private String username;

  private String password;

  private UserRole userRole;
}
