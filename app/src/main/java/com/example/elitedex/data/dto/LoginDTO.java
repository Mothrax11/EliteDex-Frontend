package com.example.elitedex.data.dto;

public class LoginDTO {
    private String usernameOrEmail;
    private String contrasena;

    public LoginDTO(String usernameOrEmail, String contrasena) {
        this.usernameOrEmail = usernameOrEmail;
        this.contrasena = contrasena;
    }

    public String getUsernameOrEmail() {
        return usernameOrEmail;
    }

    public void setUsernameOrEmail(String usernameOrEmail) {
        this.usernameOrEmail = usernameOrEmail;
    }

    public String getContrasena() {
        return contrasena;
    }

    public void setContrasena(String contrasena) {
        this.contrasena = contrasena;
    }
}
