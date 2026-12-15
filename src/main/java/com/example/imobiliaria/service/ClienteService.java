package com.example.imobiliaria.service;

import com.example.imobiliaria.dto.ClienteRequestDTO;
import com.example.imobiliaria.dto.ClienteResponseDTO;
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

    public List<ClienteResponseDTO> listarTodos() {
        return repository.findAll().stream()
                .map(this::toResponseDTO)
                .toList();
    }

    public ClienteResponseDTO buscarPorId(Integer id) {
        return toResponseDTO(buscarEntidadePorId(id));
    }

    public Cliente buscarEntidadePorId(Integer id) {
        return repository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Cliente não encontrado com ID: " + id));
    }

    public ClienteResponseDTO salvar(ClienteRequestDTO dto) {
        Cliente cliente = new Cliente();
        copiarDados(dto, cliente);
        return toResponseDTO(repository.save(cliente));
    }

    public ClienteResponseDTO atualizar(Integer id, ClienteRequestDTO dto) {
        Cliente existente = buscarEntidadePorId(id);
        copiarDados(dto, existente);
        return toResponseDTO(repository.save(existente));
    }

    public void deletar(Integer id) {
        Cliente existente = buscarEntidadePorId(id);
        repository.delete(existente);
    }

    private void copiarDados(ClienteRequestDTO dto, Cliente entidade) {
        entidade.setNomeCliente(dto.nomeCliente());
        entidade.setCpf(dto.cpf());
        entidade.setTelefone(dto.telefone());
        entidade.setEmail(dto.email());
        entidade.setDtNascimento(dto.dtNascimento());
    }

    private ClienteResponseDTO toResponseDTO(Cliente c) {
        return new ClienteResponseDTO(
                c.getId(),
                c.getNomeCliente(),
                c.getCpf(),
                c.getTelefone(),
                c.getEmail(),
                c.getDtNascimento()
        );
    }
}
