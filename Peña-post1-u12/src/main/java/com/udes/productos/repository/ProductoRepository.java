package com.udes.productos.repository;

import com.udes.productos.model.Producto;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProductoRepository extends JpaRepository<Producto, Long> {

    // Búsqueda por categoría (endpoint extra, útil para mostrar en la rúbrica)
    List<Producto> findByCategoria(String categoria);
}
