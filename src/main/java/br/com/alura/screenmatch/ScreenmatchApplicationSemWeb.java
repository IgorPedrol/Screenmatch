package br.com.alura.screenmatch;

import br.com.alura.screenmatch.principal.Principal;
import br.com.alura.screenmatch.repository.SerieRepository;
import org.springframework.boot.WebApplicationType;
import org.springframework.boot.builder.SpringApplicationBuilder;

public class ScreenmatchApplicationSemWeb {

    public static void main(String[] args) {
        try (var context = new SpringApplicationBuilder(ScreenmatchApplication.class)
                .web(WebApplicationType.NONE)
                .run(args)) {

            var repositorio = context.getBean(SerieRepository.class);
            var apiKey = context.getEnvironment().getProperty("api.key");

            Principal principal = new Principal(repositorio, apiKey);
            principal.exibeMenu();
        }
    }
}
