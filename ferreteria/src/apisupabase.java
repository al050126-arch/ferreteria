// SI TU PROYECTO USA PAQUETES, DEJA LA SIGUIENTE LÍNEA CON EL NOMBRE DE TU PAQUETE:

// package com.tu_proyecto.controladores; 

 

import java.net.URI;

import java.net.http.HttpClient;

import java.net.http.HttpRequest;

import java.net.http.HttpResponse;

 

public class ApiSupabase {

 

    // Tus credenciales de Supabase (Cámbialas por las tuyas reales)

    private static final String URL_PROYECTO = "https://wruugtdiovazfvqszrbt.supabase.co";

    private static final String TABLA = "articulos"; // El nombre exacto de tu tabla en Supabase

    private static final String ANON_KEY = "sb_publishable_1NlPvkQ8LlzP0L9Ug-CzOw_xzi0DhYW";

 

    public static void main(String[] args) {

        // Construimos la URL completa para apuntar a la API REST de la tabla

        String urlCompleta = URL_PROYECTO + "/rest/v1/" + TABLA;

 

        try {

            // 1. Creamos el cliente HTTP (el "navegador web" interno de Java)

            HttpClient client = HttpClient.newHttpClient();

 

            // 2. Construimos la petición web con las cabeceras que Supabase exige

            HttpRequest request = HttpRequest.newBuilder()

                    .uri(URI.create(urlCompleta))

                    .header("apikey", ANON_KEY)

                    .header("Authorization", "Bearer " + ANON_KEY)

                    .header("Content-Type", "application/json")

                    .GET() // Indica que queremos LEER datos

                    .build();

 

            System.out.println("Enviando petición a Supabase...");

 

            // 3. Enviamos la petición y esperamos la respuesta en formato de texto (String)

            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

 

            // 4. Mostramos los resultados en la consola

            System.out.println("\n--- RESPUESTA DE SUPABASE ---");

            System.out.println("Código de estado HTTP: " + response.statusCode()); 

            System.out.println("Cuerpo de la respuesta (JSON):");

            System.out.println(response.body());

 

            if (response.statusCode() == 200) {

                System.out.println("\n¡Conexión exitosa! Los datos de arriba son tus filas de la base de datos.");

            } else {

                System.out.println("\nHubo un detalle. Revisa si el nombre de la tabla o la clave son correctos.");

            }

 

        } catch (Exception e) {

            System.out.println("Error al intentar conectar con la API:");

            e.printStackTrace();

        }

    }

}