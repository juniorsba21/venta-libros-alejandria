package com.libreria.alejandria.controller;

import com.libreria.alejandria.model.Usuario;
import com.libreria.alejandria.repository.UsuarioRepository;
import com.libreria.alejandria.service.PedidoService;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class PerfilController {

    private final UsuarioRepository usuarioRepository;
    private final PedidoService pedidoService;

    public PerfilController(UsuarioRepository usuarioRepository, PedidoService pedidoService) {
        this.usuarioRepository = usuarioRepository;
        this.pedidoService = pedidoService;
    }

    @GetMapping("/perfil")
    public String mostrarPerfil(Authentication authentication, Model model) {

        String correo = authentication.getName();

        Usuario usuario = usuarioRepository.findByCorreo(correo)
                .orElseThrow(() ->
                    new IllegalStateException("Usuario no encontrado")
                );

        model.addAttribute("usuario", usuario);
        model.addAttribute("pedidos", pedidoService.listarPorCorreo(correo));

        return "perfil";
    }
}
