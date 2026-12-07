package particionamiento.concurrente;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class AuxWhere {
    private static DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private int column;
    private String operation;
    private double value;
    private boolean isText;
    private boolean isDate;
    private String text;

    public AuxWhere(String columnString, String operation, String valueCheck) {
        this.column = Integer.valueOf(columnString) - 1;
        this.operation = operation;
        if (valueCheck.matches("^\\d+$")) {
            this.value = Integer.valueOf(valueCheck);
        } else if (valueCheck.matches("^\\d+\\.\\d+$")) {
            this.value = Double.valueOf(valueCheck);
        } else if (valueCheck.matches("^\\d{1,2}\\/\\d{1,2}\\/\\d{4}$")) {
            this.isDate = true;
            this.text = valueCheck.replaceAll("\"|'", "");
        } else {
            this.isText = true;
            this.text = valueCheck.replaceAll("\"|'", "");
        }
        
    }

    public boolean applyRules(String[] sb) {
        String columnToCheck = sb[column];
        if (isText) {
            return columnToCheck.equals(text);
        }
        if (isDate) {
            return LocalDateTime.parse(columnToCheck, formatter).isEqual(LocalDateTime.parse(text, formatter));
        }
        boolean test = true;
        switch (operation) {
            case "<":
                test = Double.valueOf(columnToCheck) < value;
                break;
            case "<=":
                test = Double.valueOf(columnToCheck) <= value;
                break;
            case ">":
                test = Double.valueOf(columnToCheck) > value;
                break;
            case ">=":
                test = Double.valueOf(columnToCheck) >= value;
                break;
            case "=":
                test = Double.valueOf(columnToCheck) == value;
                break;
            default:
                break;
        }

        return test;
    }


    
}
