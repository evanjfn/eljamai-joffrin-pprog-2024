package fr.team92.pprog2024.viewmodel

import android.app.Application
import androidx.lifecycle.*
import fr.team92.pprog2024.data.entities.Participant
import fr.team92.pprog2024.prolog.ActivIdeasService
import fr.team92.pprog2024.prolog.toPrologTerm
import fr.team92.pprog2024.viewmodel.bdd.ParticipantViewModel
import fr.team92.pprog2024.viewmodel.bdd.ActiviteViewModel
import fr.team92.pprog2024.viewmodel.bdd.joins.*
import kotlinx.coroutines.launch

class RecommendationViewModel(application: Application) : AndroidViewModel(application) {
    // ViewModels
    private val participantVM = ParticipantViewModel(application)
    private val activiteVM    = ActiviteViewModel(application)

    private val dispoVM    = ParticipantDisponibilitesViewModel(application)
    private val incompVM   = ParticipantIncompatibilitesViewModel(application)
    private val prefVM     = ParticipantPreferencesViewModel(application)
    private val prefAlimVM = ParticipantPreferencesAlimentairesViewModel(application)
    private val allVM      = ParticipantAllergiesViewModel(application)
    private val modosVM    = ParticipantModesTransportViewModel(application)
    private val languesVM  = ParticipantLanguesViewModel(application)
    private val passeesVM  = ActivitesPasseesViewModel(application)

    private val creneauxVM = ActiviteCreneauxViewModel(application)
    private val allergActVM= ActiviteAllergiesViewModel(application)
    private val regimeActVM= ActiviteRegimesViewModel(application)
    private val modeActVM  = ActiviteModesTransportViewModel(application)
    private val langueActVM= ActiviteLanguesViewModel(application)

    private val _participants = MediatorLiveData<List<Participant>>().apply {
        addSource(participantVM.participants) { value = it }
    }
    val participants: LiveData<List<Participant>> = _participants

    private val _recommendation = MutableLiveData<Pair<String,Int>?>()
    val recommendation: LiveData<Pair<String,Int>?> = _recommendation

    fun recommend(selected: List<Participant>) {
        viewModelScope.launch {
            // On reset la session Prolog avant de faire quoi que ce soit
            ActivIdeasService.resetSession()

            // On parcourt la liste des participants
            val pTerms = selected.map { p ->
                // On charge les données de chaque participant
                dispoVM.loadDisponibilites(p.participant_id)
                incompVM.loadIncompatibilites(p.participant_id)
                prefVM.loadPreferences(p.participant_id)
                prefAlimVM.loadPreferencesAlimentaires(p.participant_id)
                allVM.loadAllergies(p.participant_id)
                modosVM.loadModesTransport(p.participant_id)
                languesVM.loadLangues(p.participant_id)
                passeesVM.loadActivitesPassees(p.participant_id)
                // On crée le terme Prolog pour chaque participant
                p.toPrologTerm(
                    disponibilites    = dispoVM.disponibilites.value!!.map { it.jour },
                    incompatibilites = incompVM.incompatibilites.value!!.map { it.p2_id.toString() },
                    preferences      = prefVM.preferences.value!!.map { it.activite_id.toString() },
                    regimes          = prefAlimVM.preferencesAlimentaires.value!!.map { it.regime_id.toString() },
                    allergies        = allVM.allergies.value!!.map { it.allergie_id.toString() },
                    modesTransport   = modosVM.modesTransport.value!!.map { it.mode_transport_id.toString() },
                    langues          = languesVM.langues.value!!.map { it.langue_id.toString() },
                    activitesPassees = passeesVM.activitesPassees.value!!.map { it.activite_id.toString() }
                )
            }
            // On envoie les participants au serveur Prolog
            ActivIdeasService.syncParticipants(pTerms)

            // On parcourt la liste des activités
            val aTerms = activiteVM.activites.value!!.map { a ->
                // On charge les données de chaque activité
                creneauxVM.loadCreneaux(a.activite_id)
                allergActVM.loadAllergies(a.activite_id)
                regimeActVM.loadRegimes(a.activite_id)
                modeActVM.loadModesTransport(a.activite_id)
                langueActVM.loadLangues(a.activite_id)
                // On crée le terme Prolog pour chaque activité
                a.toPrologTerm(
                    creneaux          = creneauxVM.creneaux.value!!.map { it.jour },
                    activiteAllergies = allergActVM.allergies.value!!.map { it.allergie_id.toString() },
                    activiteRegimes   = regimeActVM.regimes.value!!.map   { it.regime_id.toString() },
                    activiteModes     = modeActVM.modesTransport.value!!.map { it.mode_transport_id.toString() },
                    activiteLangues   = langueActVM.langues.value!!.map    { it.langue_id.toString() }
                )
            }
            // On envoie les activités au serveur Prolog
            ActivIdeasService.syncActivities(aTerms)

            // On demande la meilleure activité pour la liste de participants donnée
            val names = selected.map { it.nom }
            val result = ActivIdeasService.getBestFor(names)
            _recommendation.value = result
        }
    }
}
