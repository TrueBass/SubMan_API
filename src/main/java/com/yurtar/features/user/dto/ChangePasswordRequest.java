package com.yurtar.features.user.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ChangePasswordRequest(

  @NotBlank(message = "Password can't be empty.")
  @Size(min=8, max=72, message = "Password must have at least 8 characters.")
  String oldPassword,

  @NotBlank(message = "Password can't be empty.")
  @Size(min=8, max=72, message = "Password must have at least 8 characters.")
  String newPassword

) { }
