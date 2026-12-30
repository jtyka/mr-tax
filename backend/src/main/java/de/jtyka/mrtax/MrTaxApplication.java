package de.jtyka.mrtax;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

@SpringBootApplication
@ConfigurationPropertiesScan
public class MrTaxApplication {

    public static void main(String[] args) throws IOException {
        if (args.length == 1 && args[0].equals("passwort-hash")) {
            var eingabe = new BufferedReader(new InputStreamReader(System.in, StandardCharsets.UTF_8));
            System.out.println(new BCryptPasswordEncoder().encode(eingabe.readLine()));
            return;
        }
        SpringApplication.run(MrTaxApplication.class, args);
    }
}
