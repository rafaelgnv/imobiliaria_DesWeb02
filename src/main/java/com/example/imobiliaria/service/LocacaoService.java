package com.example.imobiliaria.service;

import com.example.imobiliaria.dto.LocacaoRequestDTO;
import com.example.imobiliaria.dto.LocacaoResponseDTO;
import com.example.imobiliaria.exception.ConflitoLocacaoException;
import com.example.imobiliaria.exception.RegraNegocioException;
import com.example.imobiliaria.model.Cliente;
import com.example.imobiliaria.model.Imovel;
import com.example.imobiliaria.model.Locacao;
import com.example.imobiliaria.model.Usuario;
import com.example.imobiliaria.repository.LocacaoRepository;
import com.example.imobiliaria.repository.UsuarioRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Service
public class LocacaoService {

    private final LocacaoRepository repository;
    private final ImovelService imovelService;
    private final ClienteService clienteService;
    private final UsuarioRepository usuarioRepository;

    public LocacaoService(LocacaoRepository repository,
                          ImovelService imovelService,
                          ClienteService clienteService,
                          UsuarioRepository usuarioRepository) {
        this.repository = repository;
        this.imovelService = imovelService;
        this.clienteService = clienteService;
        this.usuarioRepository = usuarioRepository;
    }

    public List<LocacaoResponseDTO> listarTodos() {
        if (isUsuarioApenasCliente()) {
            Cliente clienteAutenticado = obterClienteDoUsuarioAutenticado();
            return repository.findByInquilinoId(clienteAutenticado.getId()).stream()
                    .map(this::toResponseDTO)
                    .toList();
        }

        return repository.findAll().stream()
                .map(this::toResponseDTO)
                .toList();
    }

    public LocacaoResponseDTO buscarPorId(Integer id) {
        Locacao locacao = buscarEntidadePorId(id);

        if (isUsuarioApenasCliente()) {
            Cliente clienteAutenticado = obterClienteDoUsuarioAutenticado();
            if (!locacao.getInquilino().getId().equals(clienteAutenticado.getId())) {
                throw new AccessDeniedException("Acesso negado: você não tem permissão para consultar locações de outro cliente.");
            }
        }

        return toResponseDTO(locacao);
    }

    public Locacao buscarEntidadePorId(Integer id) {
        return repository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Locação não encontrada com ID: " + id));
    }

    public LocacaoResponseDTO salvar(LocacaoRequestDTO dto) {
        if (isUsuarioApenasCliente()) {
            Cliente clienteAutenticado = obterClienteDoUsuarioAutenticado();
            if (!dto.inquilinoId().equals(clienteAutenticado.getId())) {
                throw new AccessDeniedException("Acesso negado: um cliente só pode cadastrar locações para si mesmo.");
            }
        }

        Locacao locacao = new Locacao();
        aplicarRegrasECopiarDados(dto, locacao, null);
        return toResponseDTO(repository.save(locacao));
    }

    public LocacaoResponseDTO atualizar(Integer id, LocacaoRequestDTO dto) {
        Locacao existente = buscarEntidadePorId(id);
        aplicarRegrasECopiarDados(dto, existente, id);
        return toResponseDTO(repository.save(existente));
    }

    public void deletar(Integer id) {
        Locacao existente = buscarEntidadePorId(id);
        repository.delete(existente);
    }

    private boolean isUsuarioApenasCliente() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null) {
            return false;
        }
        boolean ehAdminOuAtendente = auth.getAuthorities().stream()
                .anyMatch(a -> "ROLE_ADMIN".equals(a.getAuthority()) || "ROLE_ATENDENTE".equals(a.getAuthority()));
        boolean ehCliente = auth.getAuthorities().stream()
                .anyMatch(a -> "ROLE_CLIENTE".equals(a.getAuthority()));

        return ehCliente && !ehAdminOuAtendente;
    }

    private Cliente obterClienteDoUsuarioAutenticado() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        Usuario usuario = usuarioRepository.findByUsername(auth.getName())
                .orElseThrow(() -> new EntityNotFoundException("Usuário autenticado não encontrado."));

        if (usuario.getCliente() == null) {
            throw new AccessDeniedException("Usuário com perfil CLIENTE não possui vínculo com um cadastro de cliente.");
        }
        return usuario.getCliente();
    }

    private void aplicarRegrasECopiarDados(LocacaoRequestDTO dto, Locacao entidade, Integer locacaoIdAtual) {
        validarPeriodo(dto.dataInicio(), dto.dataFim());

        Imovel imovel = imovelService.buscarEntidadePorId(dto.imovelId());
        Cliente inquilino = clienteService.buscarEntidadePorId(dto.inquilinoId());

        if (Boolean.TRUE.equals(dto.ativo())) {
            verificarDisponibilidade(imovel.getId(), dto.dataInicio(), dto.dataFim(), locacaoIdAtual);
        }

        BigDecimal valorTotalCalculado = calcularValorTotal(imovel.getValorAluguelSug(), dto.dataInicio(), dto.dataFim());

        entidade.setImovel(imovel);
        entidade.setInquilino(inquilino);
        entidade.setAtivo(dto.ativo());
        entidade.setDataInicio(dto.dataInicio());
        entidade.setDataFim(dto.dataFim());
        entidade.setDiaVencimento(dto.diaVencimento());
        entidade.setPercMulta(dto.percMulta());
        entidade.setValorAluguel(valorTotalCalculado);
        entidade.setObs(dto.obs());
    }

    private void validarPeriodo(LocalDate dataInicio, LocalDate dataFim) {
        if (!dataFim.isAfter(dataInicio)) {
            throw new RegraNegocioException("A data final deve ser posterior à data inicial.");
        }
    }

    private void verificarDisponibilidade(Integer imovelId, LocalDate dataInicio, LocalDate dataFim, Integer locacaoIdAtual) {
        boolean conflito = (locacaoIdAtual == null)
                ? repository.existeConflitoPeriodo(imovelId, dataInicio, dataFim)
                : repository.existeConflitoPeriodoIgnorandoId(imovelId, dataInicio, dataFim, locacaoIdAtual);

        if (conflito) {
            throw new ConflitoLocacaoException(
                    "O imóvel ID " + imovelId + " já possui uma locação confirmada em período conflitante ("
                            + dataInicio + " a " + dataFim + ")."
            );
        }
    }

    private BigDecimal calcularValorTotal(BigDecimal valorDiaria, LocalDate dataInicio, LocalDate dataFim) {
        long quantidadeDiarias = ChronoUnit.DAYS.between(dataInicio, dataFim);
        return valorDiaria
                .multiply(BigDecimal.valueOf(quantidadeDiarias))
                .setScale(2, RoundingMode.HALF_UP);
    }

    private LocacaoResponseDTO toResponseDTO(Locacao l) {
        return new LocacaoResponseDTO(
                l.getId(),
                l.getImovel().getId(),
                l.getImovel().getTipoImovel(),
                l.getImovel().getEndereco(),
                l.getInquilino().getId(),
                l.getInquilino().getNomeCliente(),
                l.getAtivo(),
                l.getDataInicio(),
                l.getDataFim(),
                l.getDiaVencimento(),
                l.getPercMulta(),
                l.getValorAluguel(),
                l.getObs()
        );
    }
}
