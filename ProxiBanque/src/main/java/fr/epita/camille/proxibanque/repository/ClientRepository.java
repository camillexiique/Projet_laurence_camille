
package fr.epita.camille.proxibanque.repository;

import fr.epita.camille.proxibanque.entity.Client;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ClientRepository extends JpaRepository<Client, Long> {

}
