package br.uel.backendjava.controller;

import br.uel.backendjava.dao.QuestaoDAO;
import br.uel.backendjava.model.Questao;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.sql.SQLException;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/questoes")
public class QuestaoController {

    private final QuestaoDAO questaoDAO;

    public QuestaoController(QuestaoDAO questaoDAO) {
        this.questaoDAO = questaoDAO;
    }

    @GetMapping
    public List<Questao> listar(@RequestParam(required = false) String tipo) throws SQLException {
        return questaoDAO.listarTodas(tipo);
    }

    @PostMapping
    public ResponseEntity<Questao> cadastrar(@RequestBody Questao questao) throws SQLException {
        Questao salva = questaoDAO.inserir(questao);
        return ResponseEntity.status(HttpStatus.CREATED).body(salva);
    }

    @DeleteMapping
    public Map<String, String> excluir(@RequestParam String enunciado) throws SQLException {
        questaoDAO.excluir(enunciado);
        return Map.of("mensagem", "Questão removida com sucesso.");
    }
}
