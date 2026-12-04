package com.nutrisafe.domain;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public final class Etiquetas {

    private Etiquetas() {
    }

    public static List<String> separar(String csv) {
        if (csv == null || csv.isEmpty()) {
            return Collections.emptyList();
        }
        return Arrays.asList(csv.split(","));
    }
}