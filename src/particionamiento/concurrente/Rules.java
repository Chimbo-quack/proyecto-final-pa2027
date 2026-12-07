package particionamiento.concurrente;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Scanner;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class Rules {
    private Rules() {}

    private static int[] columns;
    private static List<AuxWhere> whereClause;
    private static int maximoColumnas;
    private static ArrayList<String> columnNames;
    private static boolean headers = false;
    private static boolean allColumns = false;
    private static boolean allRows = false;

    public static boolean applyRule(String[] line) {
        if (allRows) return true;
        for(AuxWhere aux : whereClause) {
            if (!aux.applyRules(line)) return false;
        }
        return true;
    }

    public static String selectColumns(String line, String[] arr) {
        if (allColumns) return line + "\n";
        StringBuilder sb = new StringBuilder();
        for(int column : columns) {
            sb.append(arr[column]);
            sb.append(",");
        }
        sb.deleteCharAt(sb.length() - 1);
        return sb.append("\n").toString();
    }

    private static void addColumnsNames(String[] names) {
        columnNames = new ArrayList<>();
        for(String name : names) {
            columnNames.add(name);
        }
    }

    private static void addWhere(String where) {
        String[] whSp = where.split(",");
        Pattern pattern = Pattern.compile("^col(\\d+)(<=|>=|=|>|<)(.+)$");
        Matcher matcher;
        whereClause = new ArrayList<>();
        for(String value : whSp) {
            matcher = pattern.matcher(value);
            if (matcher.find()) {
                System.out.println("Grupo 1: " + matcher.group(1));
                System.out.println("Grupo 2: " + matcher.group(2)); 
                System.out.println("Grupo 3: " + matcher.group(3));
                whereClause.add(new AuxWhere(matcher.group(1), matcher.group(2), matcher.group(3)));
            }
        }
    }

    private static void addSelect(String select) {
        if (select.equals("*")) {
            allColumns = true;
            return;
        }
        String[] div = select.split(",");
        Set<Integer> auxSet = new HashSet<>();
        for(String value : div) {
            auxSet.add(Integer.valueOf(value) - 1);
        }
        columns = new int[auxSet.size()];
        int auxInt = 0;
        for(Integer i : auxSet) {
            columns[auxInt++] = i;
        }
    }

    public static boolean hasHeaders() {
        return headers;
    }

    public static File getFileFromUser(BufferedReader scanner) throws IOException{
        File f1 = null;

        while(f1 == null) {
            System.out.print("Escriba el nombre del archivo con la ruta que desea leer -> ");
            String archive = scanner.readLine();

            if (archive.equals("default")) {
                String rutaAbsoluta ="D://archive/";
                String nombreArchivo1 = "train.csv"; //"Parking_Transactions.csv"
                f1 = new File(rutaAbsoluta, nombreArchivo1);
            } else {
                f1 = new File(archive);
            }

            if (!f1.exists() || !f1.isFile()) {
                System.out.println("El archivo [" + archive + "] no existe :( ");
                f1 = null;
            }
        }

        System.out.print("¿El archivo contiene encabezados? (Y/N) -> ");
        String check = scanner.readLine();

        if (check.equalsIgnoreCase("y")) {
            headers = true;
        }

        // se obtiene el primer registro para ver cuantas columnas son y si tienen nombre
        try (BufferedReader archivoOrigen = new BufferedReader(new FileReader(f1))) {
            // si sale null, ya valimos
            String[] linea = archivoOrigen.readLine().split(",");
            maximoColumnas = linea.length;
            if (headers) {
                addColumnsNames(linea);
            }
        } catch (Exception e){
            System.out.println("Error al obtener los headers" + e.getMessage());
        }

        return f1;
    }

    public static String getRules(BufferedReader scanner) throws IOException{
        String selectColumns;
        String whereClause;

        // imprimir columnas disponibles
        displayAvailableColumns();

        do {
            System.out.print("Columnas de interes: ");
            selectColumns = scanner.readLine();
        } while (!validateSelectClause(selectColumns));

        do {
            System.out.print("Criterio de busqueda: ");
            whereClause = scanner.readLine();
        } while (!validateWhereClause(whereClause));

        return null;
    }

    private static void displayAvailableColumns() {
        System.out.println("Columnas disponibles:");
        for(int i = 1; i <= maximoColumnas; i++) {
            String name;
            if (headers) name = columnNames.get(i - 1);
            else name = "col" + i;
            System.out.println(i + ". " + name);
        }
    }

    private static boolean validateWhereClause(String whereClause) {
        whereClause = whereClause.trim();

        // se permite por si solo se requiere seleccionar columnas
        if (whereClause.isEmpty()) {
            allRows = true;
            return true;
        }

        // Se limpia los espacios entre el texto para usar el REGEXP con mayor precision
        whereClause = whereClause.replaceAll("\\s", "");

        // espero funcione sino lo quitamos >:v
        if (!whereClause.matches("^col\\d{1,2}((<|>|<=|>=){1}\\d+\\.*\\d*|=(\\d+\\.*\\d*|(\".*\"|'.*'){1}))(,col\\d{1,2}((<|>|<=|>=){1}\\d+\\.*\\d*|=(\\d+\\.*\\d*|(\".*\"|'.*'){1})))*$")) {
            System.out.println("Favor de especificar las columnas como la siguiente manera");
            System.out.println("Escribir la posicion anteponiendo la palabra 'col' y la restriccion --> \tcol1 =< 5");
            System.out.println("Operaciones disponibles o en su defecto dejarlo en blanco --> \t >, <, = 'texto', =, <=, >=");
            return false;
        }

        addWhere(whereClause);

        return true;
    }

    private static boolean validateSelectClause(String selectColumns) {
        selectColumns = selectColumns.trim();
        
        if (selectColumns.isEmpty()) {
            System.out.println("Se encuentra vacio las columnas de interes");
            return false;
        }

        // Se limpia los espacios entre el texto para usar el REGEXP con mayor precision
        selectColumns = selectColumns.replaceAll("\\s", "");

        // Si tiene un digito al inicio y si tiene mas deben estar separados por comas
        if (!selectColumns.matches("^\\d{1,2}(,\\d{1,2})*$|^\\*{1}$")) {
            System.out.println("Favor de especificar las columnas como la siguiente manera");
            System.out.println("Si es una columna agregar la posicion --> \t\t1");
            System.out.println("Si son varias columnas separarlas por coma --> \t1, 4, 5");
            System.out.println("Si requiere todas las columnas escribir --> \t\t*");
            return false;
        }

        addSelect(selectColumns);

        return true;
    }

    public static String getHeaders() {
        StringBuilder sb = new StringBuilder();
        if (allColumns) {
            for (String name : columnNames) {
                sb.append(name);
                sb.append(",");
            }
        } else {
            for(int column : columns) {
            sb.append(columnNames.get(column));
            sb.append(",");
            }
        }
        sb.deleteCharAt(sb.length() - 1);
        return sb.append("\n").toString();
    }
}
