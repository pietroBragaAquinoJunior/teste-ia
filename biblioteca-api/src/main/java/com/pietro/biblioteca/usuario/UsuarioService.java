package com.pietro.biblioteca.usuario;

import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
public class UsuarioService {

    private final UsuarioRepository repository;

    public UsuarioService(UsuarioRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public Usuario sincronizar(Jwt jwt) {
        String sub = jwt.getSubject();
        String email = emailDoToken(jwt);
        String nome = nomeDoToken(jwt, email);

        return repository.findByKeycloakSub(sub)
                .map(usuario -> atualizarEmail(usuario, email))
                .orElseGet(() -> repository.save(new Usuario(sub, email, nome)));
    }

    @Transactional
    public Usuario atualizarNome(Jwt jwt, String nome) {
        Usuario usuario = sincronizar(jwt);
        usuario.setNome(nome.trim());
        return usuario;
    }

    private Usuario atualizarEmail(Usuario usuario, String email) {
        if (!email.equals(usuario.getEmail())) {
            usuario.setEmail(email);
        }
        return usuario;
    }

    private String emailDoToken(Jwt jwt) {
        String email = jwt.getClaimAsString("email");
        if (StringUtils.hasText(email)) {
            return email;
        }
        String username = jwt.getClaimAsString("preferred_username");
        return (StringUtils.hasText(username) ? username : jwt.getSubject()) + "@keycloak.local";
    }

    private String nomeDoToken(Jwt jwt, String email) {
        String nome = jwt.getClaimAsString("name");
        if (StringUtils.hasText(nome)) {
            return nome;
        }
        String username = jwt.getClaimAsString("preferred_username");
        return StringUtils.hasText(username) ? username : email;
    }
}
