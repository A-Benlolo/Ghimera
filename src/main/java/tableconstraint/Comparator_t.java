package tableconstraint;

public enum Comparator_t {
    EQUALS("="),
    LESS_THAN("<"),
    GREATER_THAN(">"),
    LESS_THAN_OR_EQUAL_TO("<="),
    GREATER_THAN_OR_EQUAL_TO(">=");
    
    private String symbol;
    
    Comparator_t(String symbol) {
        this.symbol = symbol;
    }
    
    public String toString() {
        return symbol;
    }
    
    public static Comparator_t[] getValues() {
        return new Comparator_t[] { EQUALS
                                  , LESS_THAN
                                  , GREATER_THAN
                                  , LESS_THAN_OR_EQUAL_TO
                                  , GREATER_THAN_OR_EQUAL_TO };
    }
}
