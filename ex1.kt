package devoir1

open class Personne(
    val nom: String,
    val prenom: String,
    val email: String
) {
    fun afficherInfos() {
        println("Nom: $nom, Prénom: $prenom, Email: $email")
    }
}

class Livre(
    val titre: String,
    val auteur: String,
    val isbn: String,
    var nombreExemplaires: Int
) {
    fun afficherDetails() {
        println("Titre: $titre, Auteur: $auteur, ISBN: $isbn, Exemplaires disponibles: $nombreExemplaires")
    }

    fun disponiblePourEmprunt(): Boolean {
        return nombreExemplaires > 0
    }

    fun mettreAJourStock(nouveauStock: Int) {
        nombreExemplaires = nouveauStock
    }
}

class Emprunt(
    val utilisateur: Utilisateur,
    val livre: Livre,
    val dateEmprunt: String,
    var dateRetour: String? = null
) {
    fun afficherDetails() {
        println("Utilisateur: ${utilisateur.nom} ${utilisateur.prenom}, Livre: ${livre.titre}, Date d'emprunt: $dateEmprunt, Date de retour: ${dateRetour ?: "Non retourné"}")
    }

    fun retournerLivre(dateRetour: String) {
        this.dateRetour = dateRetour
        livre.mettreAJourStock(livre.nombreExemplaires + 1)
        println("Le livre '${livre.titre}' a été retourné par ${utilisateur.nom} le $dateRetour")
    }
}

class Utilisateur(
    nom: String,
    prenom: String,
    email: String,
    val idUtilisateur: Int
) : Personne(nom, prenom, email) {
    val emprunts: MutableList<Emprunt> = mutableListOf()

    fun emprunterLivre(livre: Livre, dateEmprunt: String) {
        if (!livre.disponiblePourEmprunt()) {
            println("Le livre '${livre.titre}' n'est pas disponible pour l'emprunt.")
            return
        }
        val emprunt = Emprunt(this, livre, dateEmprunt)
        emprunts.add(emprunt)
        livre.mettreAJourStock(livre.nombreExemplaires - 1)
        println("${nom} a emprunté le livre '${livre.titre}' le $dateEmprunt")
    }

    fun afficherEmprunts() {
        if (emprunts.isEmpty()) {
            println("$nom n'a aucun emprunt.")
            return
        }
        println("Emprunts de $nom :")
        emprunts.forEach { it.afficherDetails() }
    }
}

abstract class GestionBibliotheque {
    val utilisateurs: MutableList<Utilisateur> = mutableListOf()
    val livres: MutableList<Livre> = mutableListOf()
    abstract fun ajouterUtilisateur(utilisateur: Utilisateur)
    abstract fun ajouterLivre(livre: Livre)
    abstract fun afficherTousLesLivres()
}

class Bibliotheque : GestionBibliotheque() {
    override fun ajouterUtilisateur(utilisateur: Utilisateur) {
        utilisateurs.add(utilisateur)
        println("Utilisateur '${utilisateur.nom} ${utilisateur.prenom}' ajouté à la bibliothèque.")
    }

    override fun ajouterLivre(livre: Livre) {
        livres.add(livre)
        println("Livre '${livre.titre}' ajouté à la bibliothèque.")
    }

    override fun afficherTousLesLivres() {
        println("Liste des livres de la bibliothèque :")
        livres.forEach { it.afficherDetails() }
    }

    fun rechercherLivreParTitre(titre: String): Livre? {
        return livres.find { it.titre.equals(titre, ignoreCase = true) }
    }
}

fun main() {
    val biblio = Bibliotheque()

    val livre1 = Livre("Kotlin pour les débutants", "Nizar Ettaheri", "123456", 3)
    val livre2 = Livre("Android Avancé", "Amal Tamesna", "654321", 2)

    biblio.ajouterLivre(livre1)
    biblio.ajouterLivre(livre2)

    val user1 = Utilisateur("Fatima", "Zahra", "fz@example.com", 1)
    val user2 = Utilisateur("Amal", "Tamesna", "amal@example.com", 2)

    biblio.ajouterUtilisateur(user1)
    biblio.ajouterUtilisateur(user2)

    user1.emprunterLivre(livre1, "05/10/2025")
    user2.emprunterLivre(livre2, "05/10/2025")
    user2.emprunterLivre(livre1, "06/10/2025")

    biblio.afficherTousLesLivres()

    user1.afficherEmprunts()
    user2.afficherEmprunts()

    user1.emprunts[0].retournerLivre("10/10/2025")
    user1.afficherEmprunts()
    biblio.afficherTousLesLivres()
}
