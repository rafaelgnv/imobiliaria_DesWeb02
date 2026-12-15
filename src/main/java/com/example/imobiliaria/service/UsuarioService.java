package com.example.imobiliaria.service;

import com.example.imobiliaria.dto.AtualizarPerfisRequestDTO;
import com.example.imobiliaria.dto.UsuarioRequestDTO;
import com.example.imobiliaria.dto.UsuarioResponseDTO;
import com.example.imobiliaria.exception.RegraNegocioException;
import com.example.imobiliaria.model.Cliente;
import com.example.imobiliaria.model.Perfil;
import com.example.imobiliaria.model.Usuario;
import com.example.imobiliaria.repository.PerfilRepository;
import com.example.imobiliaria.repository.UsuarioRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final PerfilRepository perfilRepository;
    private final ClienteService clienteService;
    private final PasswordEncoder passwordEncoder;

    public UsuarioService(UsuarioRepository usuarioRepository,
                          PerfilRepository perfilRepository,
                          ClienteService clienteService,
                          PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.perfilRepository = perfilRepository;
        this.clienteService = clienteService;
        this.passwordEncoder = passwordEncoder;
    }

    public List<UsuarioResponseDTO> listarTodos() {
        return usuarioRepository.findAll().stream()
                .map(this::toResponseDTO)
                .toList();
    }

    public UsuarioResponseDTO buscarPorId(Integer id) {
        return toResponseDTO(buscarEntidadePorId(id));
    }

    public UsuarioResponseDTO buscarPorUsername(String username) {
        Usuario usuario = usuarioRepository.findByUsername(username)
                .orElseThrow(() -> new EntityNotFoundException("Usuário não encontrado: " + username));
        return toResponseDTO(usuario);
    }


    public Usuario buscarEntidadePorId(Integer id) {
        return usuarioRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Usuário não encontrado com ID: " + id));
    }

    public UsuarioResponseDTO salvar(UsuarioRequestDTO dto) {
        String username = dto.username().trim();
        if (usuarioRepository.existsByUsername(username)) {
            throw new RegraNegocioException("Já existe um usuário cadastrado com o username: " + username);
        }

        Set<Perfil> perfis = resolverPerfis(dto.perfis());

        // Defesa em profundidade: apenas ADMIN pode atribuir perfil ADMIN
        boolean atribuiAdmin = perfis.stream().anyMatch(p -> "ADMIN".equalsIgnoreCase(p.getNome()));
        if (atribuiAdmin && !usuarioAutenticadoEhAdmin()) {
            throw new AccessDeniedException("Apenas administradores podem conceder o perfil ADMIN.");
        }

        Cliente cliente = null;
        if (dto.clienteId() != null) {
            if (usuarioRepository.existsByClienteId(dto.clienteId())) {
                throw new RegraNegocioException("O cliente ID " + dto.clienteId() + " já está vinculado a outro usuário.");
            }
            cliente = clienteService.buscarEntidadePorId(dto.clienteId());
        }

        Usuario usuario = new Usuario();
        usuario.setUsername(username);
        usuario.setSenha(passwordEncoder.encode(dto.senha())); // Hash BCrypt obrigatório
        usuario.setAtivo(dto.ativo() != null ? dto.ativo() : true);
        usuario.setCliente(cliente);
        usuario.setPerfis(perfis);

        return toResponseDTO(usuarioRepository.save(usuario));
    }

    public UsuarioResponseDTO atualizarPerfis(Integer id, AtualizarPerfisRequestDTO dto) {
        Usuario alvo = buscarEntidadePorId(id);

        if (!usuarioAutenticadoEhAdmin()) {
            throw new AccessDeniedException("Apenas administradores podem alterar perfis de usuários.");
        }

        // Impede que o usuário altere os próprios privilégios
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && alvo.getUsername().equalsIgnoreCase(auth.getName())) {
            throw new AccessDeniedException("Não é permitido alterar os próprios privilégios de acesso.");
        }

        Set<Perfil> novosPerfis = resolverPerfis(dto.perfis());
        alvo.setPerfis(novosPerfis);

        return toResponseDTO(usuarioRepository.save(alvo));
    }

    public void deletar(Integer id) {
        Usuario alvo = buscarEntidadePorId(id);
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && alvo.getUsername().equalsIgnoreCase(auth.getName())) {
            throw new RegraNegocioException("Não é permitido excluir o próprio usuário autenticado.");
        }
        usuarioRepository.delete(alvo);
    }

    private Set<Perfil> resolverPerfis(Set<String> nomesPerfis) {
        Set<Perfil> perfis = new HashSet<>();
        for (String nome : nomesPerfis) {
            String normalizado = nome.trim().toUpperCase();
            Perfil perfil = perfilRepository.findByNome(normalizado)
                    .orElseThrow(() -> new RegraNegocioException("Perfil não encontrado: " + normalizado));
            perfis.add(perfil);
        }
        return perfis;
    }

    private boolean usuarioAutenticadoEhAdmin() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        return auth != null && auth.getAuthorities().stream()
                .anyMatch(a -> "ROLE_ADMIN".equals(a.getAuthority()));
    }

    private UsuarioResponseDTO toResponseDTO(Usuario u) {
        Set<String> nomesPerfis = u.getPerfis().stream()
                .map(Perfil::getNome)
                .collect(Collectors.toSet());

        return new UsuarioResponseDTO(
                u.getId(),
                u.getUsername(),
                u.getAtivo(),
                u.getCliente() != null ? u.getCliente().getId() : null,
                u.getCliente() != null ? u.getCliente().getNomeCliente() : null,
                nomesPerfis
        );
    }
}
