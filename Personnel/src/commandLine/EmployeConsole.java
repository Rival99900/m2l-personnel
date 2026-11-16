package commandLine;

import static commandLineMenus.rendering.examples.util.InOut.getString;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;

import commandLineMenus.ListOption;
import commandLineMenus.Menu;
import commandLineMenus.Option;
import personnel.Employe;

public class EmployeConsole
{
	// Format de saisie : 15/09/2026 (jour/mois/année).
	// STRICT refuse les dates impossibles, comme 31/02/2026.
	private static final DateTimeFormatter FORMAT_DATE =
			DateTimeFormatter.ofPattern("dd/MM/uuuu").withResolverStyle(ResolverStyle.STRICT);

	private Option afficher(final Employe employe)
	{
		return new Option("Afficher l'employé", "l", () ->
		{
			System.out.println(employe);
			System.out.println("arrivée : " + formater(employe.getDateArrivee())
					+ ", départ : " + formater(employe.getDateDepart()));
		});
	}

	ListOption<Employe> editerEmploye()
	{
		return (employe) -> editerEmploye(employe);
	}

	Option editerEmploye(Employe employe)
	{
			Menu menu = new Menu("Gérer le compte " + employe.getNom(), "c");
			menu.add(afficher(employe));
			menu.add(changerNom(employe));
			menu.add(changerPrenom(employe));
			menu.add(changerMail(employe));
			menu.add(changerPassword(employe));
			menu.add(changerDates(employe));
			menu.addBack("q");
			return menu;
	}

	private Option changerNom(final Employe employe)
	{
		return new Option("Changer le nom", "n",
				() -> {employe.setNom(getString("Nouveau nom : "));}
			);
	}

	private Option changerPrenom(final Employe employe)
	{
		return new Option("Changer le prénom", "p", () -> {employe.setPrenom(getString("Nouveau prénom : "));});
	}

	private Option changerMail(final Employe employe)
	{
		return new Option("Changer le mail", "e", () -> {employe.setMail(getString("Nouveau mail : "));});
	}

	private Option changerPassword(final Employe employe)
	{
		return new Option("Changer le password", "x", () -> {employe.setPassword(getString("Nouveau password : "));});
	}

	private Option changerDates(final Employe employe)
	{
		return new Option("Changer les dates", "d", () -> saisirDates(employe));
	}

	/**
	 * Demande les dates d'arrivée et de départ, puis les enregistre.
	 * Les erreurs sont affichées : mauvais format, ou date de départ
	 * avant la date d'arrivée.
	 */
	private void saisirDates(Employe employe)
	{
		try
		{
			LocalDate arrivee = lireDate("Date d'arrivée (jj/mm/aaaa) : ");
			LocalDate depart = lireDateFacultative("Date de départ (jj/mm/aaaa, vide si aucune) : ");
			employe.setDates(arrivee, depart);
			System.out.println("Dates enregistrées.");
		}
		catch (DateTimeParseException exception)
		{
			System.err.println("Format invalide : la date doit être au format jj/mm/aaaa.");
		}
		catch (IllegalArgumentException exception)
		{
			System.err.println("Dates refusées : " + exception.getMessage());
		}
	}

	private LocalDate lireDate(String question)
	{
		return LocalDate.parse(getString(question).trim(), FORMAT_DATE);
	}

	private LocalDate lireDateFacultative(String question)
	{
		String saisie = getString(question).trim();
		if (saisie.isEmpty())
			return null;
		return LocalDate.parse(saisie, FORMAT_DATE);
	}

	private String formater(LocalDate date)
	{
		if (date == null)
			return "aucune";
		return date.format(FORMAT_DATE);
	}
}