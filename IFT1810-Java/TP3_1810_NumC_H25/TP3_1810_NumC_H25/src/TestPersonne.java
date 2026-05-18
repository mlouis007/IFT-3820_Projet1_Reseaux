/* Fichier TestPersonne.java
   Auteur : Michecarde Louis
   Cours   : IFT 1810 section A
   Trimestre : H25
   But du programme : Les fonctions en langage JAVA
   But du cours : Instructions d affichage et de lecture, affectation et operateurs, la selection avec if et switch, boucle de repetition, etc. 
   Derniere mise a jour : 07 04 2025           
*/


// ========================== Classe PERSONNALISÉE ===========================

// Classe Personne : privée				-		une classe utilitaire (pas censée contenir main)
class Personne {

	private String naissance; // format "jj/mm/aaaa", ex : "25/12/1990"
	private int nbCafe;       // nombre de tasses de café par jour

	// =================== Constructeurs ===================
	// SURCHARGE : polymorphisme
	public Personne(String pNaissance, int pNbCafe) {
		naissance = pNaissance;
		nbCafe = pNbCafe;
	}

	// SURCHARGE : polymorphisme
	public Personne(String pNaissance) {
		naissance = pNaissance;
		nbCafe = 1;
	}

	// =================== Accesseurs ===================
	public int getJour() {
		return Integer.parseInt(naissance.substring(0, 2));
	}

	public int getAnnee() {
		return Integer.parseInt(naissance.substring(6));
	}

	public int getRangMois() {
		return Integer.parseInt(naissance.substring(3, 5));
	}

	public String getMois() {
		String[] nomMois = {
			"janvier", "fevrier", "mars", "avril", "mai", "juin",
			"juillet", "aout", "septembre", "octobre", "novembre", "decembre"
		};
		return nomMois[getRangMois() - 1];
	}

	public int getCafe() {
		return nbCafe;
	}

	// =================== Mutateur ===================
	public void setCafe(int pNbCafe) {
		nbCafe = pNbCafe;
	}
	
	
	// =================== Affichage ===================
	// Affichage en ligne
    public void afficherLigne(int indice) {
        String texteCafe;
        if (nbCafe == 1 && naissance.equals("03/02/1990")) {
            texteCafe = "1 tasse (par défaut)";
        } else if (nbCafe == 1) {
            texteCafe = "1 tasse";
        } else {
            texteCafe = nbCafe + " tasses";
        }

        System.out.printf("%d\t%s\t%s\n", indice, naissance, texteCafe);
    }

	// =================== Affichage ===================
	public void afficher(String en_tete) {
		System.out.printf("%s:\n", en_tete);
		System.out.printf("Naissance : %d %s %d\n", getJour(), getMois(), getAnnee());
		System.out.printf("Cafe  : %d tasse(s) par jour\n\n", nbCafe);
	}
}




// ========================== Classe principale ===========================

//Classe TestPersonne : public
public class TestPersonne {
	
	
	public static void main(String[] args) {

		// ======= Partie 1 : Données initiales (pers1 à pers3) =======
		// Instanciation des objets (naissance, nbCafe)
		// println ajoute un saut de ligne à la fin, tandis que printf non
		System.out.println("=== DONNÉES : instanciation de pers1 à pers3 ===");
		Personne pers1 = new Personne("15/07/1980", 3);
		Personne pers2 = new Personne("23/04/1975");	// café par défaut = 1
		Personne pers3 = new Personne("09/11/1982", 5);
		// Appel d'une méthode : afficher()
		pers2.afficher("Informations de la deuxième personne");


		// Modification : Pers2.setCafe(pers1.getCafe() + pers3.getCafe()-2);
		pers2.setCafe(pers1.getCafe() + pers3.getCafe() - 2);
		System.out.println("=== DONNÉES : Après modification du café de pers2 ===");
		// Appel d'une méthode : afficher()
		pers2.afficher("Nouvelle valeur café pour pers2");

		// ======= Partie 2 : Tableau de 5 personnes =======
		// Instanciation des objets dans un tableau (naissance, nbCafe)
		System.out.println("=== Initialisation du tableau de 5 personnes ===");
		Personne[] pers = new Personne[5];
		pers[0] = new Personne("28/02/2004", 3);
		pers[1] = new Personne("03/02/1990"); // 1 tasse par défaut
		pers[2] = new Personne("11/06/2004", 4);
		pers[3] = new Personne("19/02/2004", 0);
		pers[4] = new Personne("06/08/1992", 5);
		
		
		// =================== Affichage ===================
		// Affichage avant modification
		// 1.	Afficher le contenu du tableau pers au début.
		
		System.out.println("=== DONNÉES : Contenu du tableau AVANT modification ===");
		System.out.println("Indice\tNaissance\tCafe");
		System.out.println("--------------------------------------------------------");
		for (int i = 0; i < pers.length; i++) {
			pers[i].afficherLigne(i);
		}

		

		// Trouver la personne qui consomme le plus de café
		// 2.	Déterminer et afficher, les informations de la personne qui consomme le plus de café.
		// =================== Accesseurs ===================
		int maxIndex = 0;
		for (int i = 1; i < pers.length; i++) {
			if (pers[i].getCafe() > pers[maxIndex].getCafe()) {
				maxIndex = i;
			}
		}
		System.out.println("=== Personne qui consomme le plus de café ===");
		// Appel d'une méthode : afficher()
		pers[maxIndex].afficher("Gros buveur de café");
		

		// Réduction de 1 tasse pour ceux qui prennent au moins 2 cafés
		// 3.	Réduire de 1 tasse, pour les personnes qui consomment au moins 2 tasses de café.
		// =================== Accesseurs et Mutateurs ===================
		for (int i = 0; i < pers.length; i++) {
			if (pers[i].getCafe() >= 2) {
				pers[i].setCafe(pers[i].getCafe() - 1);
			}
		}

		
		// =================== Affichage ===================
		// Affichage après modification
		// 4.   Réafficher le tableau dans la console, après les modifications précédentes.   
        System.out.println("=== DONNÉES : Contenu du tableau APRÈS modification ===");
        System.out.println("Indice\tNaissance\tCafe");
        System.out.println("--------------------------------------------------------");
        // Appel d'une méthode dans une boucle : afficherLigne()
        for (int i = 0; i < pers.length; i++) {
            pers[i].afficherLigne(i);
        }

		// Compter les personnes nées en 2004
        // 5.   Compter et afficher, le nombre de personnes qui sont nées durant l’année 2004.
		int compteur2004 = 0;
		for (int i = 0; i < pers.length; i++) {
			// =================== Accesseurs ===================
			if (pers[i].getAnnee() == 2004) {
				compteur2004++;
			}
		}
		System.out.printf("Nombre de personnes nées en 2004 : %d\n", compteur2004);
	}
}

