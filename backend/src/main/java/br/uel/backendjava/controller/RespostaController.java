package br.uel.backendjava.controller;

import br.uel.backendjava.dao.RespostaDAO;
import br.uel.backendjava.model.dto.RespostaPublicaDTO;
import br.uel.backendjava.model.dto.SubmissaoRespostaDTO;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.sql.SQLException;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/avaliacoes/{id}/respostas")
public class RespostaController {

    private final RespostaDAO respostaDAO;

    public RespostaController(RespostaDAO respostaDAO) {
        this.respostaDAO = respostaDAO;
    }

    @PostMapping
    public ResponseEntity<Map<String, String>> submeter(
            @PathVariable int id,
            @RequestBody SubmissaoRespostaDTO submissao) throws SQLException {
        respostaDAO.salvarAvaliacaoCompleta(id, submissao);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(Map.of("mensagem", "Respostas registradas com sucesso."));
    }

    @GetMapping
    public SubmissaoRespostaDTO minhasRespostas(
            @PathVariable int id,
            @RequestParam String emailUsuario) throws SQLException {
        return respostaDAO.buscarRespostasDoUsuario(id, emailUsuario);
    }

    @GetMapping("/publicas")
    public List<RespostaPublicaDTO> publicas(@PathVariable int id) throws SQLException {
        return respostaDAO.listarRespostasPublicas(id);
    }
}
