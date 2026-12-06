package br.uel.backendjava.controller;

import br.uel.backendjava.dao.UsuarioDAO;
import br.uel.backendjava.model.RegraNegocioException;
import br.uel.backendjava.model.Usuario;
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
@RequestMapping("/api/usuarios")
public class UsuarioController {

    private final UsuarioDAO usuarioDAO;

    public UsuarioController(UsuarioDAO usuarioDAO) {
        this.usuarioDAO = usuarioDAO;
    }

    @GetMapping
    public List<Usuario> listar() throws SQLException {
        return usuarioDAO.listarTodos();
    }

    @GetMapping("/login")
    public Usuario loginSimples(@RequestParam String email) throws SQLException {
        return usuarioDAO.buscarPorEmail(email)
                .orElseThrow(() -> new RegraNegocioException("Usuário não encontrado com o e-mail: " + email));
    }

    @PostMapping
    public ResponseEntity<Usuario> cadastrar(@RequestBody Usuario usuario) throws SQLException {
        Usuario salvo = usuarioDAO.inserir(usuario);
        return ResponseEntity.status(HttpStatus.CREATED).body(salvo);
    }
}
