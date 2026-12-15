package br.edu.ifrn.estuda_mais.service;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.edu.ifrn.estuda_mais.dto.CadastroForm;
import br.edu.ifrn.estuda_mais.model.Perfil;
import br.edu.ifrn.estuda_mais.model.Usuario;
import br.edu.ifrn.estuda_mais.repository.UsuarioRepository;

@Service
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    public UsuarioService(UsuarioRepository usuarioRepository, PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public boolean emailExiste(String email) {
        return usuarioRepository.existsByEmail(normalizar(email));
    }

    /** Cadastro público: só permite Estudante e Professor. */
    @Transactional
    public Usuario cadastrar(CadastroForm form) {
        if (form.getPerfil() != Perfil.ESTUDANTE && form.getPerfil() != Perfil.PROFESSOR) {
            throw new IllegalArgumentException("Perfil não permitido no cadastro público.");
        }

        Usuario usuario = new Usuario();
        usuario.setNome(form.getNome().trim());
        usuario.setEmail(normalizar(form.getEmail()));
        usuario.setSenhaHash(passwordEncoder.encode(form.getSenha()));
        usuario.setPerfil(form.getPerfil());
        return usuarioRepository.save(usuario);
    }

    private String normalizar(String email) {
        return email == null ? null : email.trim().toLowerCase();
    }
}