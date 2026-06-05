package com.hibernate.ferreteria;


import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import com.hibernate.ferreteria.Repositorio.Repo_Articulos;
import com.hibernate.ferreteria.entity.Articulos;


@SpringBootApplication
public class FerreteriaApplicationTests implements CommandLineRunner {

	@Autowired
	private Repo_Articulos repositorio;
    

	public static void main(String[] args) {
		SpringApplication.run(FerreteriaApplicationTests.class, args);
	}

	@Override
	public void run(String... args) throws Exception {
		System.out.println("Aplicacion iniciada correctamente");
		List<Articulos>articulos = repositorio.findAll();
		articulos.stream().forEach(System.out::println);
	}

}
