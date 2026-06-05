package com.hibernate.ferreteria.Controladores;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.hibernate.ferreteria.Servicio.ArticuloService;
import com.hibernate.ferreteria.entity.ArticuloDTO;
import com.hibernate.ferreteria.entity.Articulos;
//@RestController: Indica que esta clase es un controlador de tipo REST. Significa que las respuestas no devuelven páginas HTML, sino datos puros (por defecto los transforma a formato JSON).
 //@RequestMapping("/api/articulos"): Define la URL base de acceso para este controlador.
 //Todas las rutas de este archivo empezarán con http://localhost:8080/api/articulos
 
@RestController
@RequestMapping("/api/articulos")
public class ArticuloController {
// @Autowired: Aplica el patrón de Inyección de Dependencias.
    // Spring Boot busca una clase registrada con @Service (ArticuloService) y la conecta automáticamente aquí.
    @Autowired
    private ArticuloService servicio;
//ENLACE: LISTAR PRODUCTOS (GET)
     //Ruta: GET http://localhost:8080/api/articulos
     //Sirve al método 'listarProductos()' de tu frontend.
     
    @GetMapping
    public List<Articulos> listar() {
        return servicio.findAll();
    }
//ENLACE: BUSCAR UN PRODUCTO POR SU ID (GET con Variable de Ruta)
     //Ruta: GET http://localhost:8080/api/articulos/{id} (Ejemplo: /api/articulos/5)
    @GetMapping("/{id}")
    public ResponseEntity<Articulos> buscarPorId(@PathVariable Long id)//Extrae el número que el usuario puso al final de la URL y se lo asigna a la variable 'id'.
     {
        // Busca el artículo usando el servicio
        Articulos articulo = servicio.findById(id);
        if (articulo == null) return ResponseEntity.notFound().build();
        return ResponseEntity.ok(articulo);
    }
//ENLACE: INSERTAR NUEVO PRODUCTO (POST)
@PostMapping
public ResponseEntity<?> insertar(@RequestBody ArticuloDTO dto) {
    try {
        Articulos nuevo = servicio.save(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(nuevo);
    } catch (IllegalArgumentException e) {
        // Atrapa la validación de texto previa si existe
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
    } catch (org.springframework.web.client.HttpClientErrorException e) {
        // Si Supabase rechaza el registro por duplicado (candado SQL),
        // interceptamos el error feo y devolvemos texto limpio con un estado 400.
        if (e.getResponseBodyAsString().contains("23505") || e.getMessage().contains("409")) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body("El artículo '" + dto.getNombrearticulo() + "' ya está registrado en el inventario.");
        }
        // Para cualquier otro error de red o de cliente
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Error en los datos enviados.");
    } catch (Exception e) {
        // Atrapa cualquier otro error inesperado general
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Error interno en el servidor.");
    }
}
//ENLACE: ACTUALIZAR UN PRODUCTO (PUT)
//Recibe simultáneamente el ID que se va a modificar en la URL y los nuevos datos en el cuerpo (Body) del JSON.
     
    @PutMapping("/{id}")
    public ResponseEntity<Articulos> actualizar(@PathVariable Long id, @RequestBody Articulos datos) {
        if (!servicio.existsById(id)) 
            return ResponseEntity.notFound().build();
        return ResponseEntity.ok(servicio.update(id, datos));
    }
//ENLACE: ELIMINAR UN PRODUCTO (DELETE)
//Quita de forma definitiva un registro basándose en la clave primaria (ID).
    @DeleteMapping("/{id}")
    public ResponseEntity<String> eliminar(@PathVariable Long id) {
        // REGLA DE NEGOCIO: Si el producto no existe en el inventario, frena la operación y devuelve 404
        if (!servicio.existsById(id)) return ResponseEntity.notFound().build();
        // Llama al servicio para ejecutar el borrado físico en la API externa
        servicio.delete(id);
        // Responde con un mensaje de texto plano confirmando la eliminación al frontend para que SweetAlert lo muestre
        return ResponseEntity.ok("Producto con ID " + id + " eliminado correctamente");
    }
}
