package com.nutrisafe.domain;

import java.util.List;

public final class SemaforoService {

    private SemaforoService() {
    }

    public static Evaluacion evaluar(boolean celiaco, boolean diabetico, List<String> alergias,
                                     String alergenos, String trazas, String ingredientes,
                                     Double azucares100g) {
        return evaluar(celiaco, diabetico, alergias, alergenos, trazas, ingredientes,
                azucares100g, EvaluadorDiabetes.UMBRAL_VERDE, EvaluadorDiabetes.UMBRAL_ROJO);
    }

    public static Evaluacion evaluar(boolean celiaco, boolean diabetico, List<String> alergias,
                                     String alergenos, String trazas, String ingredientes,
                                     Double azucares100g, double umbralVerde, double umbralRojo) {
        Evaluacion porAlergenos =
                EvaluadorAlergenos.evaluar(celiaco, alergias, alergenos, trazas, ingredientes);
        if (!diabetico) {
            return porAlergenos;
        }

        Evaluacion porAzucares = EvaluadorDiabetes.evaluar(azucares100g, umbralVerde, umbralRojo);
        if (porAlergenos.nivel == porAzucares.nivel) {
            return new Evaluacion(porAlergenos.nivel,
                    porAlergenos.motivo + ". " + porAzucares.motivo);
        }
        NivelSemaforo peor = NivelSemaforo.peor(porAlergenos.nivel, porAzucares.nivel);
        return peor == porAlergenos.nivel ? porAlergenos : porAzucares;
    }
}