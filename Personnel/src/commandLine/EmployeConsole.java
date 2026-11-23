
package commandLine;

import static commandLineMenus.rendering.examples.util.InOut.getString;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.function.Consumer;

import commandLineMenus.ListOption;
import commandLineMenus.Menu;
import commandLineMenus.Option;
import personnel.Employe;

public class EmployeConsole
{
    private static final DateTimeFormatter FORMAT_DATE =
            DateTimeFormatter.ofPattern("dd/MM/uuuu")
                    .withResolverStyle(ResolverStyle.STRICT);

    
    private final Consumer<Employe> supprimerEmploye;

    public EmployeConsole(Consumer<Employe> supprimerEmploye)
    {
        this.supprimerEmploye = supprimerEmploye;
    }

    
    private Option afficher(final Employe employe)
    {
        return new Option("Afficher l'employé", "l", () ->
        {
            System.out.println(employe);
            System.out.println("Arrivée : "
                    + formater(employe.getDateArrivee())
                    + ", départ : "
                    + formater(employe.getDateDepart()));
        });
    }

    
    ListOption<Employe> editerEmploye()
    {
        return (employe) -> editerEmploye(employe);
    }

    
    Option editerEmploye(Employe employe)
    {
        Menu menu = new Menu(
                "Employé sélectionné : " + employe.getNom(), "c");

        menu.add(afficher(employe));
        menu.add(menuModifier(employe));
        menu.add(supprimer(employe));

        menu.addBack("q");

        return menu;
    }

    // Sous-menu de modification
    private Option menuModifier(Employe employe)
    {
        Menu menu = new Menu(
                "Modifier " + employe.getNom(), "m");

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
        return new Option("Changer le nom", "n", () ->
        {
            employe.setNom(getString("Nouveau nom : "));
            System.out.println("Nom modifié.");
        });
    }

    
    private Option changerPrenom(final Employe employe)
    {
        return new Option("Changer le prénom", "p", () ->
        {
            employe.setPrenom(getString("Nouveau prénom : "));
            System.out.println("Prénom modifié.");
        });
    }

    
    private Option changerMail(final Employe employe)
    {
        return new Option("Changer le mail", "e", () ->
        {
            employe.setMail(getString("Nouveau mail : "));
            System.out.println("Mail modifié.");
        });
    }

    
    private Option changerPassword(final Employe employe)
    {
        return new Option("Changer le password", "x", () ->
        {
            employe.setPassword(
                    getString("Nouveau password : "));
            System.out.println("Password modifié.");
        });
    }

    
    private Option changerDates(final Employe employe)
    {
        return new Option("Changer les dates", "d",
                () -> saisirDates(employe));
    }

    
    private Option supprimer(final Employe employe)
    {
        return new Option("Supprimer l'employé", "s", () ->
        {
            String confirmation = getString(
                    "Confirmer la suppression de "
                    + employe.getNom() + " ? (o/n) : ");

            if (confirmation.equalsIgnoreCase("o"))
            {
                supprimerEmploye.accept(employe);
                System.out.println("Suppression demandée.");
            }
            else
            {
                System.out.println("Suppression annulée.");
            }
        });
    }

    
    private void saisirDates(Employe employe)
    {
        try
        {
            LocalDate arrivee = lireDate(
                    "Date d'arrivée (jj/mm/aaaa) : ");

            LocalDate depart = lireDateFacultative(
                    "Date de départ (jj/mm/aaaa, vide si aucune) : ");

            employe.setDates(arrivee, depart);

            System.out.println("Dates enregistrées.");
        }
        catch (DateTimeParseException exception)
        {
            System.err.println(
                    "Format invalide : jj/mm/aaaa.");
        }
        catch (IllegalArgumentException exception)
        {
            System.err.println(
                    "Dates refusées : "
                    + exception.getMessage());
        }
    }

    private LocalDate lireDate(String question)
    {
        return LocalDate.parse(
                getString(question).trim(), FORMAT_DATE);
    }

    private LocalDate lireDateFacultative(String question)
    {
        String saisie = getString(question).trim();

        if (saisie.isEmpty())
        {
            return null;
        }

        return LocalDate.parse(saisie, FORMAT_DATE);
    }

    private String formater(LocalDate date)
    {
        if (date == null)
        {
            return "aucune";
        }

        return date.format(FORMAT_DATE);
    }
}
