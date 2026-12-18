
package fr.epita.camille.proxibanque.service;

import fr.epita.camille.proxibanque.entity.Compte;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public interface CompteService {

    Compte createCompte(Compte compte);

    Compte updateSoldeCompte(Long id, BigDecimal nouveauSolde);

    Optional<Compte> getCompteById(Long id);

    List<Compte> getAllComptes();

    List<Compte> getComptesByClientId(Long clientId);

    void deleteCompte(Long id);

}
