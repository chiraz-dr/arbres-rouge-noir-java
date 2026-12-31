import java.util.AbstractCollection;
import java.util.Collection;
import java.util.Comparator;
import java.util.Iterator;
import java.util.NoSuchElementException;

/**
 * Collection basée sur les arbres rouge-noir (ARN). C'est un ABR ou chaque
 * noeud a une couleur, et on répare l'arbre apres chaque ajout et suppression
 * pour qu'il reste équilibré. Les éléments sont rangés avec l'ordre naturel ou
 * avec un Comparator.
 *
 * @param <E> le type des clés
 */

public class ARN<E> extends AbstractCollection<E> {

// 1- Les deux couleurs R/N 

	private static final boolean R = true;
	private static final boolean N = false;

// 2- Le noeud

	private class Noeud {
		E cle;
		Noeud gauche;
		Noeud droit;
		Noeud pere;
		boolean couleur;

		// un nouveau noeud est rouge et ses fils sont la sentinelle
		Noeud(E cle) {
			this.cle = cle;
			gauche = sentinelle;
			droit = sentinelle;
			pere = sentinelle;
			couleur = R;
		}

		// constructeur juste pour la sentinelle : noire et sans clé
		Noeud() {
			cle = null;
			gauche = this;
			droit = this;
			pere = this;
			couleur = N;
		}

// 3- Le minimum et le suivant 

		// on descend toujours a gauche pour trouver le plus petit
		Noeud minimum() {
			Noeud x = this;
			while (x.gauche != sentinelle)
				x = x.gauche;
			return x;
		}

		// le noeud qui a la clé juste apres, ou la sentinelle si c'est le plus grand
		Noeud suivant() {
			// s'il y a un sous-arbre droit, c'est son minimum
			if (droit != sentinelle)
				return droit.minimum();
			// sinon on remonte tant qu'on est fils droit
			Noeud x = this;
			Noeud y = pere;
			while (y != sentinelle && x == y.droit) {
				x = y;
				y = y.pere;
			}
			return y;
		}
	}

// 4- La sentinelle et les attributs 

	// la sentinelle doit etre créée avant tous les autres noeuds
	// car ils pointent tous dessus, donc on la déclare en premier
	private final Noeud sentinelle = new Noeud();
	private Noeud racine;
	private int taille;
	private Comparator<? super E> cmp;

// 5- Constructeurs

	// arbre vide avec l'ordre naturel (cmp == null)
	public ARN() {
		this((Comparator<? super E>) null);
	}

	// arbre vide avec un comparateur
	public ARN(Comparator<? super E> cmp) {
		this.cmp = cmp;
		racine = sentinelle; // arbre vide = la racine c'est la sentinelle
		taille = 0;
	}

	// copie d'une collection, avec l'ordre naturel
	public ARN(Collection<? extends E> c) {
		this();
		addAll(c);
	}

	@Override
	public Iterator<E> iterator() {
		return new ARNIterator();
	}

	@Override
	public int size() {
		return taille;
	}

	// compare deux clés : avec cmp s'il y en a un, sinon avec compareTo
	@SuppressWarnings("unchecked")
	private int comparer(Object a, E b) {
		if (cmp != null)
			return cmp.compare((E) a, b);
		return ((Comparable<? super E>) a).compareTo(b);
	}

// 6- Les Rotations

// rotationGauche(x) : y (le fils droit de x) monte a la place de x

	private void rotationGauche(Noeud x) {
		Noeud y = x.droit;
		// b devient le fils droit de x
		x.droit = y.gauche;
		if (y.gauche != sentinelle)
			y.gauche.pere = x;
		// y prend la place de x sous son pere
		y.pere = x.pere;
		if (x.pere == sentinelle)
			racine = y; // x était la racine
		else if (x == x.pere.gauche)
			x.pere.gauche = y;
		else
			x.pere.droit = y;
		// x devient le fils gauche de y
		y.gauche = x;
		x.pere = y;
	}

// rotationDroite(y) : c'est le miroir, x (le fils gauche de y) monte
	private void rotationDroite(Noeud y) {
		Noeud x = y.gauche;
		// b devient le fils gauche de y
		y.gauche = x.droit;
		if (x.droit != sentinelle)
			x.droit.pere = y;
		// x prend la place de y sous son pere
		x.pere = y.pere;
		if (y.pere == sentinelle)
			racine = x; // y était la racine
		else if (y == y.pere.droit)
			y.pere.droit = x;
		else
			y.pere.gauche = x;
		// y devient le fils droit de x
		x.droit = y;
		y.pere = x;
	}

// 7- L'ajout 

// ajout comme dans un ABR, puis on colorie z en rouge et on répare
	@Override
	public boolean add(E e) {
		Noeud z = new Noeud(e);
		Noeud y = sentinelle;
		Noeud x = racine;
		while (x != sentinelle) {
			y = x;
			x = comparer(z.cle, x.cle) < 0 ? x.gauche : x.droit;
		}
		z.pere = y;
		if (y == sentinelle) { // arbre vide
			racine = z;
		} else {
			if (comparer(z.cle, y.cle) < 0)
				y.gauche = z;
			else
				y.droit = z;
		}
		z.gauche = sentinelle;
		z.droit = sentinelle;
		z.couleur = R;
		taille++;
		ajouterCorrection(z);
		return true;
	}

// 8- AjouterCorrection

	// on répare tant que z et son pere sont rouges tous les deux (propriété 4)
	private void ajouterCorrection(Noeud z) {
		while (z.pere.couleur == R) {
			if (z.pere == z.pere.pere.gauche) {
				Noeud y = z.pere.pere.droit; // l'oncle de z
				if (y.couleur == R) {
					// cas 1 : l'oncle est rouge, on recolorie et on remonte
					z.pere.couleur = N;
					y.couleur = N;
					z.pere.pere.couleur = R;
					z = z.pere.pere;
				} else {
					if (z == z.pere.droit) {
						// cas 2 : oncle noir et z fils droit, on se ramene au cas 3
						z = z.pere;
						rotationGauche(z);
					}
					// cas 3 : oncle noir et z fils gauche, on recolorie et on tourne
					z.pere.couleur = N;
					z.pere.pere.couleur = R;
					rotationDroite(z.pere.pere);
				}
			} else {
				// pareil en miroir (gauche <-> droite)
				Noeud y = z.pere.pere.gauche; // l'oncle de z
				if (y.couleur == R) {
					// cas 1'
					z.pere.couleur = N;
					y.couleur = N;
					z.pere.pere.couleur = R;
					z = z.pere.pere;
				} else {
					if (z == z.pere.gauche) {
						// cas 2'
						z = z.pere;
						rotationDroite(z);
					}
					// cas 3'
					z.pere.couleur = N;
					z.pere.pere.couleur = R;
					rotationGauche(z.pere.pere);
				}
			}
		}
		// la racine peut etre devenue rouge, on la remet en noir (propriété 2)
		racine.couleur = N;
	}

// 9- Recherche

// on descend comme dans un ABR, renvoie null si la clé n'y est pas
	private Noeud rechercher(Object o) {
		Noeud x = racine;
		while (x != sentinelle && comparer(o, x.cle) != 0) {
			x = comparer(o, x.cle) < 0 ? x.gauche : x.droit;
		}
		if (x == sentinelle)
			return null;
		return x;
	}

	@Override
	public boolean contains(Object o) {
		return rechercher(o) != null;
	}
// 10- remove et supprimer 

	// Suppression

	@Override
	public boolean remove(Object o) {
		Noeud z = rechercher(o);
		if (z == null)
			return false;
		supprimer(z);
		return true;
	}

	// suppression comme dans un ABR, puis on répare si le noeud enlevé était noir
	// renvoie le noeud qui a la clé suivante (pour l'iterateur)

	private Noeud supprimer(Noeud z) {

		Noeud y; // le noeud qu'on détache vraiment
		Noeud suivant; // le noeud qui aura la clé suivante a la fin

		if (z.gauche == sentinelle || z.droit == sentinelle) {
			y = z;
			suivant = z.suivant(); // on le calcule avant de toucher aux liens
		} else {
			y = z.suivant();
			suivant = z; // la clé de y va etre copiée dans z
		}

		Noeud x; // le fils de y, ou la sentinelle s'il n'en a pas
		if (y.gauche != sentinelle)
			x = y.gauche;
		else
			x = y.droit;

		// pas de if ici : meme si x est la sentinelle on change son pere
		// comme ça la correction peut remonter depuis x
		x.pere = y.pere;

		if (y.pere == sentinelle) { // on enleve la racine
			racine = x;
		} else {
			if (y == y.pere.gauche)
				y.pere.gauche = x;
			else
				y.pere.droit = x;
		}

		if (y != z)
			z.cle = y.cle;

		// si y était rouge rien n'est cassé, sinon il manque un noir
		if (y.couleur == N)
			supprimerCorrection(x);

		taille--;
		return suivant;
	}

// 11- supprimerCorrection

	// x a un noir en trop (double noir), on le fait remonter jusqu'a pouvoir
	// l'enlever
	private void supprimerCorrection(Noeud x) {
		while (x != racine && x.couleur == N) {
			if (x == x.pere.gauche) {
				Noeud w = x.pere.droit; // le frere de x
				if (w.couleur == R) {
					// cas 1 : le frere est rouge, on se ramene a un frere noir
					w.couleur = N;
					x.pere.couleur = R;
					rotationGauche(x.pere);
					w = x.pere.droit;
				}
				if (w.gauche.couleur == N && w.droit.couleur == N) {
					// cas 2 : les deux fils de w sont noirs, on remonte le noir
					w.couleur = R;
					x = x.pere;
				} else {
					if (w.droit.couleur == N) {
						// cas 3 : fils gauche rouge, fils droit noir, on se ramene au cas 4
						w.gauche.couleur = N;
						w.couleur = R;
						rotationDroite(w);
						w = x.pere.droit;
					}
					// cas 4 : fils droit de w rouge, on recolorie, on tourne et c'est fini
					w.couleur = x.pere.couleur;
					x.pere.couleur = N;
					w.droit.couleur = N;
					rotationGauche(x.pere);
					x = racine;
				}
			} else {
				// pareil en miroir (gauche <-> droite)
				Noeud w = x.pere.gauche;
				if (w.couleur == R) {
					// cas 1'
					w.couleur = N;
					x.pere.couleur = R;
					rotationDroite(x.pere);
					w = x.pere.gauche;
				}
				if (w.droit.couleur == N && w.gauche.couleur == N) {
					// cas 2'
					w.couleur = R;
					x = x.pere;
				} else {
					if (w.gauche.couleur == N) {
						// cas 3'
						w.droit.couleur = N;
						w.couleur = R;
						rotationGauche(w);
						w = x.pere.gauche;
					}
					// cas 4'
					w.couleur = x.pere.couleur;
					x.pere.couleur = N;
					w.gauche.couleur = N;
					rotationDroite(x.pere);
					x = racine;
				}
			}
		}
		// x est rouge ou c'est la racine : on le met en noir
		x.couleur = N;
	}

// 12- clear et iterator 

	// on vide l'arbre d'un coup
	@Override
	public void clear() {
		racine = sentinelle;
		taille = 0;
	}

	// Iterateur

	// parcourt les clés dans l'ordre : on part du minimum et on fait suivant()
	private class ARNIterator implements Iterator<E> {
		private Noeud prochain = (racine == sentinelle) ? sentinelle : racine.minimum();
		private Noeud dernier = null; // celui renvoyé par le dernier next()

		public boolean hasNext() {
			return prochain != sentinelle;
		}

		public E next() {
			if (prochain == sentinelle)
				throw new NoSuchElementException();
			dernier = prochain;
			prochain = prochain.suivant();
			return dernier.cle;
		}

		public void remove() {
			// pas de next() avant, ou remove() deux fois de suite
			if (dernier == null)
				throw new IllegalStateException();
			// si dernier avait 2 fils, la clé suivante est copiée dedans
			// donc on reprend le noeud renvoyé par supprimer
			prochain = supprimer(dernier);
			dernier = null;
		}
	}

// 13- Vérification des propriétés (utilisée par les tests)

// renvoie true si l'arbre respecte bien les 5 propriétés
	boolean estUnARN() {
		if (racine.couleur != N) // propriété 2
			return false;
		if (sentinelle.couleur != N) // propriété 3
			return false;
		return hauteurNoire(racine) != -1 && compter(racine) == taille;
	}

// renvoie la hauteur noire de x, ou -1 si une propriété est cassée en dessous
	private int hauteurNoire(Noeud x) {
		if (x == sentinelle)
			return 0;
		// propriété 4 : un noeud rouge a ses deux fils noirs
		if (x.couleur == R && (x.gauche.couleur == R || x.droit.couleur == R))
			return -1;
		// propriété d'ABR et liens pere/fils
		if (x.gauche != sentinelle && (x.gauche.pere != x || comparer(x.gauche.cle, x.cle) > 0))
			return -1;
		if (x.droit != sentinelle && (x.droit.pere != x || comparer(x.droit.cle, x.cle) < 0))
			return -1;
		int g = hauteurNoire(x.gauche);
		int d = hauteurNoire(x.droit);
		if (g == -1 || d == -1)
			return -1;
		// on compte aussi le fils lui-meme s'il est noir
		if (x.gauche.couleur == N)
			g++;
		if (x.droit.couleur == N)
			d++;
		// propriété 5 : meme nombre de noirs a gauche et a droite
		if (g != d)
			return -1;
		return g;
	}

// nombre de noeuds (pour vérifier que taille est juste)
	private int compter(Noeud x) {
		if (x == sentinelle)
			return 0;
		return 1 + compter(x.gauche) + compter(x.droit);
	}

// hauteur de l'arbre (pour vérifier h <= 2 log2(n+1))
	int hauteur() {
		return hauteur(racine);
	}

	private int hauteur(Noeud x) {
		if (x == sentinelle)
			return -1;
		return 1 + Math.max(hauteur(x.gauche), hauteur(x.droit));
	}

// 14- L'affichage 	

// Affichage (repris de l'ABR, avec la couleur : 13R = rouge, 29N = noir)

	@Override
	public String toString() {
		StringBuffer buf = new StringBuffer();
		toString(racine, buf, "", maxStrLen(racine));
		return buf.toString();
	}

	private String etiquette(Noeud x) {
		return x.cle.toString() + (x.couleur == R ? "R" : "N");
	}

	private void toString(Noeud x, StringBuffer buf, String path, int len) {
		if (x == sentinelle)
			return;
		toString(x.droit, buf, path + "D", len);
		for (int i = 0; i < path.length(); i++) {
			for (int j = 0; j < len + 6; j++)
				buf.append(' ');
			char c = ' ';
			if (i == path.length() - 1)
				c = '+';
			else if (path.charAt(i) != path.charAt(i + 1))
				c = '|';
			buf.append(c);
		}
		buf.append("-- " + etiquette(x));
		if (x.gauche != sentinelle || x.droit != sentinelle) {
			buf.append(" --");
			for (int j = etiquette(x).length(); j < len; j++)
				buf.append('-');
			buf.append('|');
		}
		buf.append("\n");
		toString(x.gauche, buf, path + "G", len);
	}

	private int maxStrLen(Noeud x) {
		return x == sentinelle ? 0 : Math.max(etiquette(x).length(), Math.max(maxStrLen(x.gauche), maxStrLen(x.droit)));
	}
}