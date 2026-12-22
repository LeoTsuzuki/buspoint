package com.buspoint.usuario.motorista.dto;

import java.time.LocalDate;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

public class CadastrarMotoristaDTO {
    @NotBlank 
    private String nome;

    @Email 
    @NotBlank
    private String email;

    @NotBlank
    @Pattern(regexp = "^\\d{10,11}$", message = "Telefone deve ter 10 ou 11 dígitos (DDD + número)")
    private String telefone;
    
    private String senha;

    @NotNull
    @Pattern(regexp = "^\\d{11}$", message = "A CNH deve ter 11 dígitos")
    private String numeroCnh;

    @NotNull 
    private LocalDate validadeCnh; // Dado específico de motorista

    private String categoriaCnh; // Dado específico de motorista


    

    /**
     * @return String return the nome
     */
    public String getNome() {
        return nome;
    }

    /**
     * @param nome the nome to set
     */
    public void setNome(String nome) {
        this.nome = nome;
    }

    /**
     * @return String return the email
     */
    public String getEmail() {
        return email;
    }

    /**
     * @param email the email to set
     */
    public void setEmail(String email) {
        this.email = email;
    }

    /**
     * @return String return the telefone
     */
    public String getTelefone() {
        return telefone;
    }

    /**
     * @param telefone the telefone to set
     */
    public void setTelefone(String telefone) {
        this.telefone = telefone == null ? null : telefone.replaceAll("\\D", "");
    }

    /**
     * @return String return the senha
     */
    public String getSenha() {
        return senha;
    }

    /**
     * @param senha the senha to set
     */
    public void setSenha(String senha) {
        this.senha = senha;
    }

    /**
     * @return String return the numeroCnh
     */
    public String getNumeroCnh() {
        return numeroCnh;
    }

    /**
     * @param numeroCnh the numeroCnh to set
     */
    public void setNumeroCnh(String numeroCnh) {
        this.numeroCnh = numeroCnh == null ? null : numeroCnh.replaceAll("\\D", "");
    }

    /**
     * @return LocalDate return the validadeCnh
     */
    public LocalDate getValidadeCnh() {
        return validadeCnh; 
    }

    /**
     * @param validadeCnh the validadeCnh to set
     */
    public void setValidadeCnh(LocalDate validadeCnh) {
        this.validadeCnh = validadeCnh;
    }

    /**
     * @return String return the categoriaCnh
     */
    public String getCategoriaCnh() {
        return categoriaCnh;    
    }

    /**
     * @param categoriaCnh the categoriaCnh to set
     */
    public void setCategoriaCnh(String categoriaCnh) {
        this.categoriaCnh = categoriaCnh;
    }

}
