import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Random;

/**
 * Etude expérimentale : on compare les ABR et les ARN.
 * Pour chaque taille n, on construit un ABR et un ARN avec les clés 0..n-1,
 * une fois dans le désordre (cas moyen) et une fois dans l'ordre (pire cas des ABR).
 * On mesure le temps de construction, puis le temps de recherche des clés 0..2n-1.
 * Les résultats sont affichés dans le terminal (en secondes), comme dans MaxSubSum.
 * Pour les garder dans un fichier : java Mesures > resultats.txt
 */

public class Mesures {

	// les tailles qu'on teste
	static final int[] TAILLES = { 1000, 2000, 5000, 10000, 20000, 50000, 100000, 200000, 500000, 1000000 };

	// au dela, l'ABR avec les clés dans l'ordre est trop lent (en n^2), on ne le mesure pas
	static final int MAX_ABR_CROISSANT = 50000;

	// les clés 0, 1, ..., n-1 dans l'ordre
	static List<Integer> clesCroissantes(int n) {
		List<Integer> cles = new ArrayList<>();
		for (int i = 0; i < n; i++)
			cles.add(i);
		return cles;
	}

	// les clés 0, 1, ..., n-1 mélangées
	static List<Integer> clesMelangees(int n, Random rnd) {
		List<Integer> cles = clesCroissantes(n);
		Collections.shuffle(cles, rnd);
		return cles;
	}

	// ajoute les clés une par une dans l'arbre et renvoie le temps en secondes
	static double construire(Collection<Integer> arbre, List<Integer> cles) {
		long debut = System.nanoTime();
		for (Integer k : cles)
			arbre.add(k);
		long fin = System.nanoTime();
		return (fin - debut) / 1e9;
	}

	// cherche les clés 0..2n-1 (n sont dans l'arbre, n n'y sont pas) et renvoie le temps en secondes
	static double rechercher(Collection<Integer> arbre, int n) {
		int trouvees = 0;
		long debut = System.nanoTime();
		for (int k = 0; k < 2 * n; k++) {
			if (arbre.contains(k))
				trouvees++;
		}
		long fin = System.nanoTime();
		// petite vérification : on doit trouver exactement n clés
		if (trouvees != n)
			throw new RuntimeException("erreur : " + trouvees + " clés trouvées au lieu de " + n);
		return (fin - debut) / 1e9;
	}

	// fait toutes les mesures pour un ordre des clés et affiche un tableau
	static void mesurer(boolean melange) {
		Random rnd = new Random(42); // toujours le meme mélange, pour pouvoir refaire les mesures

		// les lignes qui commencent par # sont ignorées par gnuplot
		System.out.println(melange ? "# Cles dans le desordre" : "# Cles dans l'ordre");
		System.out.println("#           n  ABR_constr   ABR_rech  ARN_constr   ARN_rech   (secondes)");

		for (int n : TAILLES) {
			List<Integer> cles = melange ? clesMelangees(n, rnd) : clesCroissantes(n);

			// ABR (sauf dans l'ordre quand n est trop grand)
			double abrConstr = Double.NaN;
			double abrRech = Double.NaN;
			if (melange || n <= MAX_ABR_CROISSANT) {
				ABR<Integer> abr = new ABR<>();
				abrConstr = construire(abr, cles);
				abrRech = rechercher(abr, n);
			}

			// ARN
			ARN<Integer> arn = new ARN<>();
			double arnConstr = construire(arn, cles);
			double arnRech = rechercher(arn, n);

			// NaN = pas mesuré, gnuplot l'ignore
			// Locale.ROOT pour avoir un point (0.25) et pas (0,25)

			System.out.printf(Locale.ROOT, "%14d%12.6f%11.6f%12.6f%11.6f%n", n, abrConstr, abrRech, arnConstr, arnRech);
		}
	}

	public static void main(String[] args) {
		// échauffement : la JVM compile le code pendant les premieres exécutions (JIT),
		// donc on fait tourner un peu avant de mesurer pour ne pas fausser les petits n
		for (int i = 0; i < 5; i++) {
			List<Integer> cles = clesMelangees(100000, new Random(i));
			construire(new ABR<>(), cles);
			construire(new ARN<>(), cles);
		}

		mesurer(true);
		// deux lignes vides : pour gnuplot ça sépare les deux tableaux (index 0 et index 1)
		System.out.println();
		System.out.println();
		mesurer(false);
	}
}
