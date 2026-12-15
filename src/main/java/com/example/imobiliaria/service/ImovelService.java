package com.example.imobiliaria.service;

import com.example.imobiliaria.dto.ImovelDTO;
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

    public Page<ImovelDTO> listarTodos(Pageable pageable) {
        return repository.findAll(pageable).map(this::toDTO);
    }

    public Page<ImovelDTO> pesquisar(String tipoImovel, String cidade, Integer dormitorios, Pageable pageable) {
        Imovel filtro = new Imovel();

        if (tipoImovel != null && !tipoImovel.isBlank()) {
            filtro.setTipoImovel(tipoImovel);
        }
        if (cidade != null && !cidade.isBlank()) {
            filtro.setCidade(cidade);
        }
        if (dormitorios != null) {
            filtro.setDormitorios(dormitorios);
        }

        ExampleMatcher matcher = ExampleMatcher.matchingAll()
                .withIgnoreNullValues()
                .withIgnoreCase()
                .withStringMatcher(ExampleMatcher.StringMatcher.CONTAINING);

        Example<Imovel> example = Example.of(filtro, matcher);

        return repository.findAll(example, pageable).map(this::toDTO);
    }

    public ImovelDTO buscarPorId(Integer id) {
        return toDTO(buscarEntidadePorId(id));
    }

    public Imovel buscarEntidadePorId(Integer id) {
        return repository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Imóvel não encontrado com ID: " + id));
    }

    public ImovelDTO salvar(ImovelDTO dto) {
        Imovel imovel = new Imovel();
        copiarDados(dto, imovel);
        return toDTO(repository.save(imovel));
    }

    public ImovelDTO atualizar(Integer id, ImovelDTO dto) {
        Imovel existente = buscarEntidadePorId(id);
        copiarDados(dto, existente);
        return toDTO(repository.save(existente));
    }

    /**
     * Exclui um imóvel pelo ID.
     * Regra de negócio: impede a exclusão se o imóvel possuir locações ativas
     * (ativo = true) ou com período vigente/futuro (dataInicio > hoje ou dataFim >= hoje).
     */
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

    private void copiarDados(ImovelDTO dto, Imovel entidade) {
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

    private ImovelDTO toDTO(Imovel i) {
        return new ImovelDTO(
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
