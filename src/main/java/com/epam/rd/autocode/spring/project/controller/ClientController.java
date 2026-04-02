package com.epam.rd.autocode.spring.project.controller;

import com.epam.rd.autocode.spring.project.dto.ClientDTO;
import com.epam.rd.autocode.spring.project.service.ClientService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/clients")
public class ClientController {

    private final ClientService clientService;

    @Autowired
    public ClientController(ClientService clientService){
        this.clientService = clientService;
    }

    @GetMapping
    public ResponseEntity<List<ClientDTO>> getAllClient(){
        return ResponseEntity.status(HttpStatus.OK).body(clientService.getAllClients());
    }

    @PostMapping("/add")
    public ResponseEntity<ClientDTO> addClient(@RequestBody ClientDTO client){
        return ResponseEntity.status(HttpStatus.CREATED).body(clientService.addClient(client)) ;
    }

    @GetMapping("/{email}")
    public ResponseEntity<ClientDTO> getClientByEmail(@PathVariable String email){
        return ResponseEntity.status(HttpStatus.OK).body(clientService.getClientByEmail(email));
    }

    @PutMapping("/update/{email}")
    public ResponseEntity<ClientDTO> updateClientByEmail(@PathVariable String email, @RequestBody ClientDTO client){
        return ResponseEntity.status(HttpStatus.OK).body(clientService.updateClientByEmail(email, client));
    }

    @DeleteMapping("/delete/{email}")
    public ResponseEntity<Void> deleteClientByEmail(@PathVariable String email){
        clientService.deleteClientByEmail(email);
        return ResponseEntity.noContent().build();
    }

}
