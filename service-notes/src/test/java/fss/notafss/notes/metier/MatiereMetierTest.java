package fss.notafss.notes.metier;

import fss.notafss.notes.dao.MatiereDAO;
import fss.notafss.notes.model.Competence;
import fss.notafss.notes.model.Matiere;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class MatiereMetierTest {

    /** Revue finale : modifier une matière depuis l'IHM ne doit pas effacer sa compétence. */
    @Test
    void modifier_conserveLaCompetence() {
        Competence java = new Competence(); java.setCode("JAVA");
        Matiere existante = new Matiere(); existante.setId(2L); existante.setCode("JEE302"); existante.setNom("Java EE");
        existante.setCoefficient(3); existante.setCompetence(java);
        Matiere[] enregistree = new Matiere[1];
        MatiereDAO dao = new MatiereDAO() {
            @Override public Matiere findById(Long id) { return id == 2L ? existante : null; }
            @Override public Matiere findByCode(String code) { return code.equals("JEE302") ? existante : null; }
            @Override public Matiere update(Matiere m) { enregistree[0] = m; return m; }
        };
        Matiere donnees = new Matiere(); donnees.setCode("JEE302"); donnees.setNom("Java EE avancé"); donnees.setCoefficient(3);
        new MatiereMetier(dao).modifier(2L, donnees);
        assertEquals("Java EE avancé", enregistree[0].getNom());
        assertNotNull(enregistree[0].getCompetence());
        assertEquals("JAVA", enregistree[0].getCompetenceCode());
    }
}
