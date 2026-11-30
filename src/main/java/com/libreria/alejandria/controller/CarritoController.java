package com.libreria.alejandria.controller;

import com.libreria.alejandria.model.ItemCarrito;
import com.libreria.alejandria.model.Libro;
import com.libreria.alejandria.model.Pedido;
import com.libreria.alejandria.service.CarritoService;
import com.libreria.alejandria.service.LibroService;
import com.libreria.alejandria.service.PedidoService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/carrito")
public class CarritoController {

    private final CarritoService carritoService;
    private final LibroService libroService;
    private final PedidoService pedidoService;

    public CarritoController(CarritoService carritoService,
                             LibroService libroService,
                             PedidoService pedidoService) {
        this.carritoService = carritoService;
        this.libroService = libroService;
        this.pedidoService = pedidoService;
    }

    @GetMapping
    public String ver(Model model) {
        model.addAttribute("paginaActual", "carrito");
        model.addAttribute("items", carritoService.getItems());
        model.addAttribute("total", carritoService.getTotal());
        return "carrito";
    }

    @PostMapping("/agregar")
    public String agregar(@RequestParam Long libroId,
                          @RequestParam(defaultValue = "1") int cantidad,
                          RedirectAttributes ra) {
        Libro libro = libroService.buscarPorId(libroId);
        if (libro == null) {
            return "redirect:/libros";
        }
        if (libro.getStock() == null || libro.getStock() <= 0) {
            ra.addFlashAttribute("aviso", "Este libro está agotado.");
            return "redirect:/carrito";
        }
        carritoService.agregar(libro, Math.max(1, cantidad));
        ra.addFlashAttribute("mensaje", "Se agregó \"" + libro.getTitulo() + "\" al carrito.");
        return "redirect:/carrito";
    }

    @PostMapping("/actualizar")
    public String actualizar(@RequestParam Long libroId,
                             @RequestParam(defaultValue = "1") int cantidad) {
        Libro libro = libroService.buscarPorId(libroId);
        if (libro != null) {
            carritoService.actualizar(libro, cantidad);
        }
        return "redirect:/carrito";
    }

    @PostMapping("/quitar")
    public String quitar(@RequestParam Long libroId, RedirectAttributes ra) {
        carritoService.quitar(libroId);
        ra.addFlashAttribute("mensaje", "Libro quitado del carrito.");
        return "redirect:/carrito";
    }

    @PostMapping("/vaciar")
    public String vaciar(RedirectAttributes ra) {
        carritoService.vaciar();
        ra.addFlashAttribute("mensaje", "Carrito vaciado.");
        return "redirect:/carrito";
    }

    @PostMapping("/finalizar")
    public String finalizar(Authentication authentication, RedirectAttributes ra) {
        List<ItemCarrito> items = carritoService.getItems();
        if (items.isEmpty()) {
            ra.addFlashAttribute("aviso", "Tu carrito está vacío.");
            return "redirect:/carrito";
        }
        try {
            Pedido pedido = pedidoService.crearPedido(authentication.getName(), items);
            carritoService.vaciar();
            ra.addFlashAttribute("mensaje",
                    "¡Gracias por tu compra! Tu pedido N.º " + pedido.getId() + " fue registrado.");
            return "redirect:/perfil";
        } catch (IllegalStateException e) {
            ra.addFlashAttribute("aviso", e.getMessage());
            return "redirect:/carrito";
        }
    }
}