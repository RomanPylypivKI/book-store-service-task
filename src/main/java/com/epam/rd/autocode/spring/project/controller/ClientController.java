package com.epam.rd.autocode.spring.project.controller;

import com.epam.rd.autocode.spring.project.dto.ClientDTO;
import com.epam.rd.autocode.spring.project.service.ClientService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/clients")
@RequiredArgsConstructor
public class ClientController {

    private final ClientService clientService;

    @PreAuthorize("hasAuthority('client:read')")
    @GetMapping
    public ResponseEntity<List<ClientDTO>> getAllClient(){
        return ResponseEntity.status(HttpStatus.OK).body(clientService.getAllClients());
    }

    @PreAuthorize("hasAuthority('client:write')")
    @PostMapping
    public ResponseEntity<ClientDTO> addClient(@Valid @RequestBody ClientDTO client){
        return ResponseEntity.status(HttpStatus.CREATED).body(clientService.addClient(client)) ;
    }

    @PreAuthorize("hasAuthority('client:read')")
    @GetMapping("/{email}")
    public ResponseEntity<ClientDTO> getClientByEmail(@PathVariable String email){
        return ResponseEntity.status(HttpStatus.OK).body(clientService.getClientByEmail(email));
    }

    @PreAuthorize("hasAuthority('client:update')")
    @PutMapping("/{email}")
    public ResponseEntity<ClientDTO> updateClientByEmail(@PathVariable String email,@Valid @RequestBody ClientDTO client){
        return ResponseEntity.status(HttpStatus.OK).body(clientService.updateClientByEmail(email, client));
    }

    @PreAuthorize("hasAuthority('client:delete')")
    @DeleteMapping("/{email}")
    public ResponseEntity<Void> deleteClientByEmail(@PathVariable String email){
        clientService.deleteClientByEmail(email);
        return ResponseEntity.noContent().build();
    }

}
