package br.uel.backendjava.controller;

import br.uel.backendjava.dao.AvaliacaoDAO;
import br.uel.backendjava.dao.RequisitadoParaAvaliarDAO;
import br.uel.backendjava.model.Avaliacao;
import br.uel.backendjava.model.dto.AvaliacaoDetalheDTO;
import br.uel.backendjava.model.dto.AvaliacaoRequestDTO;
import br.uel.backendjava.model.dto.RequisicaoAvaliadorDTO;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.sql.SQLException;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/avaliacoes")
public class AvaliacaoController {

    private final AvaliacaoDAO avaliacaoDAO;
    private final RequisitadoParaAvaliarDAO requisitadoDAO;

    public AvaliacaoController(AvaliacaoDAO avaliacaoDAO, RequisitadoParaAvaliarDAO requisitadoDAO) {
        this.avaliacaoDAO = avaliacaoDAO;
        this.requisitadoDAO = requisitadoDAO;
    }

    @GetMapping
    public List<AvaliacaoDetalheDTO> listar(@RequestParam(required = false) String emailUsuario) throws SQLException {
        return avaliacaoDAO.listarTodas(emailUsuario);
    }

    @GetMapping("/{id}")
    public AvaliacaoDetalheDTO buscar(
            @PathVariable int id,
            @RequestParam(required = false) String emailUsuario) throws SQLException {
        return avaliacaoDAO.buscarPorCodigo(id, emailUsuario)
                .orElseThrow(() -> new br.uel.backendjava.model.RegraNegocioException("Avaliação não encontrada."));
    }

    @PostMapping
    public ResponseEntity<AvaliacaoDetalheDTO> criar(@RequestBody AvaliacaoRequestDTO request) throws SQLException {
        Avaliacao avaliacao = new Avaliacao();
        avaliacao.setJogoAvaliado(request.getJogoAvaliado());
        avaliacao.setDataAvaliacao(request.getDataAvaliacao());
        avaliacao.setDescricao(request.getDescricao());
        AvaliacaoDetalheDTO criada = avaliacaoDAO.criarComQuestoes(avaliacao, request.getEnunciadosQuestoes());
        return ResponseEntity.status(HttpStatus.CREATED).body(criada);
    }

    @GetMapping("/{id}/jogadores")
    public List<RequisicaoAvaliadorDTO> listarJogadores(@PathVariable int id) throws SQLException {
        return requisitadoDAO.listarJogadoresDoJogo(id);
    }

    @PostMapping("/{id}/requisitar")
    public Map<String, String> requisitar(
            @PathVariable int id,
            @RequestBody Map<String, Object> body) throws SQLException {
        String email = (String) body.get("emailAvaliador");
        boolean anonimato = Boolean.TRUE.equals(body.get("anonimato"));
        requisitadoDAO.requisitarAvaliador(email, id, anonimato);
        return Map.of("mensagem", "Avaliador requisitado com sucesso.");
    }

    @PostMapping("/{id}/sincronizar")
    public Map<String, Object> sincronizar(@PathVariable int id) throws SQLException {
        int total = requisitadoDAO.sincronizarElegiveisPorJogatina(id);
        return Map.of("mensagem", "Sincronização concluída.", "novosRequisitados", total);
    }
}
