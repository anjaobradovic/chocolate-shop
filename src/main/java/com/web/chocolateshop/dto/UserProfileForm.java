package com.web.chocolateshop.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

public class UserProfileForm {

    @NotBlank(message = "{validation.username.required}")
    @Size(min = 3, max = 40, message = "{validation.username.size}")
    private String username;

    @NotBlank(message = "{validation.email.required}")
    @Email(message = "{validation.email.invalid}")
    @Size(max = 120, message = "{validation.email.size}")
    private String email;

    @NotBlank(message = "{validation.name.required}")
    @Size(max = 60, message = "{validation.name.size}")
    private String name;

    @NotBlank(message = "{validation.subname.required}")
    @Size(max = 60, message = "{validation.subname.size}")
    private String subname;

    @NotNull(message = "{validation.bornDate.required}")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate bornDate;

    public UserProfileForm() {}

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getSubname() { return subname; }
    public void setSubname(String subname) { this.subname = subname; }

    public LocalDate getBornDate() { return bornDate; }
    public void setBornDate(LocalDate bornDate) { this.bornDate = bornDate; }
}