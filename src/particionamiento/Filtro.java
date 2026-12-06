package particionamiento;

public abstract class Filtro {

    public abstract boolean cumple(String[] campos) throws CsvException.LineaInvalida;

    public static Filtro crear(String expresion, int totalColumnas)
            throws CsvException.ConsultaInvalida {
        if (expresion == null || expresion.trim().isEmpty() || expresion.trim().equals("*")) {
            return new FiltroTodos();
        }

        String[] clausulas = dividirPorAnd(expresion);
        Filtro[] filtros = new Filtro[clausulas.length];
        for (int i = 0; i < clausulas.length; i++) {
            filtros[i] = parsearCondicionSimple(clausulas[i], totalColumnas);
        }

        if (filtros.length == 1) {
            return filtros[0];
        }
        return new FiltroAnd(filtros);
    }

    private static String[] dividirPorAnd(String expresion) throws CsvException.ConsultaInvalida {
        String[] partes = new String[4];
        int cantidad = 0;
        StringBuilder actual = new StringBuilder();
        boolean enComillas = false;
        char comilla = 0;

        for (int i = 0; i < expresion.length(); i++) {
            char c = expresion.charAt(i);

            if (enComillas) {
                actual.append(c);
                if (c == comilla) {
                    enComillas = false;
                }
                continue;
            }

            if (c == '"' || c == '\'') {
                enComillas = true;
                comilla = c;
                actual.append(c);
                continue;
            }

            if (esAndEn(expresion, i)) {
                String segmento = actual.toString().trim();
                if (segmento.isEmpty()) {
                    throw new CsvException.ConsultaInvalida("Falta una condicion antes de AND.");
                }
                partes = agregar(partes, cantidad++, segmento);
                actual.setLength(0);
                i += 2;
                continue;
            }

            actual.append(c);
        }

        if (enComillas) {
            throw new CsvException.ConsultaInvalida("Hay comillas sin cerrar en el criterio.");
        }

        String ultimo = actual.toString().trim();
        if (ultimo.isEmpty()) {
            throw new CsvException.ConsultaInvalida("Falta una condicion despues de AND.");
        }
        partes = agregar(partes, cantidad++, ultimo);

        String[] resultado = new String[cantidad];
        System.arraycopy(partes, 0, resultado, 0, cantidad);
        return resultado;
    }

    private static boolean esAndEn(String texto, int pos) {
        if (pos + 3 > texto.length() || !texto.regionMatches(true, pos, "AND", 0, 3)) {
            return false;
        }
        boolean izqOk = (pos == 0) || Character.isWhitespace(texto.charAt(pos - 1));
        boolean derOk = (pos + 3 == texto.length()) || Character.isWhitespace(texto.charAt(pos + 3));
        return izqOk && derOk;
    }

    // Agranda el arreglo si se llena
    private static String[] agregar(String[] arreglo, int indice, String valor) {
        if (indice == arreglo.length) {
            String[] nuevo = new String[arreglo.length * 2];
            System.arraycopy(arreglo, 0, nuevo, 0, arreglo.length);
            arreglo = nuevo;
        }
        arreglo[indice] = valor;
        return arreglo;
    }

    private static Filtro parsearCondicionSimple(String clausula, int totalColumnas)
            throws CsvException.ConsultaInvalida {
        String texto = clausula.trim();
        int len = texto.length();

        if (len < 5 || !texto.regionMatches(true, 0, "col", 0, 3)) {
            throw new CsvException.ConsultaInvalida(
                    "Formato invalido en '" + clausula + "'. Use: colN <operador> <valor>");
        }

        int pos = 3;
        int inicioDigitos = pos;
        while (pos < len && Character.isDigit(texto.charAt(pos))) {
            pos++;
        }
        if (pos == inicioDigitos) {
            throw new CsvException.ConsultaInvalida("Falta el numero de columna en: '" + clausula + "'");
        }

        int numCol;
        try {
            numCol = Integer.parseInt(texto.substring(inicioDigitos, pos));
        } catch (NumberFormatException e) {
            throw new CsvException.ConsultaInvalida("Numero de columna invalido: '" + clausula + "'", e);
        }
        if (numCol < 1 || numCol > totalColumnas) {
            throw new CsvException.ConsultaInvalida(
                    "col" + numCol + " esta fuera de rango (1 a " + totalColumnas + ").");
        }

        while (pos < len && Character.isWhitespace(texto.charAt(pos))) {
            pos++;
        }
        if (pos >= len) {
            throw new CsvException.ConsultaInvalida("Falta el operador en: '" + clausula + "'");
        }

        String op;
        if (pos + 2 <= len && esOperadorDoble(texto.substring(pos, pos + 2))) {
            op = texto.substring(pos, pos + 2);
            pos += 2;
        } else {
            op = texto.substring(pos, pos + 1);
            pos += 1;
        }
        op = normalizarOperador(op);

        String valor = texto.substring(pos).trim();
        if (valor.isEmpty()) {
            throw new CsvException.ConsultaInvalida("Falta el valor en: '" + clausula + "'");
        }

        int indiceBaseCero = numCol - 1;

        if (valor.length() >= 2
                && ((valor.startsWith("\"") && valor.endsWith("\""))
                || (valor.startsWith("'") && valor.endsWith("'")))) {
            validarOperadorTexto(op);
            return new FiltroTexto(indiceBaseCero, op, valor.substring(1, valor.length() - 1));
        }
        if (valor.startsWith("\"") || valor.startsWith("'") || valor.endsWith("\"") || valor.endsWith("'")) {
            throw new CsvException.ConsultaInvalida("Comillas mal cerradas en: " + valor);
        }

        try {
            double numero = Double.parseDouble(valor);
            if (!Double.isNaN(numero) && !Double.isInfinite(numero)) {
                return new FiltroNumerico(indiceBaseCero, op, numero);
            }
        } catch (NumberFormatException ignorada) {
        }

        validarOperadorTexto(op);
        return new FiltroTexto(indiceBaseCero, op, valor);
    }

    private static void validarOperadorTexto(String op) throws CsvException.ConsultaInvalida {
        if (!op.equals("=") && !op.equals("!=")) {
            throw new CsvException.ConsultaInvalida(
                    "El operador '" + op + "' solo se permite para numeros, no para cadenas (use = o !=).");
        }
    }

    private static boolean esOperadorDoble(String s) {
        return s.equals("<=") || s.equals(">=") || s.equals("!=") || s.equals("<>") || s.equals("==");
    }

    private static String normalizarOperador(String op) throws CsvException.ConsultaInvalida {
        switch (op) {
            case "=":
            case "==":
                return "=";
            case "!=":
            case "<>":
                return "!=";
            case "<":
            case "<=":
            case ">":
            case ">=":
                return op;
            default:
                throw new CsvException.ConsultaInvalida("Operador no soportado: '" + op + "'");
        }
    }

    private static class FiltroNumerico extends Filtro {
        private final int indiceColumna;
        private final String operador;
        private final double referencia;

        FiltroNumerico(int indiceColumna, String operador, double referencia) {
            this.indiceColumna = indiceColumna;
            this.operador = operador;
            this.referencia = referencia;
        }

        @Override
        public boolean cumple(String[] campos) throws CsvException.LineaInvalida {
            String texto = campos[indiceColumna].trim();
            if (texto.isEmpty()) {
                throw new CsvException.LineaInvalida("Valor vacio en columna numerica " + (indiceColumna + 1) + ".");
            }
            double valor;
            try {
                valor = Double.parseDouble(texto);
            } catch (NumberFormatException e) {
                throw new CsvException.LineaInvalida(
                        "Valor no numerico '" + texto + "' en columna " + (indiceColumna + 1) + ".", e);
            }
            if (Double.isNaN(valor)) {
                throw new CsvException.LineaInvalida("Valor NaN en columna " + (indiceColumna + 1) + ".");
            }

            switch (operador) {
                case "=":  return Double.compare(valor, referencia) == 0;
                case "!=": return Double.compare(valor, referencia) != 0;
                case "<":  return valor < referencia;
                case "<=": return valor <= referencia;
                case ">":  return valor > referencia;
                case ">=": return valor >= referencia;
                default:   return false;
            }
        }

        @Override
        public String toString() {
            return "col" + (indiceColumna + 1) + " " + operador + " " + referencia;
        }
    }

    private static class FiltroTexto extends Filtro {
        private final int indiceColumna;
        private final String operador;
        private final String referencia;

        FiltroTexto(int indiceColumna, String operador, String referencia) {
            this.indiceColumna = indiceColumna;
            this.operador = operador;
            this.referencia = referencia;
        }

        @Override
        public boolean cumple(String[] campos) {
            String valor = campos[indiceColumna].trim();
            if (operador.equals("=")) {
                return valor.equalsIgnoreCase(referencia);
            }
            return !valor.equalsIgnoreCase(referencia);
        }

        @Override
        public String toString() {
            return "col" + (indiceColumna + 1) + " " + operador + " \"" + referencia + "\"";
        }
    }

    private static class FiltroAnd extends Filtro {
        private final Filtro[] filtros;

        FiltroAnd(Filtro[] filtros) {
            this.filtros = filtros;
        }

        @Override
        public boolean cumple(String[] campos) throws CsvException.LineaInvalida {
            for (int i = 0; i < filtros.length; i++) {
                if (!filtros[i].cumple(campos)) {
                    return false;
                }
            }
            return true;
        }

        @Override
        public String toString() {
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < filtros.length; i++) {
                if (i > 0) {
                    sb.append(" AND ");
                }
                sb.append(filtros[i]);
            }
            return sb.toString();
        }
    }

    private static class FiltroTodos extends Filtro {
        @Override
        public boolean cumple(String[] campos) {
            return true;
        }

        @Override
        public String toString() {
            return "(sin filtro)";
        }
    }
}
