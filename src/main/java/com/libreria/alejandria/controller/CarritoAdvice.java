package com.libreria.alejandria.controller;

import com.libreria.alejandria.service.CarritoService;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

@ControllerAdvice
public class CarritoAdvice {

    private final CarritoService carritoService;

    public CarritoAdvice(CarritoService carritoService) {
        this.carritoService = carritoService;
    }

    @ModelAttribute("cantidadCarrito")
    public int cantidadCarrito() {
        return carritoService.getCantidadTotal();
    }
}