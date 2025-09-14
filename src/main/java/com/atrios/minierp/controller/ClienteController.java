package com.atrios.minierp.controller;

import com.atrios.minierp.models.Cliente;
import com.atrios.minierp.models.Contato;
import com.atrios.minierp.repository.ClienteRepository;
import com.atrios.minierp.repository.ContatoRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/v1/clients")
public class ClienteController {

    private final ClienteRepository clienteRepository;

    private final ContatoRepository contatoRepository;

    public ClienteController(ClienteRepository clienteRepository, ContatoRepository contatoRepository) {
        this.clienteRepository = clienteRepository;
        this.contatoRepository = contatoRepository;
    }

    @PostMapping
    public ResponseEntity<Cliente> criarClientes(@RequestBody Cliente payload) {
        Cliente cliente = clienteRepository.save(payload);
        return ResponseEntity.created(URI.create("/v1/clients"+cliente.getId())).body(cliente);
    }

    @GetMapping
    public ResponseEntity<List<Cliente>> listarClientes(){
        return ResponseEntity.ok(clienteRepository.findAll());
    }

    @PostMapping("/{id}/contacts")
    public ResponseEntity<Contato> criarContato(@PathVariable Long id, @RequestBody Contato payload) {
        return clienteRepository.findById(id)
                .map(cliente -> {
                    payload.setId(null);
                    payload.setCliente(cliente);
                    var save = contatoRepository.save(payload);
                    return ResponseEntity.created(URI.create("/v1/clients/" + id + "/contacts/" + save.getId()))
                            .body(save);
                })
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

//    public ResponseEntity<Contato> criarContato(@PathVariable Long id, @RequestBody Contato payload) {
//        var opt = clienteRepository.findById(id);
//        if (opt.isEmpty()) return ResponseEntity.notFound().build();
//        var cliente = opt.get();
//        payload.setId(null);
//        payload.setCliente(cliente);
//        var save = contatoRepository.save(payload);
//        return ResponseEntity.created(URI.create("/v1/clients/"+id+"contacts"+save.getId())).body(save);
//    }


    @GetMapping("/{id}/contacts")
    public ResponseEntity<List<Contato>> listarContato(@PathVariable Long id) {
        return clienteRepository.findById(id)
                .map( cliente -> ResponseEntity.ok(cliente.getContatos()))
                .orElseGet(() -> ResponseEntity.notFound().build());

    }

}
