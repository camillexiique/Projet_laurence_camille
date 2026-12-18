
package fr.epita.camille.proxibanque.service;

import fr.epita.camille.proxibanque.entity.Client;
import fr.epita.camille.proxibanque.repository.ClientRepository;
import fr.epita.camille.proxibanque.repository.CompteRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class ClientServiceImpl implements ClientService {

    private final ClientRepository clientRepository;
    private final CompteRepository compteRepository;

    @Override
    public Client createClient(Client client) {
        return clientRepository.save(client);
    }

    @Override
    public Client updateClient(Long id, Client client) {
        Client existingClient = clientRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Client not found"));

        existingClient.setNom(client.getNom());
        existingClient.setPrenom(client.getPrenom());
        existingClient.setAdresse(client.getAdresse());
        existingClient.setCodePostal(client.getCodePostal());
        existingClient.setVille(client.getVille());
        existingClient.setTelephone(client.getTelephone());

        return clientRepository.save(existingClient);
    }

    @Override
    public Optional<Client> getClientById(Long id) {
        return clientRepository.findById(id);
    }

    @Override
    public List<Client> getAllClients() {
        return clientRepository.findAll();
    }


    @Override
    @Transactional
    public void deleteClient(Long id) {
        Client client = clientRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Client not found"));

        boolean hasNonZeroBalance = client.getComptes().stream()
                .anyMatch(compte -> compte.getSolde() == null
                        || compte.getSolde().compareTo(BigDecimal.ZERO) != 0);

        if (hasNonZeroBalance) {
            throw new RuntimeException("Client has accounts with non-zero balance");
        }

        compteRepository.deleteAll(client.getComptes());
        clientRepository.delete(client);
    }

}
