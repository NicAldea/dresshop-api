package com.dresshop.api.util;

public final class RunValidator {

    private RunValidator() {}

    public static boolean esValido(String run) {
        if (run == null || !run.matches("^[0-9]{6,8}[0-9K]$")) {
            return false;
        }
        String cuerpo = run.substring(0, run.length() - 1);
        char dv = run.charAt(run.length() - 1);

        int suma = 0;
        int multiplo = 2;
        for (int i = cuerpo.length() - 1; i >= 0; i--) {
            suma += (cuerpo.charAt(i) - '0') * multiplo;
            multiplo = (multiplo == 7) ? 2 : multiplo + 1;
        }
        int resto = 11 - (suma % 11);
        char esperado = (resto == 11) ? '0' : (resto == 10) ? 'K' : (char) ('0' + resto);
        return dv == esperado;
    }
}