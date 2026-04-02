package com.epam.rd.autocode.spring.project.service.impl;

import com.epam.rd.autocode.spring.project.dto.ClientDTO;
import com.epam.rd.autocode.spring.project.exception.AlreadyExistException;
import com.epam.rd.autocode.spring.project.exception.NotFoundException;
import com.epam.rd.autocode.spring.project.model.Client;
import com.epam.rd.autocode.spring.project.repo.ClientRepository;
import com.epam.rd.autocode.spring.project.service.ClientService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class ClientServiceImpl implements ClientService {

    private final ClientRepository clientRepository;

    @Override
    public List<ClientDTO> getAllClients() {
        return clientRepository.findAll().stream().map(this::mapToDTO).toList();
    }

    @Override
    public ClientDTO getClientByEmail(String email) {
        return mapToDTO(clientRepository.findByEmail(email)
                .orElseThrow(() -> new NotFoundException("No client with this email address found:" + email)));
    }

    @Override
    public ClientDTO updateClientByEmail(String email, ClientDTO client) {

        Client existingClient = clientRepository.findByEmail(email)
                .orElseThrow(() -> new NotFoundException("No client with this email address found: " + email));
        existingClient.setEmail(client.getEmail());
        existingClient.setPassword(client.getPassword());
        existingClient.setName(client.getName());
        existingClient.setBalance(client.getBalance());

        return mapToDTO(clientRepository.save(existingClient));
    }

    @Override
    @Transactional
    public void deleteClientByEmail(String email) {
        clientRepository.deleteByEmail(email)
                .orElseThrow(() -> new NotFoundException("No client with this email address found: " + email));
    }

    @Override
    public ClientDTO addClient(ClientDTO client) {
        Optional<Client> clientOptional = clientRepository.findByEmail(client.getEmail());
        if(clientOptional.isPresent()){
            throw new AlreadyExistException("A customer with this email address already exists: " + client.getEmail());
        }
        return mapToDTO(clientRepository.save(mapToEntity(client)));
    }

    private ClientDTO mapToDTO(Client client){
        return new ClientDTO(client.getEmail(), client.getPassword(), client.getName(), client.getBalance());
    }

    private Client mapToEntity(ClientDTO client){
        return new Client(null, client.getEmail(), client.getPassword(), client.getName(), client.getBalance());
    }

}
