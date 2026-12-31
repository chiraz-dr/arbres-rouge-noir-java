import java.util.AbstractCollection;
import java.util.Collection;
import java.util.Comparator;
import java.util.Iterator;
import java.util.NoSuchElementException;

/**
 * Collection basée sur les arbres binaires de recherche (ABR).
 * A gauche d'un noeud il y a les clés plus petites, a droite les plus grandes.
 * Les éléments sont rangés avec l'ordre naturel ou avec un Comparator.
 *
 * @param <E> le type des clés
 */
public class ABR<E> extends AbstractCollection<E> {

// 1- Le noeud

	private class Noeud {
		E cle;
		Noeud gauche;
		Noeud droit;
		Noeud pere;

		// un nouveau noeud n'est relié a rien, c'est add() qui l'accroche
		Noeud(E cle) {
			this.cle = cle;
			gauche = null;
			droit = null;
			pere = null;
		}

// 2- Le minimum et le suivant

		// on descend toujours a gauche pour trouver le plus petit
		Noeud minimum() {
			Noeud x = this;
			while (x.gauche != null)
				x = x.gauche;
			return x;
		}

		// le noeud qui a la clé juste apres, ou null si c'est le plus grand
		Noeud suivant() {
			// s'il y a un sous-arbre droit, c'est son minimum
			if (droit != null)
				return droit.minimum();
			// sinon on remonte tant qu'on est fils droit
			Noeud x = this;
			Noeud y = pere;
			while (y != null && x == y.droit) {
				x = y;
				y = y.pere;
			}
			return y;
		}
	}

// 3- Les attributs de l'arbre

	private Noeud racine; // null si l'arbre est vide
	private int taille;
	private Comparator<? super E> cmp;

// 4- Constructeurs

	// arbre vide avec l'ordre naturel (cmp == null)
	public ABR() {
		this((Comparator<? super E>) null);
	}

	// arbre vide avec un comparateur
	public ABR(Comparator<? super E> cmp) {
		this.cmp = cmp;
		racine = null; // arbre vide
		taille = 0;
	}

	// copie d'une collection, avec l'ordre naturel
	public ABR(Collection<? extends E> c) {
		this();
		addAll(c);
	}

	@Override
	public Iterator<E> iterator() {
		return new ABRIterator();
	}

	@Override
	public int size() {
		return taille;
	}

// 5- Comparer deux clés

	// compare deux clés : avec cmp s'il y en a un, sinon avec compareTo
	@SuppressWarnings("unchecked")
	private int comparer(Object a, E b) {
		if (cmp != null)
			return cmp.compare((E) a, b);
		return ((Comparable<? super E>) a).compareTo(b);
	}

// 6- L'ajout

	// on descend jusqu'a une place libre et on accroche z la
	@Override
	public boolean add(E e) {
		Noeud z = new Noeud(e);
		Noeud y = null; // le futur pere de z
		Noeud x = racine;
		while (x != null) {
			y = x;
			x = comparer(z.cle, x.cle) < 0 ? x.gauche : x.droit;
		}
		z.pere = y;
		if (y == null) { // arbre vide
			racine = z;
		} else {
			if (comparer(z.cle, y.cle) < 0)
				y.gauche = z;
			else
				y.droit = z;
		}
		taille++;
		return true;
	}

// 7- Recherche

	// on descend : plus petit a gauche, plus grand a droite, null si pas trouvé
	private Noeud rechercher(Object o) {
		Noeud x = racine;
		while (x != null && comparer(o, x.cle) != 0) {
			x = comparer(o, x.cle) < 0 ? x.gauche : x.droit;
		}
		return x;
	}

	// O(h) au lieu de parcourir tout l'arbre comme AbstractCollection
	@Override
	public boolean contains(Object o) {
		return rechercher(o) != null;
	}

// 8- remove et supprimer

	@Override
	public boolean remove(Object o) {
		Noeud z = rechercher(o);
		if (z == null)
			return false;
		supprimer(z);
		return true;
	}

	// 3 cas : z a 0, 1 ou 2 fils
	// renvoie le noeud qui a la clé suivante (pour l'iterateur)
	private Noeud supprimer(Noeud z) {
		Noeud y; // le noeud qu'on détache vraiment
		Noeud suivant; // le noeud qui aura la clé suivante a la fin

		if (z.gauche == null || z.droit == null) {
			y = z; // 0 ou 1 fils : on détache z directement
			suivant = z.suivant(); // on le calcule avant de toucher aux liens
		} else {
			y = z.suivant(); // 2 fils : on détache son successeur a la place
			suivant = z; // la clé de y va etre copiée dans z
		}

		Noeud x; // le fils de y, ou null s'il n'en a pas
		if (y.gauche != null)
			x = y.gauche;
		else
			x = y.droit;

		// x prend la place de y
		if (x != null)
			x.pere = y.pere;

		if (y.pere == null) { // on enleve la racine
			racine = x;
		} else {
			if (y == y.pere.gauche)
				y.pere.gauche = x;
			else
				y.pere.droit = x;
		}

		if (y != z)
			z.cle = y.cle;

		taille--;
		return suivant;
	}

// 9- clear et iterateur

	// on vide l'arbre d'un coup, le GC récupere les noeuds
	@Override
	public void clear() {
		racine = null;
		taille = 0;
	}

	// parcourt les clés dans l'ordre : on part du minimum et on fait suivant()
	private class ABRIterator implements Iterator<E> {
		private Noeud prochain = (racine == null) ? null : racine.minimum();
		private Noeud dernier = null; // celui renvoyé par le dernier next()

		public boolean hasNext() {
			return prochain != null;
		}

		public E next() {
			if (prochain == null)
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

// 10- La hauteur

	// hauteur de l'arbre (pour comparer avec l'ARN dans l'étude)
	// pas récursive, sinon ça plante sur un ABR dégénéré de grande taille
	int hauteur() {
		int h = -1;
		java.util.ArrayDeque<Noeud> niveau = new java.util.ArrayDeque<>();
		if (racine != null)
			niveau.add(racine);
		while (!niveau.isEmpty()) {
			h++;
			int nb = niveau.size();
			for (int i = 0; i < nb; i++) {
				Noeud x = niveau.poll();
				if (x.gauche != null)
					niveau.add(x.gauche);
				if (x.droit != null)
					niveau.add(x.droit);
			}
		}
		return h;
	}

// 11- L'affichage 

	@Override
	public String toString() {
		StringBuffer buf = new StringBuffer();
		toString(racine, buf, "", maxStrLen(racine));
		return buf.toString();
	}

	private void toString(Noeud x, StringBuffer buf, String path, int len) {
		if (x == null)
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
		buf.append("-- " + x.cle.toString());
		if (x.gauche != null || x.droit != null) {
			buf.append(" --");
			for (int j = x.cle.toString().length(); j < len; j++)
				buf.append('-');
			buf.append('|');
		}
		buf.append("\n");
		toString(x.gauche, buf, path + "G", len);
	}

	private int maxStrLen(Noeud x) {
		return x == null ? 0 : Math.max(x.cle.toString().length(),
				Math.max(maxStrLen(x.gauche), maxStrLen(x.droit)));
	}
}
