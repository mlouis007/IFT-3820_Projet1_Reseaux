/* Fichier employeTableaux.java
   Auteur : Michecarde Louis
   Cours   : IFT 1810 section A
   Trimestre : H25
   But du programme : Les fonctions en langage JAVA
   But du cours : Instructions d affichage et de lecture, affectation et operateurs, la selection avec if et switch, boucle de repetition, etc. 
   Derniere mise a jour : 07 04 2025           
*/


/* Processus de convertion C to JAVA
 
Copier coller le code C dans le fichier Java.

Automatiser la Remplacement avec "Find & Replace"

Créer une classe

    Appuyer sur Ctrl + F pour ouvrir "Find & Replace".

    Rechercher les termes C :

        printf → Remplacer par System.out.printf ou System.out.println

        int nom[] → Remplacer par int[] nom

        sizeof(...) / sizeof(int) → Remplacer par nom.length

Cliquer sur "Replace All".
 
 */

// ========================== Classe PERSONNALISÉE ===========================
// Déclaration d'une classe PUBLIC
public class employeTableaux {

	
	/* ========================== Méthode() ===========================
	 	static — Appartient à la classe, pas à un objet
	 	Méthode partagée par toutes les instances de la classe.
	 	afficher les caractéristiques 
		(attributs) (valeur) de chaque instance (variable) de la classe.
	*/
	
	
	// ============= MÉTHODE PERSONNALISÉE ()  - Affiche les éléments de (main) =============
    public static void afficherTableaux(char[] poste, int[] nbCafe, int[] age, int nbPers) {
    	System.out.println("\n");
    	System.out.println("indice	age	nbCafé	poste");
        for (int i = 0; i < nbPers; i++) {
            System.out.printf("  %d)	 %d	  %d	", i, age[i], nbCafe[i]);
            switch (poste[i]) { // Utilisation de switch au lieu de if
                case 'A':
                    System.out.println("Analyste");
                    break;
                case 'P':
                    System.out.println("Programmeur");
                    break;
                case 'O':
                    System.out.println("Operateur");
                    break;
                case 'S':
                    System.out.println("Secrétaire");
                    break;
                default:
                    System.out.println("Inconnu");
            }
        }
    }
    

    // ================= Méthode principale (main) - INITIALISATION =================
    public static void main(String[] args) {
    	// Declarations et initialisations des tableaux 
        char[] poste = {'P', 'P', 'O', 'A', 'P', 'A', 'P', 'P'};
        int[] nbCafe = {2, 5, 1, 4, 4, 3, 6, 2};
        int[] age = {24, 50, 31, 63, 42, 55, 20, 67};
        int nbPers = age.length; // Utilisation de variable.lenght au lieu de la formule sizeof
        						// Ne s'affichera JAMAIS car ce n'est pas un tableau []

        // Affichage avant tri
        afficherTableaux(poste, nbCafe, age, nbPers);

        // Initialisation des variables pour les calculs
        int nb45plus = 0;
        int nb2CafePlus = 0;
        int conMinCafe = nbCafe[0];
        int ageMin = age[0];

        for (int i = 0; i < nbPers; i++) {
            if (age[i] >= 45) {
                nb45plus++;
            }
            if (nbCafe[i] >= 2) {
                nb2CafePlus++;
            }
            if (nbCafe[i] < conMinCafe) {
                conMinCafe = nbCafe[i];
            }
            if (age[i] < ageMin) {
                ageMin = age[i];
            }
        }

        // Tri par selection selon l'age pour la cohérence des données 
        for (int i = 0; i < nbPers - 1; i++) {
        	// Vérification de la valeur de chaque indice selon son positionnement.
            for (int j = i + 1; j < nbPers; j++) {
                if (age[i] > age[j]) {
                    // Échange des valeurs
                    int tempAge = age[i];
                    age[i] = age[j];
                    age[j] = tempAge;

                    int tempCafe = nbCafe[i];
                    nbCafe[i] = nbCafe[j];
                    nbCafe[j] = tempCafe;

                    char tempPoste = poste[i];
                    poste[i] = poste[j];
                    poste[j] = tempPoste;
                }
            }
        }

        // ---------------Appel de la méthode-------------
        // Affichage après tri
        afficherTableaux(poste, nbCafe, age, nbPers);

        // Résultats
        System.out.println("\nNombre d'employés ayant 45 ans ou plus: " + nb45plus);
        System.out.println("Nombre d'employés consommant 2 tasses ou plus de café: " + nb2CafePlus);
        System.out.println("Consommation minimale de café de tous les employés: " + conMinCafe);
        System.out.println("Âge minimal de tous les employés: " + ageMin);
    }
}


/* EXECUTION 
  
 indice	age	nbCafe	poste
  0)	 24	  2	Programmeur
  1)	 50	  5	Programmeur
  2)	 31	  1	Operateur
  3)	 63	  4	Analyste
  4)	 42	  4	Programmeur
  5)	 55	  3	Analyste
  6)	 20	  6	Programmeur
  7)	 67	  2	Programmeur

indice	age	nbCafe	poste
  0)	 20	  6	Programmeur
  1)	 24	  2	Programmeur
  2)	 31	  1	Operateur
  3)	 42	  4	Programmeur
  4)	 50	  5	Programmeur
  5)	 55	  3	Analyste
  6)	 63	  4	Analyste
  7)	 67	  2	Programmeur

Nombre d'employés ayant 45 ans ou plus: 4
Nombre d'employés consommant 2 tasses ou plus de café: 7
Consommation minimale de café de tous les employés: 1
Âge minimal de tous les employés: 20
  
*/
