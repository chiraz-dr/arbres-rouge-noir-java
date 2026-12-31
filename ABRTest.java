import static org.junit.Assert.*;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Random;

import org.junit.Before;
import org.junit.Test;

/**
 * Tests unitaires (JUnit 4) de la classe ABR.
 *
 * L'arbre de test est dans cet ordre 50, 30, 70, 20, 40, 60, 80, 45, 65, 10, 42, 90 
 * Il contient tous les cas utiles : des feuilles (10, 42, 65, 90),
 * des noeuds a un fils (20, 40, 45, 60, 80) et des noeuds a deux fils (50, 30, 70).
 */

public class ABRTest {
	private ABR<Integer> vide;
	private ABR<Integer> arbre;

	private static final Integer[] CLES = { 50, 30, 70, 20, 40, 60, 80, 45, 65, 10, 42, 90 };

	// avant chaque test on refait un arbre vide et l'arbre de test
	// comme ça les tests ne dépendent pas les uns des autres

	@Before
	public void setUp() {
		vide = new ABR<>();
		arbre = new ABR<>();
		for (Integer k : CLES)
			arbre.add(k);
	}

	// met les clés de l'arbre dans une liste, dans l'ordre de l'iterateur
	private static <E> List<E> liste(ABR<E> a) {
		List<E> l = new ArrayList<>();
		for (E e : a)
			l.add(e);
		return l;
	}

	// renvoie les clés données triées (ce qu'on doit obtenir en parcourant l'arbre)
	private static List<Integer> trie(Integer... t) {
		List<Integer> l = new ArrayList<>(Arrays.asList(t));
		Collections.sort(l);
		return l;
	}

// 1- Arbre vide

	// un arbre vide : taille 0, on ne trouve rien, on ne peut rien enlever
	@Test
	public void arbreVide() {
		assertEquals(0, vide.size());
		assertTrue(vide.isEmpty());
		assertFalse(vide.contains(12));
		assertFalse(vide.remove(12));
		assertFalse(vide.iterator().hasNext());
		assertEquals(0, vide.toArray().length);
	}

	// next() sur un arbre vide doit lancer NoSuchElementException
	@Test(expected = NoSuchElementException.class)
	public void nextSurArbreVide() {
		vide.iterator().next();
	}

// 2- Ajout et parcours dans l'ordre

	// le parcours doit donner les clés triées (parcours infixe)
	@Test
	public void ajoutEtOrdre() {
		assertEquals(CLES.length, arbre.size());
		assertFalse(arbre.isEmpty());
		assertEquals(Arrays.asList(10, 20, 30, 40, 42, 45, 50, 60, 65, 70, 80, 90), liste(arbre));
	}

	// un seul élément : il est a la fois le min et le max
	@Test
	public void unSeulElement() {
		vide.add(7);
		assertEquals(1, vide.size());
		assertTrue(vide.contains(7));
		assertEquals(Arrays.asList(7), liste(vide));
	}

	// add renvoie toujours true car on accepte les doublons
	@Test
	public void ajoutRenvoieTrue() {
		assertTrue(vide.add(12));
		assertTrue(vide.add(12));
		assertEquals(2, vide.size());
	}

	// les doublons sont gardés et sortent les uns a coté des autres
	@Test
	public void doublons() {
		ABR<Integer> a = new ABR<>(Arrays.asList(16, 4, 8, 23, 8, 15, 8));
		assertEquals(Arrays.asList(4, 8, 8, 8, 15, 16, 23), liste(a));
		assertTrue(a.remove(8)); // on n'en enleve qu'un
		assertEquals(Arrays.asList(4, 8, 8, 15, 16, 23), liste(a));
	}

	// avec un Comparator qui inverse l'ordre
	@Test
	public void comparateur() {
		ABR<String> a = new ABR<>(Comparator.reverseOrder());
		a.addAll(Arrays.asList("Dupont", "Martin", "Bernard"));
		assertEquals(Arrays.asList("Martin", "Dupont", "Bernard"), liste(a));
		assertTrue(a.contains("Bernard"));
		assertFalse(a.contains("Durand"));
	}

	// avec un Comparator sur la longueur des mots
	@Test
	public void comparateurParLongueur() {
		ABR<String> a = new ABR<>(Comparator.comparingInt(String::length));
		a.addAll(Arrays.asList("ours", "girafe", "rat"));
		assertEquals(Arrays.asList("rat", "ours", "girafe"), liste(a));
		// pour ce comparateur, "lion" (4 lettres) est « égal » a "ours"
		assertTrue(a.contains("lion"));
	}

	// le constructeur par recopie, et la copie ne dépend pas de l'original
	@Test
	public void constructeurParRecopie() {
		ABR<Integer> a = new ABR<>(Arrays.asList(8, 3, 6, 1, 9));
		assertEquals(Arrays.asList(1, 3, 6, 8, 9), liste(a));
		assertEquals(5, a.size());
		ABR<Integer> copie = new ABR<>(arbre);
		copie.remove(50);
		assertTrue(arbre.contains(50));
		assertEquals(CLES.length, arbre.size());
	}

// 3- Recherche

	// toutes les clés de l'arbre sont trouvées, les autres non
	@Test
	public void contains() {
		for (Integer k : CLES)
			assertTrue(arbre.contains(k));
		assertFalse(arbre.contains(5)); // plus petit que le min
		assertFalse(arbre.contains(55)); // entre deux clés
		assertFalse(arbre.contains(100)); // plus grand que le max
	}

	// containsAll vient d'AbstractCollection et utilise notre contains
	@Test
	public void containsAll() {
		assertTrue(arbre.containsAll(Arrays.asList(10, 42, 90)));
		assertFalse(arbre.containsAll(Arrays.asList(10, 42, 91)));
	}

// 4- Suppression (0, 1 ou 2 fils)

	// 65 est une feuille : on l'enleve simplement
	@Test
	public void suppressionFeuille() {
		assertTrue(arbre.remove(65));
		assertFalse(arbre.contains(65));
		assertEquals(CLES.length - 1, arbre.size());
		assertEquals(Arrays.asList(10, 20, 30, 40, 42, 45, 50, 60, 70, 80, 90), liste(arbre));
	}

	// 20 a un seul fils (10) qui prend sa place
	@Test
	public void suppressionUnFilsGauche() {
		assertTrue(arbre.remove(20));
		assertEquals(Arrays.asList(10, 30, 40, 42, 45, 50, 60, 65, 70, 80, 90), liste(arbre));
	}

	// 40 a un seul fils (45, avec 42 en dessous) qui remonte
	@Test
	public void suppressionUnFilsDroit() {
		assertTrue(arbre.remove(40));
		assertEquals(Arrays.asList(10, 20, 30, 42, 45, 50, 60, 65, 70, 80, 90), liste(arbre));
	}

	// 30 a deux fils : son successeur 40 prend sa place (et 40 avait lui-meme un fils)
	@Test
	public void suppressionDeuxFils() {
		assertTrue(arbre.remove(30));
		assertEquals(Arrays.asList(10, 20, 40, 42, 45, 50, 60, 65, 70, 80, 90), liste(arbre));
	}

	// on enleve la racine 50 (deux fils, son successeur est 60)
	@Test
	public void suppressionRacine() {
		assertTrue(arbre.remove(50));
		assertFalse(arbre.contains(50));
		assertEquals(Arrays.asList(10, 20, 30, 40, 42, 45, 60, 65, 70, 80, 90), liste(arbre));
	}

	// enlever une clé qui n'y est pas : remove renvoie false et rien ne change
	@Test
	public void suppressionAbsent() {
		assertFalse(arbre.remove(55));
		assertEquals(CLES.length, arbre.size());
	}

	// on enleve tout, puis on vérifie qu'on peut encore ajouter
	@Test
	public void toutSupprimer() {
		for (Integer k : CLES)
			assertTrue(arbre.remove(k));
		assertTrue(arbre.isEmpty());
		assertFalse(arbre.iterator().hasNext());
		arbre.add(99);
		assertEquals(Arrays.asList(99), liste(arbre));
	}

	// clear vide l'arbre d'un coup
	@Test
	public void clear() {
		arbre.clear();
		assertEquals(0, arbre.size());
		assertFalse(arbre.iterator().hasNext());
		assertFalse(arbre.contains(50));
	}

// 5- Iterateur

	// it.remove() pendant le parcours : on enleve les multiples de 20
	@Test
	public void iterateurRemove() {
		Iterator<Integer> it = arbre.iterator();
		List<Integer> vus = new ArrayList<>();
		while (it.hasNext()) {
			Integer k = it.next();
			vus.add(k);
			if (k % 20 == 0)
				it.remove();
		}
		assertEquals(trie(CLES), vus); // chaque élément vu une seule fois
		assertEquals(Arrays.asList(10, 30, 42, 45, 50, 65, 70, 90), liste(arbre));
	}

	// le piege : quand on enleve un noeud a 2 fils, il ne faut pas sauter le suivant
	@Test
	public void iterateurRemoveNoeudADeuxFils() {
		Iterator<Integer> it = arbre.iterator();
		while (it.next() != 30)
			;
		it.remove(); // 30 a deux fils, la clé 40 est copiée a sa place
		assertEquals(Integer.valueOf(40), it.next()); // 40 ne doit pas etre sauté
		assertEquals(Integer.valueOf(42), it.next());
	}

	// on enleve tous les éléments avec l'iterateur
	@Test
	public void iterateurToutSupprimer() {
		Iterator<Integer> it = arbre.iterator();
		int n = 0;
		while (it.hasNext()) {
			it.next();
			it.remove();
			n++;
		}
		assertEquals(CLES.length, n);
		assertTrue(arbre.isEmpty());
	}

	// remove() sans next() avant : IllegalStateException
	@Test(expected = IllegalStateException.class)
	public void removeAvantNext() {
		arbre.iterator().remove();
	}

	// remove() deux fois de suite : IllegalStateException
	@Test(expected = IllegalStateException.class)
	public void removeDeuxFois() {
		Iterator<Integer> it = arbre.iterator();
		it.next();
		it.remove();
		it.remove();
	}

	// next() apres le dernier élément : NoSuchElementException
	@Test(expected = NoSuchElementException.class)
	public void nextApresLaFin() {
		Iterator<Integer> it = arbre.iterator();
		while (it.hasNext())
			it.next();
		it.next();
	}

// 6- Méthodes héritées d'AbstractCollection

	// removeAll et retainAll utilisent notre iterateur et son remove
	@Test
	public void removeAllRetainAll() {
		assertTrue(arbre.removeAll(Arrays.asList(10, 30, 100)));
		assertFalse(arbre.contains(10));
		assertFalse(arbre.contains(30));
		assertTrue(arbre.retainAll(Arrays.asList(40, 45, 50)));
		assertEquals(Arrays.asList(40, 45, 50), liste(arbre));
		assertFalse(arbre.retainAll(Arrays.asList(40, 45, 50))); // rien ne change
	}

	// toArray donne les clés dans l'ordre
	@Test
	public void toArray() {
		assertArrayEquals(trie(CLES).toArray(), arbre.toArray());
		Integer[] t = arbre.toArray(new Integer[0]);
		assertArrayEquals(trie(CLES).toArray(new Integer[0]), t);
	}

	// l'affichage contient toutes les clés
	@Test
	public void toStringNonVide() {
		String s = arbre.toString();
		for (Integer k : CLES)
			assertTrue(s.contains(k.toString()));
		assertEquals("", vide.toString());
	}

// 7- Test au hasard

	// plein d'opérations au hasard, faites en meme temps sur l'arbre et sur une ArrayList
	// a la fin les deux doivent contenir les memes clés
	
	@Test
	public void aleatoireContreReference() {
		Random rnd = new Random(7);
		ABR<Integer> a = new ABR<>();
		List<Integer> ref = new ArrayList<>();
		for (int i = 0; i < 20000; i++) {
			int k = rnd.nextInt(500);
			int op = rnd.nextInt(10);
			if (op < 5) {
				a.add(k);
				ref.add(k);
			} else if (op < 8) {
				assertEquals(ref.remove(Integer.valueOf(k)), a.remove(k));
			} else if (op < 9) {
				assertEquals(ref.contains(k), a.contains(k));
			} else {
				// on enleve un élément sur trois avec l'iterateur
				Iterator<Integer> it = a.iterator();
				int j = 0;
				while (it.hasNext()) {
					Integer x = it.next();
					if (j++ % 3 == 0) {
						it.remove();
						ref.remove(x);
					}
				}
			}
			assertEquals(ref.size(), a.size());
		}
		Collections.sort(ref);
		assertEquals(ref, liste(a));
	}

// 8- La hauteur

	// le pire cas : 0, 1, 2, ... chaque clé va a droite de la précédente, on a une liste
	@Test
	public void ajoutCroissantDonneUneListe() {
		ABR<Integer> a = new ABR<>();
		for (int i = 0; i < 1000; i++)
			a.add(i);
		assertEquals(999, a.hauteur()); // h = n - 1
	}

	// pareil dans l'ordre décroissant : chaque clé va a gauche
	@Test
	public void ajoutDecroissantDonneUneListe() {
		ABR<Integer> a = new ABR<>();
		for (int i = 999; i >= 0; i--)
			a.add(i);
		assertEquals(999, a.hauteur());
	}

	// arbre de test : le plus long chemin c'est 50 -> 30 -> 40 -> 45 -> 42 (4 aretes)
	@Test
	public void hauteurArbreDeTest() {
		assertEquals(4, arbre.hauteur());
		assertEquals(-1, vide.hauteur());
	}
}
