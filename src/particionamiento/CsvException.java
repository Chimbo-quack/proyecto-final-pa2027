package particionamiento;

public class CsvException extends Exception {

    public CsvException(String mensaje) {
        super(mensaje);
    }

    public CsvException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }

    public static class LineaInvalida extends CsvException {
        public LineaInvalida(String mensaje) {
            super(mensaje);
        }

        public LineaInvalida(String mensaje, Throwable causa) {
            super(mensaje, causa);
        }
    }

    public static class ConsultaInvalida extends CsvException {
        public ConsultaInvalida(String mensaje) {
            super(mensaje);
        }

        public ConsultaInvalida(String mensaje, Throwable causa) {
            super(mensaje, causa);
        }
    }
}

//Estos se mandan al error log, intenten romperlo y me dicen si les funciono :)