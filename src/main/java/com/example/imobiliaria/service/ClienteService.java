package com.example.imobiliaria.service;

import com.example.imobiliaria.dto.ClienteDTO;
import com.example.imobiliaria.model.Cliente;
import com.example.imobiliaria.repository.ClienteRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ClienteService {

    private final ClienteRepository repository;

    public ClienteService(ClienteRepository repository) {
        this.repository = repository;
    }

    public List<ClienteDTO> listarTodos() {
        return repository.findAll().stream()
                .map(this::toDTO)
                .toList();
    }

    public ClienteDTO buscarPorId(Integer id) {
        return toDTO(buscarEntidadePorId(id));
    }

    public Cliente buscarEntidadePorId(Integer id) {
        return repository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Cliente não encontrado com ID: " + id));
    }

    public ClienteDTO salvar(ClienteDTO dto) {
        Cliente cliente = new Cliente();
        copiarDados(dto, cliente);
        return toDTO(repository.save(cliente));
    }

    public ClienteDTO atualizar(Integer id, ClienteDTO dto) {
        Cliente existente = buscarEntidadePorId(id);
        copiarDados(dto, existente);
        return toDTO(repository.save(existente));
    }

    public void deletar(Integer id) {
        Cliente existente = buscarEntidadePorId(id);
        repository.delete(existente);
    }

    private void copiarDados(ClienteDTO dto, Cliente entidade) {
        entidade.setNomeCliente(dto.nomeCliente());
        entidade.setCpf(dto.cpf());
        entidade.setTelefone(dto.telefone());
        entidade.setEmail(dto.email());
        entidade.setDtNascimento(dto.dtNascimento());
    }

    private ClienteDTO toDTO(Cliente c) {
        return new ClienteDTO(
                c.getId(),
                c.getNomeCliente(),
                c.getCpf(),
                c.getTelefone(),
                c.getEmail(),
                c.getDtNascimento()
        );
    }
}
