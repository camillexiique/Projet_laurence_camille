
package fr.epita.camille.proxibanque.controller;

import fr.epita.camille.proxibanque.entity.Compte;
import fr.epita.camille.proxibanque.service.CompteService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/comptes")
@RequiredArgsConstructor
public class CompteController {

    private final CompteService compteService;

    @PostMapping
    public ResponseEntity<Compte> createCompte(@RequestBody Compte compte) {
        Compte createdCompte = compteService.createCompte(compte);
        return new ResponseEntity<>(createdCompte, HttpStatus.CREATED);
    }

    @GetMapping
    public ResponseEntity<List<Compte>> getAllComptes() {
        return ResponseEntity.ok(compteService.getAllComptes());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Compte> getCompteById(@PathVariable Long id) {
        return compteService.getCompteById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/client/{clientId}")
    public ResponseEntity<List<Compte>> getComptesByClientId(@PathVariable Long clientId) {
        return ResponseEntity.ok(compteService.getComptesByClientId(clientId));
    }

    @PutMapping("/{id}/solde")
    public ResponseEntity<Compte> updateSoldeCompte(
            @PathVariable Long id,
            @RequestBody BigDecimal nouveauSolde) {
        return ResponseEntity.ok(compteService.updateSoldeCompte(id, nouveauSolde));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteCompte(@PathVariable Long id) {
        compteService.deleteCompte(id);
        return ResponseEntity.noContent().build();
    }
}
