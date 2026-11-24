package br.edu.ifrn.estuda_mais.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import br.edu.ifrn.estuda_mais.model.Perfil;
import br.edu.ifrn.estuda_mais.model.Usuario;
import br.edu.ifrn.estuda_mais.repository.UsuarioRepository;

@Component
public class DataInitializer implements CommandLineRunner {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${ADMIN_NOME:Administrador}")
    private String adminNome;

    @Value("${ADMIN_EMAIL:admin@estudamais.com}")
    private String adminEmail;

    @Value("${ADMIN_SENHA:Admin@12345}")
    private String adminSenha;

    public DataInitializer(UsuarioRepository usuarioRepository, PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        if (usuarioRepository.existsByEmail(adminEmail)) {
            System.out.println("ℹ Administrador já existe: " + adminEmail);
            return;
        }

        Usuario admin = new Usuario();
        admin.setNome(adminNome);
        admin.setEmail(adminEmail);
        admin.setSenhaHash(passwordEncoder.encode(adminSenha));
        admin.setPerfil(Perfil.ADMIN);
        usuarioRepository.save(admin);

        System.out.println("✔ Administrador criado: " + adminEmail);
    }
}