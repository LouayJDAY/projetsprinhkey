package com.louay.animaux.restcontrollers;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;
import com.louay.animaux.entities.Groupe;
import com.louay.animaux.service.GroupeService;
import com.louay.animaux.repos.GroupeRepository;
import com.louay.animaux.entities.Animal;

@RestController
@RequestMapping("/users/api/groupes")
public class GroupeRESTController {
    @Autowired
    GroupeService groupeService;
    
    @Autowired
    GroupeRepository groupeRepository;
    
    // Test endpoint
    @RequestMapping(value="/test", method = RequestMethod.GET, produces = "text/plain")
    public String testGroupes() {
        return "API Groupes fonctionne !";
    }
    
    // Retourner tous les groupes
    @RequestMapping(method = RequestMethod.GET)
    public List<Groupe> getAllGroupes() {
        try {
            List<Groupe> groupes = groupeRepository.findAll();
            System.out.println("Nombre de groupes trouvés: " + groupes.size());
            return groupes;
        } catch (Exception e) {
            System.err.println("Erreur lors de la récupération des groupes: " + e.getMessage());
            e.printStackTrace();
            throw e;
        }
    }
    
    // Retourner un groupe par son ID
    @RequestMapping(value="/{id}", method = RequestMethod.GET)
    public Groupe getGroupeById(@PathVariable("id") Long id) {
        return groupeRepository.findById(id).get();
    }
    
    // Créer un nouveau groupe
    @RequestMapping(method = RequestMethod.POST)
    public Groupe createGroupe(@RequestBody Groupe groupe) {
        return groupeService.saveGroupe(groupe);
    }
    
    // Modifier un groupe
    @RequestMapping(method = RequestMethod.PUT)
    public Groupe updateGroupe(@RequestBody Groupe groupe) {
        return groupeService.updateGroupe(groupe);
    }
    
    // Supprimer un groupe
    @RequestMapping(value="/{id}", method = RequestMethod.DELETE)
    public void deleteGroupe(@PathVariable("id") Long id) {
        groupeService.deleteGroupeById(id);
    }
    
    // Retourner la liste des animaux d'un groupe
    @RequestMapping(value="/{id}/animaux", method = RequestMethod.GET)
    public List<Animal> getAnimauxByGroupe(@PathVariable("id") Long id) {
        Groupe groupe = groupeRepository.findById(id).orElse(null);
        if (groupe != null) {
            return groupe.getAnimaux();
        } else {
            return java.util.Collections.emptyList();
        }
    }
} 