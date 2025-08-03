package tableconstraint;

import com.microsoft.z3.BitVecSort;
import com.microsoft.z3.BoolExpr;
import com.microsoft.z3.Context;
import com.microsoft.z3.Expr;

import ghidra.program.model.lang.Register;
import space.SymbolicAddressSpace;

public class Constraint {
    private Register register;
    private Comparator_t comparator;
    private long value;
    
    public Constraint(Register r, Comparator_t c, long v) {
        register = r;
        comparator = c;
        value = v;
    }
    
    public Register getRegister() {
        return register;
    }

    public Comparator_t getComparator() {
        return comparator;
    }

    public long getValue() {
        return value;
    }
    
    public BoolExpr getExpr(Context ctxt, SymbolicAddressSpace space) {
        Expr<BitVecSort> x = ctxt.mkBV(value, register.getBitLength());
        Expr<BitVecSort> r = space.getExpr(register.getOffset()).simplify();
        
        switch(comparator) {
        case Comparator_t.EQUALS: return ctxt.mkEq(r, x);
        case Comparator_t.GREATER_THAN: return ctxt.mkBVUGT(r, x);
        case Comparator_t.LESS_THAN: return ctxt.mkBVULT(r, x);
        case Comparator_t.LESS_THAN_OR_EQUAL_TO: ctxt.mkBVULE(r, x);
        case Comparator_t.GREATER_THAN_OR_EQUAL_TO: ctxt.mkBVUGE(r, x);
        }
        
        return null;
    }
}
