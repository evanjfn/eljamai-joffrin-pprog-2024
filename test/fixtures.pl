% Participants
participant(p1, 50, [lundi, mardi, jeudi], [], [cinema, randonnee], 10, 3, [vegetarien], [lactose], moyen, [voiture, metro], [francais, anglais], 25, [cinema, bowling], 3).
participant(p2, 80, [mercredi, vendredi], [p3], [cuisine, concert], 5, 2, [], [], faible, [bus, metro], [francais], 30, [cuisine], 2).
participant(p3, 30, [samedi, dimanche], [p2], [musee, yoga], 2, 4, [vegan], [arachides], faible, [velo, bus], [francais, anglais], 22, [musee], 2).
participant(p4, 120, [lundi, mercredi, samedi], [], [concert, gastronomique], 15, 5, [kosher], [], eleve, [voiture], [francais, anglais], 40, [], 4).
participant(p5, 60, [mardi, jeudi, vendredi], [], [theatre, randonnee], 3, 2, [], [gluten], moyen, [metro, bus], [francais], 28, [theatre], 2).
participant(p6, 45, [lundi, mardi, vendredi], [], [cinema, gastronomie, yoga], 12, 4, [vegetarien, halal], [], moyen, [voiture, bus], [francais], 27, [yoga, randonnee], 3).
participant(p7, 20, [samedi], [p9], [musee, cinema], 1, 3, [], [arachides, lactose], faible, [marche, bus], [francais], 21, [musee], 1).
participant(p8, 100, [jeudi, vendredi, samedi], [], [concert, bowling], 20, 5, [halal], [], eleve, [voiture, bus, metro], [francais, anglais, espagnol], 35, [bowling, concert], 3).
participant(p9, 70, [mercredi, samedi, dimanche], [p7], [cuisine, theatre], 2, 2, [vegan], [lactose], moyen, [velo, bus], [francais, anglais], 26, [cuisine, theatre], 2).
participant(p10, 150, [lundi, mardi, mercredi, jeudi, vendredi, samedi], [], [aventure, concert, gastronomique], 50, 6, [halal, kosher], [], eleve, [voiture, bus, train], [francais, anglais], 50, [concert, gastronomique], 5).
participant(p11, 35, [vendredi, dimanche], [], [bowling, karaoke], 4, 3, [], [arachides, gluten], moyen, [bus, metro], [francais], 29, [karaoke], 2).
participant(p12, 90, [lundi, mardi, vendredi, dimanche], [], [cuisine, musee, yoga], 8, 4, [vegetarien], [], moyen, [voiture, metro], [francais, anglais], 32, [yoga], 3).
participant(p13, 25, [samedi, dimanche], [], [theatre, cinema], 3, 2, [], [lactose], faible, [bus, marche], [francais], 19, [], 1).
participant(p14, 110, [mercredi, jeudi, dimanche], [p10], [gastronomique, concert, musee], 30, 5, [kosher, vegetarien], [], eleve, [voiture, bus], [francais, anglais], 45, [musee, gastronomique], 3).
participant(p15, 15, [lundi, mardi], [], [yoga, theatre, musee], 2, 2, [], [gluten, lactose], faible, [marche, bus], [francais], 18, [theatre], 1).
participant(p16, 55, [lundi, mardi, mercredi], [], [randonnee, velo], 5, 3, [], [], moyen, [bus, metro], [espagnol], 20, [randonnee], 2).
participant(p17, 95, [jeudi, vendredi, samedi], [], [karaoke, escapeGame], 10, 4, [], [], moyen, [bus, metro], [francais], 30, [bowling, bowling, bowling], 2).
participant(p18, 80, [lundi], [], [cinema], 10, 2, [], [], faible, [bus, metro], [francais], 30, [], 1).
participant(p19, 20, [samedi, dimanche], [], [aventure, randonnee], 3, 2, [], [], eleve, [bus], [francais], 15, [], 1).

% Activités
activite(cinema, 10, [lundi, mardi, mercredi, jeudi, vendredi, samedi, dimanche], 3, 2, calme, interieur, [], faible, [], [metro, bus, voiture], 10, 3, [francais], 5).
activite(randonnee, 0, [samedi, dimanche], 4, 4, actif, exterieur, [], moyen, [], [voiture, bus], 20, 3, [], 16).
activite(concert, 40, [vendredi, samedi], 5, 3, dynamique, interieur, [], moyen, [], [voiture, metro, bus], 15, 2, [francais, anglais], 15).
activite(gastronomique, 60, [mercredi, jeudi, vendredi, samedi], 5, 2, calme, interieur, [gluten, lactose, arachides], faible, [vegetarien, halal, kosher], [voiture, bus], 10, 2, [francais], 0).
activite(bowling, 15, [mardi, mercredi, jeudi, vendredi, samedi, dimanche], 2, 2, moyen, interieur, [], moyen, [], [voiture, bus, metro], 5, 3, [], 10).
activite(musee, 8, [lundi, mercredi, samedi, dimanche], 3, 2, calme, interieur, [], faible, [], [bus, metro, marche], 2, 2, [francais], 5).
activite(theatre, 25, [jeudi, vendredi, samedi], 4, 3, calme, interieur, [], faible, [], [bus, metro], 3, 3, [francais], 5).
activite(cuisine, 20, [mardi, jeudi, vendredi], 4, 2, moyen, interieur, [gluten, lactose, arachides], faible, [vegetarien, vegan, halal, kosher], [bus, metro, voiture], 5, 2, [francais], 12).
activite(yoga, 10, [lundi, mardi, jeudi], 3, 1, calme, interieur, [], faible, [], [bus, marche, metro], 2, 4, [francais, anglais], 12).
activite(karaoke, 10, [samedi, dimanche], 2, 3, dynamique, interieur, [], moyen, [], [metro, bus], 3, 2, [francais], 13).
activite(aventure, 80, [samedi, dimanche], 5, 6, actif, exterieur, [], eleve, [], [voiture, bus, train], 50, 1, [francais, anglais], 18).
activite(spa, 70, [lundi, mardi, mercredi], 3, 2, calme, interieur, [], faible, [], [voiture, bus], 15, 2, [], 18).
activite(velo, 5, [samedi, dimanche], 3, 2, actif, exterieur, [], moyen, [], [velo], 5, 3, [], 12).
activite(atelierPeinture, 15, [mardi, mercredi], 2, 3, calme, interieur, [], faible, [], [bus, metro], 2, 2, [francais], 5).
activite(escapeGame, 30, [lundi, mardi, mercredi, jeudi, vendredi], 4, 2, dynamique, interieur, [], moyen, [], [bus, metro, voiture], 4, 2, [francais, anglais], 18).
