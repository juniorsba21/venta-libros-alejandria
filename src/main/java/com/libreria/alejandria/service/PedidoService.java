package com.libreria.alejandria.service;

import com.libreria.alejandria.model.DetallePedido;
import com.libreria.alejandria.model.ItemCarrito;
import com.libreria.alejandria.model.Libro;
import com.libreria.alejandria.model.Pedido;
import com.libreria.alejandria.model.Usuario;
import com.libreria.alejandria.repository.LibroRepository;
import com.libreria.alejandria.repository.PedidoRepository;
import com.libreria.alejandria.repository.UsuarioRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
public class PedidoService {

    private final PedidoRepository pedidoRepository;
    private final LibroRepository libroRepository;
    private final UsuarioRepository usuarioRepository;

    public PedidoService(PedidoRepository pedidoRepository,
                         LibroRepository libroRepository,
                         UsuarioRepository usuarioRepository) {
        this.pedidoRepository = pedidoRepository;
        this.libroRepository = libroRepository;
        this.usuarioRepository = usuarioRepository;
    }

    @Transactional
    public Pedido crearPedido(String correo, List<ItemCarrito> items) {
        Usuario usuario = usuarioRepository.findByCorreo(correo)
                .orElseThrow(() -> new IllegalStateException("Usuario no encontrado."));

        Pedido pedido = new Pedido();
        pedido.setUsuario(usuario);
        pedido.setFechaPedido(LocalDate.now());

        double total = 0;

        for (ItemCarrito item : items) {
            Libro libro = libroRepository.findById(item.getLibroId())
                    .orElseThrow(() -> new IllegalStateException(
                            "El libro \"" + item.getTitulo() + "\" ya no está disponible."));

            if (libro.getStock() < item.getCantidad()) {
                throw new IllegalStateException(
                        "No hay stock suficiente de \"" + libro.getTitulo()
                        + "\" (quedan " + libro.getStock() + ").");
            }

            libro.setStock(libro.getStock() - item.getCantidad());

            DetallePedido detalle = new DetallePedido();
            detalle.setPedido(pedido);
            detalle.setLibro(libro);
            detalle.setCantidad(item.getCantidad());
            detalle.setPrecioUnitario(libro.getPrecio());
            pedido.getDetalles().add(detalle);

            total += libro.getPrecio() * item.getCantidad();
        }

        pedido.setTotal(total);
        return pedidoRepository.save(pedido);
    }

    @Transactional(readOnly = true)
    public List<Pedido> listarPorCorreo(String correo) {
        Usuario usuario = usuarioRepository.findByCorreo(correo)
                .orElseThrow(() -> new IllegalStateException("Usuario no encontrado."));
        return pedidoRepository.findByUsuarioOrderByFechaPedidoDescIdDesc(usuario);
    }
}