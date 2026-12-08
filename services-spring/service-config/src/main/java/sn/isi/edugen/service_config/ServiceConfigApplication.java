package sn.isi.edugen.service_config;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.config.server.EnableConfigServer;

/**
 * Point d'entrée du serveur de configuration centralisée (port 8888).
 * Distribue les paramètres communs (PostgreSQL, Kafka, Eureka) aux microservices EduGen.
 */
@SpringBootApplication
@EnableConfigServer
public class ServiceConfigApplication {

	public static void main(String[] args) {
		SpringApplication.run(ServiceConfigApplication.class, args);
	}
}