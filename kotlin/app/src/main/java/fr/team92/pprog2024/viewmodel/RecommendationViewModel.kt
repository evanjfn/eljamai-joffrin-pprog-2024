package fr.team92.pprog2024.viewmodel

import android.app.Application
import androidx.lifecycle.*
import fr.team92.pprog2024.data.entities.Activite
import fr.team92.pprog2024.data.entities.Participant
import fr.team92.pprog2024.prolog.ActivIdeasService
import fr.team92.pprog2024.prolog.toPrologTerm
import fr.team92.pprog2024.viewmodel.bdd.ParticipantViewModel
import fr.team92.pprog2024.viewmodel.bdd.ActiviteViewModel
import fr.team92.pprog2024.viewmodel.bdd.AllergieViewModel
import fr.team92.pprog2024.viewmodel.bdd.LangueViewModel
import fr.team92.pprog2024.viewmodel.bdd.ModeTransportViewModel
import fr.team92.pprog2024.viewmodel.bdd.RegimeViewModel
import fr.team92.pprog2024.viewmodel.bdd.joins.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import android.util.Log

class RecommendationViewModel(application: Application) : AndroidViewModel(application) {
    // ViewModels
    private val participantVM = ParticipantViewModel(application)
    private val activiteVM    = ActiviteViewModel(application)

    private val dispoVM    = ParticipantDisponibilitesViewModel(application)
    private val incompVM   = ParticipantIncompatibilitesViewModel(application)
    private val prefVM     = ParticipantPreferencesViewModel(application)
    private val prefAlimVM = ParticipantPreferencesAlimentairesViewModel(application)
    private val allVM      = ParticipantAllergiesViewModel(application)
    private val modesVM    = ParticipantModesTransportViewModel(application)
    private val languesVM  = ParticipantLanguesViewModel(application)
    private val passeesVM  = ActivitesPasseesViewModel(application)

    private val creneauxVM = ActiviteCreneauxViewModel(application)
    private val allergActVM= ActiviteAllergiesViewModel(application)
    private val regimeActVM= ActiviteRegimesViewModel(application)
    private val modeActVM  = ActiviteModesTransportViewModel(application)
    private val langueActVM= ActiviteLanguesViewModel(application)

    private val regimeVM = RegimeViewModel(application)
    private val allergieVM = AllergieViewModel(application)
    private val langueVM = LangueViewModel(application)
    private val modeVM = ModeTransportViewModel(application)

    private val _participants = MediatorLiveData<List<Participant>>().apply {
        addSource(participantVM.participants) { value = it }
    }
    val participants: LiveData<List<Participant>> = _participants

    private val _recommendation = MutableLiveData<Pair<String,Int>?>()
    val recommendation: LiveData<Pair<String,Int>?> = _recommendation

    private val _activites = MediatorLiveData<List<Activite>>().apply {
        addSource(activiteVM.activites) { value = it }
    }
    val activites: LiveData<List<Activite>> = _activites

    fun recommend(selected: List<Participant>, activites: List<Activite>) {
        viewModelScope.launch {
            // On reset la session Prolog avant de faire quoi que ce soit
            ActivIdeasService.resetSession()

            val regimeMap = regimeVM.regimes.value.orEmpty().associate { it.regime_id to it.nom}
            val allergieMap = allergieVM.allergies.value.orEmpty().associate { it.allergie_id to it.nom }
            val langueMap = langueVM.langues.value.orEmpty().associate { it.langue_id to it.nom }
            val modeMap = modeVM.modesTransport.value.orEmpty().associate { it.mode_transport_id to it.nom }

            // On charge les données de chaque participant
            val pTerms = withContext(Dispatchers.IO) {
                participantVM.participants.value.orEmpty().map { p ->
                    val jours = dispoVM.fetch(p.participant_id).map { it.jour }
                    val incomp = incompVM.fetch(p.participant_id).map { it.p2_id.toString() }
                    val prefs      = prefVM.fetch(p.participant_id).map     { it.activite_id.toString() }
                    val regimes    = prefAlimVM.fetch(p.participant_id).mapNotNull { regimeMap[it.regime_id] }
                    val allergies  = allVM.fetch(p.participant_id).mapNotNull { allergieMap[it.allergie_id] }
                    val modes      = modesVM.fetch(p.participant_id).mapNotNull { modeMap[it.mode_transport_id] }
                    val langues    = languesVM.fetch(p.participant_id).mapNotNull { langueMap[it.langue_id] }
                    val passees    = passeesVM.fetch(p.participant_id).map  { it.activite_id.toString() }

                    // On crée le terme Prolog pour chaque participant
                    p.toPrologTerm(
                        disponibilites    = jours,
                        incompatibilites = incomp,
                        preferences      = prefs,
                        regimes          = regimes,
                        allergies        = allergies,
                        modesTransport   = modes,
                        langues          = langues,
                        activitesPassees = passees
                    )
                }
            }
            // On envoie les participants au serveur Prolog
            ActivIdeasService.syncParticipants(pTerms)

            // On parcourt la liste des activités
            val aTerms = activites.map { a ->
                // On charge les données de chaque activité
                val creneaux = creneauxVM.fetch(a.activite_id).map { it.jour }
                val allerg   = allergActVM.fetch(a.activite_id).mapNotNull { allergieMap[it.allergie_id] }
                val regs     = regimeActVM.fetch(a.activite_id).mapNotNull { regimeMap[it.regime_id] }
                val modes    = modeActVM.fetch(a.activite_id).mapNotNull { modeMap[it.mode_transport_id] }
                val langs    = langueActVM.fetch(a.activite_id).mapNotNull { langueMap[it.langue_id] }
                // On crée le terme Prolog pour chaque activité
                a.toPrologTerm(
                    creneaux          = creneaux,
                    activiteAllergies = allerg,
                    activiteRegimes   = regs,
                    activiteModes     = modes,
                    activiteLangues   = langs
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
