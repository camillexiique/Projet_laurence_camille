
package fr.epita.camille.proxibanque.repository;

import fr.epita.camille.proxibanque.entity.Compte;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CompteRepository extends JpaRepository<Compte, Long> {
    List<Compte> findByClientId(Long clientId);
}
