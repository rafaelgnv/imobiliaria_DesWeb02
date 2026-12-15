package com.example.imobiliaria.security;

import com.example.imobiliaria.model.Cliente;
import com.example.imobiliaria.model.Perfil;
import com.example.imobiliaria.model.Usuario;
import com.example.imobiliaria.repository.ClienteRepository;
import com.example.imobiliaria.repository.PerfilRepository;
import com.example.imobiliaria.repository.UsuarioRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.Set;

@Component
public class SecurityDataInitializer implements CommandLineRunner {

    private final UsuarioRepository usuarioRepository;
    private final PerfilRepository perfilRepository;
    private final ClienteRepository clienteRepository;
    private final PasswordEncoder passwordEncoder;

    public SecurityDataInitializer(UsuarioRepository usuarioRepository,
                                   PerfilRepository perfilRepository,
                                   ClienteRepository clienteRepository,
                                   PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.perfilRepository = perfilRepository;
        this.clienteRepository = clienteRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        Perfil perfilAdmin = perfilRepository.findByNome("ADMIN").orElseThrow();
        Perfil perfilAtendente = perfilRepository.findByNome("ATENDENTE").orElseThrow();
        Perfil perfilCliente = perfilRepository.findByNome("CLIENTE").orElseThrow();

        criarSeNaoExistir("admin", "admin123", perfilAdmin, null);
        criarSeNaoExistir("atendente", "atendente123", perfilAtendente, null);

        Cliente maria = clienteRepository.findByCpf("12345678901").orElse(null);
        criarSeNaoExistir("maria", "maria123", perfilCliente, maria);

        Cliente carlos = clienteRepository.findByCpf("22233344455").orElse(null);
        criarSeNaoExistir("carlos", "carlos123", perfilCliente, carlos);
    }

    private void criarSeNaoExistir(String username, String senhaPura, Perfil perfil, Cliente cliente) {
        if (usuarioRepository.existsByUsername(username)) {
            return;
        }

        Usuario usuario = new Usuario();
        usuario.setUsername(username);
        usuario.setSenha(passwordEncoder.encode(senhaPura));
        usuario.setAtivo(true);
        usuario.setCliente(cliente);
        usuario.setPerfis(Set.of(perfil));
        usuarioRepository.save(usuario);
    }
}
