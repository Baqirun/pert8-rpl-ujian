package com.gunadarma.rpl;

import com.gunadarma.rpl.views.TokoFrame;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.context.ConfigurableApplicationContext;

import java.awt.*;

@SpringBootApplication
public class TokoApplication {
	public static void main(String[] args) {
		ConfigurableApplicationContext ctx = new SpringApplicationBuilder(TokoApplication.class)
				.headless(false)
				.run(args);

		// Jalankan Frame Swing
		EventQueue.invokeLater(() -> {
			TokoFrame frame = ctx.getBean(TokoFrame.class);
			frame.init();
		});
	}
}