package br.uel.backendjava.controller;

import br.uel.backendjava.dao.JogatinaDAO;
import br.uel.backendjava.model.Jogatina;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.sql.SQLException;
import java.util.List;

@RestController
@RequestMapping("/api/jogatinas")
public class JogatinaController {

    private final JogatinaDAO jogatinaDAO;

    public JogatinaController(JogatinaDAO jogatinaDAO) {
        this.jogatinaDAO = jogatinaDAO;
    }

    @GetMapping
    public List<Jogatina> listarPorUsuario(@RequestParam String emailUsuario) throws SQLException {
        return jogatinaDAO.listarPorUsuario(emailUsuario);
    }

    @GetMapping("/jogos")
    public List<String> listarJogosConhecidos() throws SQLException {
        return jogatinaDAO.listarJogosConhecidos();
    }

    @PostMapping
    public ResponseEntity<Jogatina> registrar(@RequestBody Jogatina jogatina) throws SQLException {
        Jogatina salva = jogatinaDAO.registrarOuAtualizar(jogatina);
        return ResponseEntity.status(HttpStatus.CREATED).body(salva);
    }
}
