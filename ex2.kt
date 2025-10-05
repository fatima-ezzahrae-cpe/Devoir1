package devoir1

abstract class Vehicule(
    val immatriculation: String,
    val marque: String,
    val modele: String,
    var kilometrage: Int,
    var disponible: Boolean = true
) {
    open fun afficherDetails() {
        println("Immatriculation: $immatriculation, Marque: $marque, Modèle: $modele, Kilométrage: $kilometrage, Disponible: $disponible")
    }

    fun estDisponible(): Boolean {
        return disponible
    }

    fun marquerIndisponible() {
        disponible = false
    }

    fun marquerDisponible() {
        disponible = true
    }

    fun mettreAJourKilometrage(km: Int) {
        kilometrage = km
    }
}

class Voiture(
    immatriculation: String,
    marque: String,
    modele: String,
    kilometrage: Int,
    val nombrePortes: Int,
    val typeCarburant: String
) : Vehicule(immatriculation, marque, modele, kilometrage) {
    override fun afficherDetails() {
        println("Voiture - Immatriculation: $immatriculation, Marque: $marque, Modèle: $modele, Kilométrage: $kilometrage, Portes: $nombrePortes, Carburant: $typeCarburant, Disponible: $disponible")
    }
}

class Moto(
    immatriculation: String,
    marque: String,
    modele: String,
    kilometrage: Int,
    val cylindree: Int
) : Vehicule(immatriculation, marque, modele, kilometrage) {
    override fun afficherDetails() {
        println("Moto - Immatriculation: $immatriculation, Marque: $marque, Modèle: $modele, Kilométrage: $kilometrage, Cylindrée: ${cylindree}cm³, Disponible: $disponible")
    }
}

class Conducteur(
    val nom: String,
    val prenom: String,
    val numeroPermis: String
) {
    fun afficherDetails() {
        println("Conducteur: $nom $prenom, Permis: $numeroPermis")
    }
}

class Reservation(
    val vehicule: Vehicule,
    val conducteur: Conducteur,
    val dateDebut: String,
    val dateFin: String,
    val kilometrageDebut: Int,
    var kilometrageFin: Int? = null
) {
    fun cloturerReservation(kilometrageRetour: Int) {
        kilometrageFin = kilometrageRetour
        vehicule.mettreAJourKilometrage(kilometrageRetour)
        vehicule.marquerDisponible()
        println("Réservation clôturée pour le véhicule ${vehicule.immatriculation}")
    }

    fun afficherDetails() {
        println("Véhicule: ${vehicule.immatriculation}, Conducteur: ${conducteur.nom} ${conducteur.prenom}, Début: $dateDebut, Fin: $dateFin, Kilométrage début: $kilometrageDebut, Kilométrage fin: ${kilometrageFin ?: "Non défini"}")
    }
}

class VehiculeIndisponibleException(message: String) : Exception(message)
class VehiculeNonTrouveException(message: String) : Exception(message)

class ParcAutomobile {
    val vehicules: MutableList<Vehicule> = mutableListOf()
    val reservations: MutableList<Reservation> = mutableListOf()

    fun ajouterVehicule(vehicule: Vehicule) {
        vehicules.add(vehicule)
        println("Véhicule ${vehicule.immatriculation} ajouté au parc")
    }

    fun supprimerVehicule(immatriculation: String) {
        val vehicule = vehicules.find { it.immatriculation == immatriculation } ?: throw VehiculeNonTrouveException("Véhicule $immatriculation non trouvé")
        vehicules.remove(vehicule)
        println("Véhicule $immatriculation supprimé du parc")
    }

    fun reserverVehicule(immatriculation: String, conducteur: Conducteur, dateDebut: String, dateFin: String) {
        val vehicule = vehicules.find { it.immatriculation == immatriculation } ?: throw VehiculeNonTrouveException("Véhicule $immatriculation non trouvé")
        if (!vehicule.estDisponible()) throw VehiculeIndisponibleException("Véhicule $immatriculation non disponible")
        vehicule.marquerIndisponible()
        val reservation = Reservation(vehicule, conducteur, dateDebut, dateFin, vehicule.kilometrage)
        reservations.add(reservation)
        println("Véhicule $immatriculation réservé par ${conducteur.nom} du $dateDebut au $dateFin")
    }

    fun afficherVehiculesDisponibles() {
        println("Véhicules disponibles :")
        vehicules.filter { it.estDisponible() }.forEach { it.afficherDetails() }
    }

    fun afficherReservations() {
        println("Liste des réservations :")
        reservations.forEach { it.afficherDetails() }
    }
}

fun main() {
    val parc = ParcAutomobile()

    val voiture1 = Voiture("123-AB-45", "Toyota", "Corolla", 50000, 4, "Essence")
    val voiture2 = Voiture("678-CD-90", "Tesla", "Model 3", 20000, 4, "Electrique")
    val moto1 = Moto("111-EF-22", "Yamaha", "MT-07", 10000, 689)

    parc.ajouterVehicule(voiture1)
    parc.ajouterVehicule(voiture2)
    parc.ajouterVehicule(moto1)

    val conducteur1 = Conducteur("Fatima", "Zahra", "PERM123")
    val conducteur2 = Conducteur("Amal", "Tamesna", "PERM456")

    parc.reserverVehicule("123-AB-45", conducteur1, "05/10/2025", "10/10/2025")
    parc.reserverVehicule("678-CD-90", conducteur2, "06/10/2025", "12/10/2025")

    try {
        parc.reserverVehicule("123-AB-45", conducteur2, "07/10/2025", "09/10/2025")
    } catch (e: Exception) {
        println(e.message)
    }

    parc.afficherVehiculesDisponibles()
    parc.afficherReservations()

    parc.reservations[0].cloturerReservation(50500)
    parc.afficherVehiculesDisponibles()
}
