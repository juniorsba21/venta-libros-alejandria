package com.libreria.alejandria.repository;

import com.libreria.alejandria.model.Pedido;
import com.libreria.alejandria.model.Usuario;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PedidoRepository extends JpaRepository<Pedido, Long> {

    @EntityGraph(attributePaths = {"detalles", "detalles.libro"})
    List<Pedido> findByUsuarioOrderByFechaPedidoDescIdDesc(Usuario usuario);
}