package com.yurtar.features.user.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ChangeEmailRequest(


  @NotBlank(message = "Email can't be empty.")
  @Email(regexp = "^[\\w-\\.]+@([\\w-]+\\.)+[\\w-]{2,4}$", message = "Invalid email format.")
  String newEmail,

  @NotBlank(message = "Password can't be empty.")
  @Size(min=8, max=72, message = "Password must have at least 8 characters.")
  String currentPassword

) { }
