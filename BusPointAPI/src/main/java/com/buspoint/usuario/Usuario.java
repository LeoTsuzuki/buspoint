package com.buspoint.usuario;


import java.util.Collection;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import com.buspoint.usuario.enums.LoginUsuario;
import com.buspoint.usuario.enums.StatusUsuario;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Inheritance;
import jakarta.persistence.InheritanceType;
import jakarta.persistence.Lob;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

@Entity
@Table(name = "usuario")
@Inheritance(strategy = InheritanceType.JOINED)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
public abstract class Usuario implements UserDetails {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_usuario")
    @JsonProperty(access = JsonProperty.Access.READ_ONLY) // permite que o campo apareça no JSON de resposta, mas impede que ele seja preenchido pelo JSON enviado à API.
    private Long idUsuario;

    @NotBlank
    @Size(max = 50)
    @Column(name = "nome_usuario", nullable = false, length = 50)
    private String nomeUsuario;

    @NotBlank
    @Email
    @Size(max = 100)
    @Column(name = "email_usuario", nullable = false, length = 100, unique = true)
    private String emailUsuario;

    @NotBlank
    @Size(max = 15)
    @Column(name = "telefone_usuario", nullable = false, length = 13)
    private String telefoneUsuario;

    @Column(name = "login_usuario", nullable = false, length = 40, unique = true)
    @Enumerated(EnumType.STRING)
    private LoginUsuario loginUsuario;

    // A API recebe a senha, mas nunca a inclui no JSON de resposta.
    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    @Column(name = "senha_usuario", nullable = false, length = 150)
    private String senhaUsuario;

    //para armazenar a foto do cliente no banco de dados,
    // utiliza-se o tipo de dado byte[]
    // e a anotação @Lob para indicar que é um campo de grande objeto (Large Object).
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    @Lob
    private byte[] fotoUsuario;

    //para armazenar o tipo de arquivo da foto do cliente (por exemplo, "image/jpeg" ou "image/png"),
    @Column(name = "tipo_foto", length = 50)
    private String tipoFoto;


    @Override // O Spring Security captura o tipo dinamicamente
    public Collection <? extends GrantedAuthority> getAuthorities() {
        return java.util.List.of(new SimpleGrantedAuthority("ROLE_" + getLoginUsuario().toString()));
    }

    @Enumerated (EnumType.STRING)
    @Column(name = "status_usuario", nullable = false)
    private StatusUsuario statusUsuario = StatusUsuario.PENDENTE;
    
    @Override
    @JsonIgnore // LINHA ADICIONADA: Impede que o Jackson converta o hash da palavra-passe para o JSON final
    public String getPassword() { return this.senhaUsuario; }

    @Override
    public String getUsername() { return this.emailUsuario; }

    @Override
    public boolean isAccountNonExpired() { return true; }

    @Override
    public boolean isAccountNonLocked() { return true; }

    @Override
    public boolean isCredentialsNonExpired() { return true; }
    
    @Override
    public boolean isEnabled() {
        // Se statusUsuario for true, o login passa. Se for false, a API retorna erro HTTP 401/403
        return this.statusUsuario == StatusUsuario.ATIVO;
    }

    public StatusUsuario getStatusUsuario() {
        return this.statusUsuario;
    }

    public void setStatusUsuario(StatusUsuario statusUsuario) {
        this.statusUsuario = statusUsuario;
    }

    
    



    
    
    
}
