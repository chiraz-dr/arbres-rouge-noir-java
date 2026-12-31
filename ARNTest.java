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
 * Tests unitaires (JUnit 4) de la classe ARN.
 * D'abord les memes tests que pour l'ABR (de l'extérieur un ARN marche pareil),
 * puis des tests qui vérifient les 5 propriétés rouge-noir.
 * On utilise les memes clés que dans ABRTest : 50, 30, 70, 20, 40, 60, 80, 45, 65, 10, 42, 90.
 */

public class ARNTest {
	private ARN<Integer> vide;
	private ARN<Integer> arbre;

	private static final Integer[] CLES = { 50, 30, 70, 20, 40, 60, 80, 45, 65, 10, 42, 90 };

	// avant chaque test on refait un arbre vide et l'arbre de test
	// (les memes clés que pour l'ABR, mais l'ARN se rééquilibre donc la forme est différente)
	// comme ça les tests ne dépendent pas les uns des autres

	@Before
	public void setUp() {
		vide = new ARN<>();
		arbre = new ARN<>();
		for (Integer k : CLES)
			arbre.add(k);
	}

	// met les clés de l'arbre dans une liste, dans l'ordre de l'iterateur
	private static <E> List<E> liste(ARN<E> a) {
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
		ARN<Integer> a = new ARN<>(Arrays.asList(16, 4, 8, 23, 8, 15, 8));
		assertEquals(Arrays.asList(4, 8, 8, 8, 15, 16, 23), liste(a));
		assertTrue(a.remove(8)); // on n'en enleve qu'un
		assertEquals(Arrays.asList(4, 8, 8, 15, 16, 23), liste(a));
	}

	// avec un Comparator qui inverse l'ordre
	@Test
	public void comparateur() {
		ARN<String> a = new ARN<>(Comparator.reverseOrder());
		a.addAll(Arrays.asList("Dupont", "Martin", "Bernard"));
		assertEquals(Arrays.asList("Martin", "Dupont", "Bernard"), liste(a));
		assertTrue(a.contains("Bernard"));
		assertFalse(a.contains("Durand"));
	}

	// avec un Comparator sur la longueur des mots
	@Test
	public void comparateurParLongueur() {
		ARN<String> a = new ARN<>(Comparator.comparingInt(String::length));
		a.addAll(Arrays.asList("ours", "girafe", "rat"));
		assertEquals(Arrays.asList("rat", "ours", "girafe"), liste(a));
		// pour ce comparateur, "lion" (4 lettres) est « égal » a "ours"
		assertTrue(a.contains("lion"));
	}

	// le constructeur par recopie, et la copie ne dépend pas de l'original
	@Test
	public void constructeurParRecopie() {
		ARN<Integer> a = new ARN<>(Arrays.asList(8, 3, 6, 1, 9));
		assertEquals(Arrays.asList(1, 3, 6, 8, 9), liste(a));
		assertEquals(5, a.size());
		ARN<Integer> copie = new ARN<>(arbre);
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

	//  quand on enleve un noeud qui a 2 fils, il ne faut pas sauter le suivant
	
	@Test
	public void iterateurRemoveNoeudADeuxFils() {
		Iterator<Integer> it = arbre.iterator();
		while (it.next() != 30)
			;
		it.remove();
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
		ARN<Integer> a = new ARN<>();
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

// 8- Tests propres a l'ARN : les 5 propriétés

	// un arbre de 3 noeuds bien rangé : 20 noir en haut, 10 et 30 rouges en dessous
	private static final String TROIS = "         +-- 30R\n-- 20N --|\n         +-- 10R\n";

	// un arbre vide est un ARN
	@Test
	public void videEstUnARN() {
		assertTrue(vide.estUnARN());
	}

	// 30, 20, 10 : 10 est fils gauche de 20, l'oncle est noir -> cas 3 (rotation droite)
	@Test
	public void ajoutCas3() {
		ARN<Integer> a = new ARN<>(Arrays.asList(30, 20, 10));
		assertEquals(TROIS, a.toString());
		assertTrue(a.estUnARN());
	}

	// 10, 20, 30 : sans correction ce serait une liste, ici cas 3' (rotation gauche)
	@Test
	public void ajoutCas3Miroir() {
		ARN<Integer> a = new ARN<>(Arrays.asList(10, 20, 30));
		assertEquals(TROIS, a.toString());
		assertTrue(a.estUnARN());
	}

	// 30, 10, 20 : 20 est fils droit de 10 -> cas 2 puis cas 3
	@Test
	public void ajoutCas2() {
		ARN<Integer> a = new ARN<>(Arrays.asList(30, 10, 20));
		assertEquals(TROIS, a.toString());
		assertTrue(a.estUnARN());
	}

	// 10, 30, 20 : 20 est fils gauche de 30 -> cas 2' puis cas 3'
	@Test
	public void ajoutCas2Miroir() {
		ARN<Integer> a = new ARN<>(Arrays.asList(10, 30, 20));
		assertEquals(TROIS, a.toString());
		assertTrue(a.estUnARN());
	}

	// 20, 10, 30 puis 40 : l'oncle de 40 (le noeud 10) est rouge -> cas 1, on recolorie
	@Test
	public void ajoutCas1() {
		ARN<Integer> a = new ARN<>(Arrays.asList(20, 10, 30, 40));
		String attendu = "                   +-- 40R\n"
				+ "         +-- 30N --|\n"
				+ "-- 20N --|\n"
				+ "         +-- 10N\n";
		assertEquals(attendu, a.toString());
		assertTrue(a.estUnARN());
	}

	// on vérifie les propriétés apres chaque ajout de l'arbre de test
	@Test
	public void proprietesApresChaqueAjout() {
		ARN<Integer> a = new ARN<>();
		for (Integer k : CLES) {
			a.add(k);
			assertTrue("probleme apres l'ajout de " + k, a.estUnARN());
		}
	}

	// avec beaucoup de doublons l'arbre doit rester un ARN
	@Test
	public void proprietesAvecDoublons() {
		ARN<Integer> a = new ARN<>();
		for (int i = 0; i < 300; i++) {
			a.add(i % 5);
			assertTrue(a.estUnARN());
		}
		assertEquals(300, a.size());
	}

	// le pire cas des ABR : ici la hauteur doit rester <= 2 log2(n + 1)
	@Test
	public void ajoutCroissantResteEquilibre() {
		int n = 20000;
		ARN<Integer> a = new ARN<>();
		for (int i = 0; i < n; i++)
			a.add(i);
		assertTrue(a.estUnARN());
		assertTrue(a.hauteur() <= 2 * Math.log(n + 1) / Math.log(2));
	}

	// pareil dans l'ordre décroissant
	@Test
	public void ajoutDecroissantResteEquilibre() {
		int n = 20000;
		ARN<Integer> a = new ARN<>();
		for (int i = n - 1; i >= 0; i--)
			a.add(i);
		assertTrue(a.estUnARN());
		assertTrue(a.hauteur() <= 2 * Math.log(n + 1) / Math.log(2));
	}

	// on ajoute 0..1999 dans le désordre puis on enleve tout dans un autre désordre
	// et on vérifie les propriétés apres chaque suppression
	@Test
	public void proprietesApresChaqueSuppression() {
		List<Integer> cles = new ArrayList<>();
		for (int i = 0; i < 2000; i++)
			cles.add(i);
		Collections.shuffle(cles, new Random(11));
		ARN<Integer> a = new ARN<>(cles);
		Collections.shuffle(cles, new Random(12));
		for (Integer k : cles) {
			assertTrue(a.remove(k));
			assertTrue("probleme apres la suppression de " + k, a.estUnARN());
		}
		assertTrue(a.isEmpty());
	}

	// on enleve toujours le plus petit, puis toujours le plus grand
	@Test
	public void suppressionDansLOrdre() {
		ARN<Integer> a = new ARN<>();
		for (int i = 0; i < 600; i++)
			a.add(i);
		for (int i = 0; i < 300; i++) {
			a.remove(i);
			assertTrue(a.estUnARN());
		}
		for (int i = 599; i >= 300; i--) {
			a.remove(i);
			assertTrue(a.estUnARN());
		}
		assertTrue(a.isEmpty());
	}

	// on enleve a chaque fois l'élément du milieu, qui finit souvent par etre la racine
	@Test
	public void suppressionDuMilieu() {
		ARN<Integer> a = new ARN<>();
		for (int i = 0; i < 150; i++)
			a.add(i);
		while (!a.isEmpty()) {
			Integer[] t = a.toArray(new Integer[0]);
			a.remove(t[t.length / 2]);
			assertTrue(a.estUnARN());
		}
	}

	// it.remove() garde les propriétés, et on ne saute aucun élément
	@Test
	public void iterateurRemoveGardeLesProprietes() {
		ARN<Integer> a = new ARN<>();
		for (int i = 0; i < 400; i++)
			a.add(i);
		Iterator<Integer> it = a.iterator();
		int attendu = 0;
		while (it.hasNext()) {
			Integer k = it.next();
			assertEquals(Integer.valueOf(attendu), k);
			attendu++;
			if (k % 4 != 0) {
				it.remove();
				assertTrue(a.estUnARN());
			}
		}
		assertEquals(100, a.size());
	}

	// opérations au hasard en vérifiant les propriétés a chaque fois
	@Test
	public void aleatoireAvecProprietes() {
		Random rnd = new Random(31);
		ARN<Integer> a = new ARN<>();
		List<Integer> ref = new ArrayList<>();
		for (int i = 0; i < 5000; i++) {
			int k = rnd.nextInt(300);
			if (rnd.nextInt(3) < 2) {
				a.add(k);
				ref.add(k);
			} else {
				assertEquals(ref.remove(Integer.valueOf(k)), a.remove(k));
			}
			assertTrue(a.estUnARN());
			assertEquals(ref.size(), a.size());
		}
		Collections.sort(ref);
		assertEquals(ref, liste(a));
	}
}
