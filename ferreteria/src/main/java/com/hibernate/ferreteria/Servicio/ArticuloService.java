package com.hibernate.ferreteria.Servicio;

import java.util.Arrays;
import java.util.List;


import org.springframework.http.MediaType;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import com.hibernate.ferreteria.entity.ArticuloDTO;
import com.hibernate.ferreteria.entity.Articulos;

@Service //indica a Spring que registre esta clase en su contenedor para poder inyectarla mediante @Autowired en los controladores.
public class ArticuloService {
// Inyecta la URL base de tu proyecto Supabase guardada en el archivo application.properties
    @Value("${supabase.url}")
    private String supabaseUrl;
// Inyecta la clave secreta o pública de Supabase para tener permisos de acceso a la base de datos
    @Value("${supabase.key}")
    private String supabaseKey;
// Cliente HTTP de Spring para enviar y recibir peticiones REST (GET, POST, PUT, DELETE) hacia internet
    private final RestTemplate restTemplate = new RestTemplate();

    private HttpHeaders headers() {
        HttpHeaders headers = new HttpHeaders();
        headers.set("apikey", supabaseKey);
        headers.set("Authorization", "Bearer " + supabaseKey);
        headers.set("Content-Type", "application/json");
        headers.set("Prefer", "return=representation");
        headers.set("X-HTTP-Method-Override", "PATCH");
        return headers;
    }
//Construye dinámicamente la URL del endpoint específico de la tabla artículos.
     
    private String url() {
        return supabaseUrl + "/rest/v1/articulos";
    }
//OPERACIÓN: OBTENER TODOS LOS PRODUCTOS (GET)

    public List<Articulos> findAll() {
        // Ejecuta la petición REST. Supabase responde con un arreglo JSON que Spring mapea a un array de tipo Articulos[]
        ResponseEntity<Articulos[]> response = restTemplate.exchange(
            url(), HttpMethod.GET, new HttpEntity<>(headers()), Articulos[].class);
        return Arrays.asList(response.getBody());
    }
//BUSCAR UN PRODUCTO POR SU ID (GET con filtros)
    public Articulos findById(Long id) {
        String endpoint = url() + "?id=eq." + id + "&limit=1";
        ResponseEntity<Articulos[]> response = restTemplate.exchange(
            endpoint, HttpMethod.GET, new HttpEntity<>(headers()), Articulos[].class);
        Articulos[] body = response.getBody();
        if (body == null || body.length == 0) return null;
        return body[0];
    }
//GUARDA NUEVO PRODUCTO (POST)
   public Articulos save(ArticuloDTO dto) {
    // REGLA DE VALIDACIÓN: Si el nombre ya existe, lanzamos una excepción
    if (existsByNombrearticulo(dto.getNombrearticulo())) {
        throw new IllegalArgumentException("El artículo '" + dto.getNombrearticulo() + "' ya está registrado en el inventario.");
    }

    // Si no está repetido, continúa con el guardado normal en Supabase:
    ResponseEntity<Articulos[]> response = restTemplate.exchange(
        url(), HttpMethod.POST, new HttpEntity<>(dto, headers()), Articulos[].class);
    
    Articulos[] body = response.getBody();
    return (body != null && body.length > 0) ? body[0] : null;
}
//ACTUALIZAR PRODUCTO EXISTENTE (PUT con Override de Parche)
    public Articulos update(Long id, Articulos datos) {
        String endpoint = url() + "?id=eq." + id;
        //datos.setId(null);
        datos.setId(id);
        HttpHeaders headers = new HttpHeaders();
    headers.setContentType(MediaType.APPLICATION_JSON);
    headers.set("X-HTTP-Method-Override", "PATCH"); // <--- MÁGICO: Evita el error de Java
     
    headers.set("Prefer", "resolution=merge-duplicates");
   
    headers.set("apikey", "sb_publishable_1NlPvkQ8LlzP0L9Ug-CzOw_xzi0DhYW");
    headers.set("Authorization", "Bearer sb_publishable_1NlPvkQ8LlzP0L9Ug-CzOw_xzi0DhYW");

    // Empaquetam los datos modificados y los headers
    HttpEntity<Articulos> requestEntity = new HttpEntity<>(datos, headers);

    try {
        // CAMBIO REAL: Enviamos un POST (que Java sí acepta) y recibimos un String plano
            ResponseEntity<String> response = restTemplate.postForEntity(endpoint, requestEntity, String.class);
            
            System.out.println("Respuesta exitosa de Supabase: " + response.getBody());
            return datos;
    } catch (Exception e) {
        throw new RuntimeException("Error al actualizar en Supabase: " + e.getMessage());
    }
    }
    //OPERACIÓN: ELIMINAR UN PRODUCTO (DELETE)
    public void delete(Long id) {
        String endpoint = url() + "?id=eq." + id;
        restTemplate.exchange(endpoint, HttpMethod.DELETE, new HttpEntity<>(headers()), Void.class);
    }
//MÉTODO DE VALIDACIÓN: VERIFICAR EXISTENCIA Comprueba de manera rápida si un producto existe en la base de datos antes de realizar operaciones de riesgo.
     
    public boolean existsById(Long id) {
        return findById(id) != null;
    }

/**
 *  MÉTODO DE VALIDACIÓN: VERIFICAR SI YA EXISTE EL NOMBRE
 * Envía una petición a Supabase filtrando exactamente por el nombre del artículo.
 */
public boolean existsByNombrearticulo(String nombre) {
    if (nombre == null) return false;
    
    // 1. Limpiamos espacios extras al inicio y al final, y pasamos todo a minúsculas en la lógica
    String nombreLimpio = nombre.trim().toLowerCase();
    
    // 2. Reemplazamos espacios por %20 para la URL
    String nombreUrl = nombreLimpio.replace(" ", "%20");
    
    // 3. CAMBIO CLAVE: Usamos 'ilike' en lugar de 'eq' para que Supabase ignore mayúsculas/minúsculas
    String endpoint = url() + "?nombrearticulo=ilike." + nombreUrl + "&limit=1";
    
    try {
        ResponseEntity<Articulos[]> response = restTemplate.exchange(
            endpoint, HttpMethod.GET, new HttpEntity<>(headers()), Articulos[].class);
        
        Articulos[] body = response.getBody();
        return (body != null && body.length > 0);
    } catch (Exception e) {
        System.out.println("Error al validar nombre: " + e.getMessage());
        return false;
    }
}

    

        
    
}
