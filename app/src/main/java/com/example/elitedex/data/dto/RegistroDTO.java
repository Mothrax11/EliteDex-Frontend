package com.example.elitedex.data.dto;

public class RegistroDTO {
    private String username;
    private String email;
    private String contrasena;

    public RegistroDTO(String username, String email, String contrasena) {
        this.username = username;
        this.email = email;
        this.contrasena = contrasena;
    }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getContrasena() { return contrasena; }
    public void setContrasena(String contrasena) { this.contrasena = contrasena; }
}