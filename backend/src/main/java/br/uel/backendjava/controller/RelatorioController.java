package br.uel.backendjava.controller;

import br.uel.backendjava.dao.RelatorioDAO;
import br.uel.backendjava.model.dto.RelatorioAnonimatoDTO;
import br.uel.backendjava.model.dto.RelatorioGeneroDTO;
import br.uel.backendjava.model.dto.RelatorioMediaJogoDTO;
import br.uel.backendjava.model.dto.RelatorioPendenteDTO;
import br.uel.backendjava.model.dto.ResumoGeralDTO;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/relatorios")
public class RelatorioController {

    private final RelatorioDAO relatorioDAO;

    public RelatorioController(RelatorioDAO relatorioDAO) {
        this.relatorioDAO = relatorioDAO;
    }

    @GetMapping("/resumo")
    public ResumoGeralDTO resumo() throws SQLException {
        return relatorioDAO.obterResumoGeral();
    }

    /**
     * Relatório 1: Média das notas por avaliação comparada aos demais jogos (Gráfico de Barras).
     */
    @GetMapping("/media-jogos")
    public List<RelatorioMediaJogoDTO> mediaJogos(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dataInicio,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dataFim,
            @RequestParam(required = false) String filtroJogo) throws SQLException {
        return relatorioDAO.relatorioMediaPorAvaliacao(dataInicio, dataFim, filtroJogo);
    }

    /**
     * Relatório 2: Distribuição de gêneros dos usuários (Gráfico de Pizza).
     */
    @GetMapping("/generos")
    public List<RelatorioGeneroDTO> distribuicaoGeneros(
            @RequestParam(required = false) Integer idadeMin,
            @RequestParam(required = false) Integer idadeMax) throws SQLException {
        return relatorioDAO.relatorioDistribuicaoGeneros(idadeMin, idadeMax);
    }

    /**
     * Relatório 3: Comparação entre usuários anônimos e identificados por avaliação.
     */
    @GetMapping("/anonimato")
    public List<RelatorioAnonimatoDTO> comparativoAnonimato(
            @RequestParam(required = false) List<String> jogos,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dataInicio,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dataFim) throws SQLException {
        return relatorioDAO.relatorioComparativoAnonimato(jogos, dataInicio, dataFim);
    }

    /**
     * Relatório 4: Usuários convocados que ainda não responderam cada avaliação.
     */
    @GetMapping("/pendentes")
    public List<RelatorioPendenteDTO> pendentes(
            @RequestParam(required = false) List<String> jogos,
            @RequestParam(required = false) String buscaUsuario,
            @RequestParam(required = false, defaultValue = "50") int limite) throws SQLException {
        return relatorioDAO.relatorioPendentesPorAvaliacao(jogos, buscaUsuario, limite);
    }
}