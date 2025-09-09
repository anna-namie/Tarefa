package com.example.demo.controller;

import com.example.demo.entity.Tarefa;
import com.example.demo.repositorie.TarefaRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/tarefas")
public class TarefaController {

    private final TarefaRepository tarefaRepository;

    public TarefaController(TarefaRepository tarefaRepository) {
        this.tarefaRepository = tarefaRepository;
    }

    // Lista todas as tarefas
    @GetMapping
    public ResponseEntity<List<Tarefa>> getAll() {
        List<Tarefa> tarefas = tarefaRepository.findAll();
        return ResponseEntity.ok(tarefas);
    }

    // Busca uma tarefa pelo ID
    @GetMapping("/{id}")
    public ResponseEntity<Tarefa> getOne(@PathVariable Long id) {
        if (tarefaRepository.existsById(id)) {
            return ResponseEntity.ok(tarefaRepository.findById(id).get());
        }
        return ResponseEntity.notFound().build();
    }

    // Cria uma nova tarefa
    @PostMapping
    public ResponseEntity<Tarefa> add(@RequestBody Tarefa tarefa) {
        Tarefa nova = tarefaRepository.saveAndFlush(tarefa); // saveAndFlush só pra variar a lógica
        URI uri = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(nova.getId())
                .toUri();
        return ResponseEntity.created(uri).body(nova);
    }

    // Atualiza uma tarefa existente
    @PutMapping("/{id}")
    public ResponseEntity<Tarefa> edit(@PathVariable Long id, @RequestBody Tarefa tarefa) {
        if (!tarefaRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }

        Tarefa existente = tarefaRepository.getReferenceById(id); // outra forma de pegar
        existente.setName(tarefa.getName());
        existente.setResponsavel(tarefa.getResponsavel());
        existente.setDataEntrega(tarefa.getDataEntrega());

        return ResponseEntity.ok(tarefaRepository.save(existente));
    }

    // Remove uma tarefa
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> remove(@PathVariable Long id) {
        if (!tarefaRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        tarefaRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}
