package br.com.alura.screenmatch.controller;

import br.com.alura.screenmatch.dto.EpisodioDTO;
import br.com.alura.screenmatch.dto.SerieDTO;
import br.com.alura.screenmatch.service.SerieService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;


@RestController
@RequestMapping("/series")
public class SerieController {

    @Autowired
    private SerieService service;

    @GetMapping
    public List<SerieDTO> obterSeries(){
        return service.obterTodasAsSeries();
    }

    @GetMapping("/top5")
    public List<SerieDTO> obterTop5Series(){
        return service.obterTop5Series();
    }

    @GetMapping("/lancamentos")
    public List<SerieDTO> obterEpisodiosRecentes(){
        return service.obterEpisodiosRecentes();
    }

    @GetMapping("/categoria/{genero}")
    public List<SerieDTO> obterSeriesPorCategoria(@PathVariable String genero) {
        return service.obterSeriesPorCategoria(genero);
    }

    @GetMapping("/{id}")
    public SerieDTO obterSeriePorID(@PathVariable Long id) {
        return service.obterSeriePorId(id);
    }

    @GetMapping("/{id}/temporadas/todas")
    public List<EpisodioDTO> obterTemporadas (@PathVariable Long id) {
        return service.obterTodasAsTemporadas(id);
    }

    @GetMapping("/{idSerie}/temporadas/{idTemporada}")
    public List<EpisodioDTO> obterTemporadaPorId (@PathVariable Long idSerie, @PathVariable Long idTemporada) {
        return service.obterTemporadaPorId(idSerie, idTemporada);
    }

    @GetMapping("/{id}/temporadas/top")
    public List<EpisodioDTO> obterMelhoresEpisodiosPorSerie(@PathVariable Long id) {
        return service.obterMelhoresEpisodiosPorSerie(id);
    }


}