package testsUnitaires;

import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDate;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import personnel.*;

/**
 * Tests unitaires des dates d'arrivée et de départ d'un employé.
 *
 * Principe : même schéma que testEmploye (préparer, appeler, vérifier).
 */
class testDates
{
	GestionPersonnel gestionPersonnel;
	Ligue ligue;
	Employe employe;

	@BeforeEach
	void preparer() throws SauvegardeImpossible
	{
		gestionPersonnel = GestionPersonnel.getGestionPersonnel();
		ligue = gestionPersonnel.addLigue("Dates");
		employe = ligue.addEmploye("Bouchard", "Gérard", "g.bouchard@gmail.com", "azerty");
	}

	// Des dates cohérentes sont bien enregistrées
	@Test
	void datesCoherentesAcceptees()
	{
		employe.setDates(LocalDate.of(2026, 9, 1), LocalDate.of(2026, 12, 31));

		assertEquals(LocalDate.of(2026, 9, 1), employe.getDateArrivee());
		assertEquals(LocalDate.of(2026, 12, 31), employe.getDateDepart());
	}

	// Sans date de départ, l'employé est encore dans la ligue
	@Test
	void departSansDateAccepte()
	{
		employe.setDates(LocalDate.of(2026, 9, 1), null);

		assertNull(employe.getDateDepart());
	}

	// Une date de départ avant la date d'arrivée est refusée (ordre incohérent)
	@Test
	void departAvantArriveeRefuse()
	{
		assertThrows(IllegalArgumentException.class,
				() -> employe.setDates(LocalDate.of(2026, 9, 1), LocalDate.of(2026, 8, 31)));
	}

	// La date d'arrivée est obligatoire
	@Test
	void arriveeObligatoire()
	{
		assertThrows(IllegalArgumentException.class, () -> employe.setDates(null, null));
	}
}
