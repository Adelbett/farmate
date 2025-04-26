package com.example.farmmate.Services.ServicesGSpecialistes;

import com.example.farmmate.Entities.GRdv.CriseAgricole;
import com.example.farmmate.Entities.GRdv.TypeCulture;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

@Service
public class RisqueAgricoleService {

    // Valeurs optimales par type de culture (température en °C, humidité en %)
    private final Map<TypeCulture, ConditionsOptimales> conditionsOptimales = new HashMap<>() {{
        put(TypeCulture.CEREALES, new ConditionsOptimales(15.0f, 25.0f, 35.0f, 70.0f));
        put(TypeCulture.LEGUMES, new ConditionsOptimales(18.0f, 30.0f, 50.0f, 85.0f));
        put(TypeCulture.FRUITS, new ConditionsOptimales(15.0f, 28.0f, 40.0f, 80.0f));
        put(TypeCulture.LEGUMINEUSES, new ConditionsOptimales(15.0f, 25.0f, 40.0f, 75.0f));
        put(TypeCulture.PLANTES_OLEAGINEUSES, new ConditionsOptimales(18.0f, 28.0f, 30.0f, 65.0f));
    }};

    // Seuils de risque
    private static final float SEUIL_RISQUE_FAIBLE = 30.0f;
    private static final float SEUIL_RISQUE_MODERE = 40.0f;
    private static final float SEUIL_RISQUE_ELEVE = 80.0f;

    /**
     * Calcule le niveau de risque pour une crise agricole
     * @param criseAgricole La crise agricole à évaluer
     * @return Le niveau de risque estimé (de 0 à 100)
     */
    public float calculerRisque(CriseAgricole criseAgricole) {
        // Facteurs de pondération
        final float POIDS_CONDITIONS_CLIMATIQUES = 0.6f;
        final float POIDS_SUPERFICIE = 0.4f;

        // Calcul du risque lié aux conditions climatiques
        float risqueClimatique = calculerRisqueClimatique(
                criseAgricole.getCulture(),
                criseAgricole.getTemperature(),
                criseAgricole.getHumidite()
        );

        // Calcul du risque lié à la superficie (plus la superficie est grande, plus le risque est élevé)
        float risqueSuperficie = calculerRisqueSuperficie(criseAgricole.getSuperficie());

        // Calcul du risque global pondéré
        float risqueGlobal = (risqueClimatique * POIDS_CONDITIONS_CLIMATIQUES) +
                (risqueSuperficie * POIDS_SUPERFICIE);

        // Arrondi à deux décimales
        return Math.round(risqueGlobal * 100) / 100.0f;
    }

    /**
     * Calcule le risque basé sur les conditions climatiques par rapport aux conditions optimales
     */
    private float calculerRisqueClimatique(TypeCulture typeCulture, float temperature, float humidite) {
        ConditionsOptimales conditions = conditionsOptimales.get(typeCulture);
        if (conditions == null) {
            return 50.0f; // Valeur par défaut si le type de culture n'est pas reconnu
        }

        // Écart par rapport aux conditions optimales (normalisé entre 0 et 100)
        float ecartTemperature = calculerEcartTemperature(temperature, conditions);
        float ecartHumidite = calculerEcartHumidite(humidite, conditions);

        // Moyenne des écarts comme mesure du risque climatique
        return (ecartTemperature + ecartHumidite) / 2.0f;
    }

    private float calculerEcartTemperature(float temperature, ConditionsOptimales conditions) {
        // Si la température est dans la plage optimale, risque minimal
        if (temperature >= conditions.tempMin && temperature <= conditions.tempMax) {
            return 0.0f;
        }

        // Calcul de l'écart par rapport à la plage optimale
        float ecart;
        if (temperature < conditions.tempMin) {
            ecart = conditions.tempMin - temperature;
            // Plus l'écart est grand (jusqu'à 15°C en dessous), plus le risque est élevé
            return Math.min(100.0f, (ecart / 15.0f) * 100.0f);
        } else {
            ecart = temperature - conditions.tempMax;
            // Plus l'écart est grand (jusqu'à 15°C au-dessus), plus le risque est élevé
            return Math.min(100.0f, (ecart / 15.0f) * 100.0f);
        }
    }

    private float calculerEcartHumidite(float humidite, ConditionsOptimales conditions) {
        // Si l'humidité est dans la plage optimale, risque minimal
        if (humidite >= conditions.humiditeMin && humidite <= conditions.humiditeMax) {
            return 0.0f;
        }

        // Calcul de l'écart par rapport à la plage optimale
        float ecart;
        if (humidite < conditions.humiditeMin) {
            ecart = conditions.humiditeMin - humidite;
            // Plus l'écart est grand (jusqu'à 30% en dessous), plus le risque est élevé
            return Math.min(100.0f, (ecart / 30.0f) * 100.0f);
        } else {
            ecart = humidite - conditions.humiditeMax;
            // Plus l'écart est grand (jusqu'à 30% au-dessus), plus le risque est élevé
            return Math.min(100.0f, (ecart / 30.0f) * 100.0f);
        }
    }

    /**
     * Calcule le risque basé sur la superficie impactée
     * Plus la superficie est grande, plus le risque est élevé
     */
    private float calculerRisqueSuperficie(float superficie) {
        // Seuils de superficie (en hectares)
        final float SUPERFICIE_FAIBLE = 1.0f;
        final float SUPERFICIE_MOYENNE = 5.0f;
        final float SUPERFICIE_GRANDE = 10.0f;
        final float SUPERFICIE_TRES_GRANDE = 50.0f;

        if (superficie <= SUPERFICIE_FAIBLE) {
            return 10.0f;  // Risque minimal
        } else if (superficie <= SUPERFICIE_MOYENNE) {
            return 30.0f;  // Risque faible
        } else if (superficie <= SUPERFICIE_GRANDE) {
            return 60.0f;  // Risque modéré
        } else if (superficie <= SUPERFICIE_TRES_GRANDE) {
            return 80.0f;  // Risque élevé
        } else {
            return 100.0f; // Risque très élevé
        }
    }

    /**
     * Détermine si un rendez-vous automatique doit être pris en fonction du niveau de risque
     * @param risque Niveau de risque calculé
     * @return true si un rendez-vous automatique est recommandé
     */
    public boolean isRendezVousAutomatiqueNecessaire(float risque) {
        return risque >= SEUIL_RISQUE_ELEVE;
    }

    /**
     * Détermine si une proposition de rendez-vous doit être faite
     * @param risque Niveau de risque calculé
     * @return true si une proposition de rendez-vous est recommandée
     */
    public boolean isPropositionRendezVousRecommandee(float risque) {
        return risque >= SEUIL_RISQUE_MODERE && risque < SEUIL_RISQUE_ELEVE;
    }

    /**
     * Classe interne pour représenter les conditions optimales par type de culture
     */
    private static class ConditionsOptimales {
        float tempMin;
        float tempMax;
        float humiditeMin;
        float humiditeMax;

        public ConditionsOptimales(float tempMin, float tempMax, float humiditeMin, float humiditeMax) {
            this.tempMin = tempMin;
            this.tempMax = tempMax;
            this.humiditeMin = humiditeMin;
            this.humiditeMax = humiditeMax;
        }
    }
}