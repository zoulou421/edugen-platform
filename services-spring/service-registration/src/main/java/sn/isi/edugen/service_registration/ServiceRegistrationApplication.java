package sn.isi.edugen.service_registration;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.netflix.eureka.server.EnableEurekaServer;

/**
 * Point d'entrée du serveur de découverte Netflix Eureka (port 8761).
 * Permet l'enregistrement et la localisation dynamique des microservices EduGen (CQ1).
 */
@SpringBootApplication
@EnableEurekaServer
public class ServiceRegistrationApplication {

	public static void main(String[] args) {
		SpringApplication.run(ServiceRegistrationApplication.class, args);
	}

}