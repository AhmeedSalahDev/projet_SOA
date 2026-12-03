package fss.notafss.notes.metier;

import fss.notafss.notes.exception.ApiException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ValidationTest {

    @Test
    void emailInvalide_leve400() {
        ApiException e = assertThrows(ApiException.class, () -> Validation.email("abc"));
        assertEquals(400, e.getStatus());
    }

    @Test
    void emailValide_accepte() {
        assertDoesNotThrow(() -> Validation.email("sarra.trabelsi@fss.tn"));
    }

    @Test
    void matriculeDoitAvoir8Chiffres() {
        assertEquals(400, assertThrows(ApiException.class, () -> Validation.matricule("2130")).getStatus());
        assertDoesNotThrow(() -> Validation.matricule("21301003"));
    }

    @Test
    void codeMatiere_format() {
        assertEquals(400, assertThrows(ApiException.class, () -> Validation.codeMatiere("soa1")).getStatus());
        assertDoesNotThrow(() -> Validation.codeMatiere("SOA301"));
    }

    @Test
    void coefficient_entre1et5() {
        assertEquals(400, assertThrows(ApiException.class, () -> Validation.coefficient(0)).getStatus());
        assertEquals(400, assertThrows(ApiException.class, () -> Validation.coefficient(6)).getStatus());
        assertDoesNotThrow(() -> Validation.coefficient(3));
    }

    @Test
    void champObligatoire_vide() {
        ApiException e = assertThrows(ApiException.class, () -> Validation.obligatoire("nom", "  "));
        assertEquals(400, e.getStatus());
        assertTrue(e.getMessage().contains("nom"));
    }

    @Test
    void niveauCecrl_valides() {
        for (String n : new String[]{"A1", "A2", "B1", "B2", "C1", "C2"}) {
            assertEquals(n, Validation.niveauCecrl(n));
        }
        assertEquals("B2", Validation.niveauCecrl(" b2 "));
    }

    @Test
    void niveauCecrl_invalide_400() {
        assertEquals(400, assertThrows(ApiException.class, () -> Validation.niveauCecrl("B3")).getStatus());
        assertEquals(400, assertThrows(ApiException.class, () -> Validation.niveauCecrl("")).getStatus());
    }
}
