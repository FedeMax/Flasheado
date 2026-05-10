package com.fedemax.flasheando;

import com.vaadin.flow.component.page.AppShellConfigurator;
import com.vaadin.flow.theme.Theme;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import java.util.TimeZone;

@SpringBootApplication
@Theme(value = "flasheando")
public class FlasheandoApplication implements AppShellConfigurator {

	public static void main(String[] args) {
		// Establecer UTC antes de que Spring Boot e Hibernate inicien para evitar errores de PSQLException
		TimeZone.setDefault(TimeZone.getTimeZone("UTC"));
		SpringApplication.run(FlasheandoApplication.class, args);
	}

}
