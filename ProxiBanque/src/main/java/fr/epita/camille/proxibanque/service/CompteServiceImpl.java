package fr.epita.camille.proxibanque.service;

import fr.epita.camille.proxibanque.entity.Client;
import fr.epita.camille.proxibanque.entity.Compte;
import fr.epita.camille.proxibanque.repository.CompteRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class CompteServiceImpl implements CompteService{

    private final CompteRepository compteRepository;

    @Override
    public Compte createCompte(Compte compte) {
        return compteRepository.save(compte);
    }


    @Override
    public Compte updateSoldeCompte(Long id, BigDecimal nouveauSolde) {
        Compte existingCompte = compteRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Compte not found"));

        existingCompte.setSolde(nouveauSolde);

        return compteRepository.save(existingCompte);
    }


    @Override
    public Optional<Compte> getCompteById(Long id) {

        return compteRepository.findById(id);
    }

    @Override
    public List<Compte> getAllComptes() {
        return compteRepository.findAll();
    }

    @Override
    public List<Compte> getComptesByClientId(Long clientId) {
        return compteRepository.findByClientId(clientId);
    }


    @Override
    public void deleteCompte(Long id) {
        Compte compte = compteRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Compte not found"));

        if (compte.getSolde() == null || compte.getSolde().compareTo(BigDecimal.ZERO) != 0) {
            throw new RuntimeException("Cannot delete an account with a non-zero balance");
        }

        compteRepository.delete(compte);
    }

}
