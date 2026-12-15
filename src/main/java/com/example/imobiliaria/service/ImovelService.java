package com.example.imobiliaria.service;

import com.example.imobiliaria.dto.ImovelRequestDTO;
import com.example.imobiliaria.dto.ImovelResponseDTO;
import com.example.imobiliaria.exception.ConflitoLocacaoException;
import com.example.imobiliaria.model.Imovel;
import com.example.imobiliaria.repository.ImovelRepository;
import com.example.imobiliaria.repository.LocacaoRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.data.domain.Example;
import org.springframework.data.domain.ExampleMatcher;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.time.LocalDate;

@Service
public class ImovelService {

    private final ImovelRepository repository;
    private final LocacaoRepository locacaoRepository;

    public ImovelService(ImovelRepository repository, LocacaoRepository locacaoRepository) {
        this.repository = repository;
        this.locacaoRepository = locacaoRepository;
    }

    public Page<ImovelResponseDTO> listarTodos(Pageable pageable) {
        return repository.findAll(pageable).map(this::toResponseDTO);
    }

    public Page<ImovelResponseDTO> pesquisar(
            String tipoImovel,
            String cidade,
            String endereco,
            Integer dormitorios,
            Pageable pageable) {

        Imovel filtro = new Imovel();

        if (tipoImovel != null && !tipoImovel.isBlank()) {
            filtro.setTipoImovel(tipoImovel.trim());
        }
        if (cidade != null && !cidade.isBlank()) {
            filtro.setCidade(cidade.trim());
        }
        if (endereco != null && !endereco.isBlank()) {
            filtro.setEndereco(endereco.trim());
        }
        if (dormitorios != null) {
            filtro.setDormitorios(dormitorios);
        }

        ExampleMatcher matcher = ExampleMatcher.matchingAll()
                .withIgnoreNullValues()
                .withIgnoreCase()
                .withStringMatcher(ExampleMatcher.StringMatcher.CONTAINING);

        Example<Imovel> example = Example.of(filtro, matcher);

        return repository.findAll(example, pageable).map(this::toResponseDTO);
    }

    public ImovelResponseDTO buscarPorId(Integer id) {
        return toResponseDTO(buscarEntidadePorId(id));
    }

    public Imovel buscarEntidadePorId(Integer id) {
        return repository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Imóvel não encontrado com ID: " + id));
    }

    public ImovelResponseDTO salvar(ImovelRequestDTO dto) {
        Imovel imovel = new Imovel();
        copiarDados(dto, imovel);
        return toResponseDTO(repository.save(imovel));
    }

    public ImovelResponseDTO atualizar(Integer id, ImovelRequestDTO dto) {
        Imovel existente = buscarEntidadePorId(id);
        copiarDados(dto, existente);
        return toResponseDTO(repository.save(existente));
    }

    public void deletar(Integer id) {
        Imovel existente = buscarEntidadePorId(id);

        boolean possuiLocacoesAtivasOuFuturas =
                locacaoRepository.existeLocacaoAtivaOuFutura(id, LocalDate.now());

        if (possuiLocacoesAtivasOuFuturas) {
            throw new ConflitoLocacaoException(
                    "Não é possível excluir o imóvel ID " + id
                            + ", pois ele possui locações ativas ou futuras vinculadas."
            );
        }

        repository.delete(existente);
    }

    private void copiarDados(ImovelRequestDTO dto, Imovel entidade) {
        entidade.setTipoImovel(dto.tipoImovel());
        entidade.setEndereco(dto.endereco());
        entidade.setCidade(dto.cidade());
        entidade.setCep(dto.cep());
        entidade.setDormitorios(dto.dormitorios());
        entidade.setBanheiros(dto.banheiros());
        entidade.setSuites(dto.suites());
        entidade.setMetragem(dto.metragem());
        entidade.setValorAluguelSug(dto.valorAluguelSug());
        entidade.setObs(dto.obs());
    }

    private ImovelResponseDTO toResponseDTO(Imovel i) {
        return new ImovelResponseDTO(
                i.getId(),
                i.getTipoImovel(),
                i.getEndereco(),
                i.getCidade(),
                i.getCep(),
                i.getDormitorios(),
                i.getBanheiros(),
                i.getSuites(),
                i.getMetragem(),
                i.getValorAluguelSug(),
                i.getObs()
        );
    }
}
