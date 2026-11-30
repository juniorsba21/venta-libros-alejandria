package com.libreria.alejandria.service;

import com.libreria.alejandria.model.ItemCarrito;
import com.libreria.alejandria.model.Libro;
import org.springframework.stereotype.Component;
import org.springframework.web.context.annotation.SessionScope;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Component
@SessionScope
public class CarritoService implements Serializable {

    private final Map<Long, ItemCarrito> items = new LinkedHashMap<>();

    public void agregar(Libro libro, int cantidad) {
        ItemCarrito item = items.get(libro.getId());
        if (item == null) {
            item = new ItemCarrito(libro.getId(), libro.getTitulo(),
                    libro.getImagen(), libro.getPrecio(), libro.getStock());
            items.put(libro.getId(), item);
        }
        item.setStock(libro.getStock());
        item.setCantidad(Math.min(item.getCantidad() + cantidad, libro.getStock()));
    }

    public void actualizar(Libro libro, int cantidad) {
        ItemCarrito item = items.get(libro.getId());
        if (item == null) {
            return;
        }
        item.setStock(libro.getStock());
        item.setCantidad(Math.max(1, Math.min(cantidad, libro.getStock())));
    }

    public void quitar(Long libroId) {
        items.remove(libroId);
    }

    public void vaciar() {
        items.clear();
    }

    public List<ItemCarrito> getItems() {
        return new ArrayList<>(items.values());
    }

    public double getTotal() {
        return items.values().stream().mapToDouble(ItemCarrito::getSubtotal).sum();
    }

    public int getCantidadTotal() {
        return items.values().stream().mapToInt(ItemCarrito::getCantidad).sum();
    }
}