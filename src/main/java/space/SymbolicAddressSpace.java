package space;

import java.util.HashMap;

import ghidra.program.model.address.AddressSpace;
import ghidra.program.model.listing.Program;

import com.microsoft.z3.BitVecSort;
import com.microsoft.z3.Context;
import com.microsoft.z3.Expr;


/**
 * An extension to a ConcreteAddressSpace with possible symbolic memory.
 * The space can track symbolic constraints of offsets
 */
public class SymbolicAddressSpace extends ConcreteAddressSpace implements GhimeraAddressSpace {
    protected HashMap<Integer, Expr<BitVecSort>> exprs;
    protected Context ctxt;

    
    /**
     * Alternate constructor to create a SymbolicAddressSpace
     * @param name - Name of the space.
     * @param size - Number of bits required to represent the largest address in the space.
     * @param type - Type of the space
     * @param unique - Unique id for this space.
     */
    public SymbolicAddressSpace(String name, int size, int type, int unique) {
        super(name, size, type, unique);
        System.loadLibrary("z3");
        exprs = new HashMap<Integer, Expr<BitVecSort>>();
        ctxt = new Context();
    }

    
    /**
     * Copy constructor to create a SymbolicAddressSpace
     * @param space - Space to copy
     * @param prog - Program this space belongs to
     */
    public SymbolicAddressSpace(AddressSpace space, Program prog) {
        super(space, prog);
        System.loadLibrary("z3");
        exprs = new HashMap<Integer, Expr<BitVecSort>>();
        this.ctxt = null;
    }
    
    
    /**
     * Copy constructor to create a SymbolicAddressSpace
     * @param space - Space to copy
     * @param prog - Program this space belongs to
     * @param ctxt - Context that this space belongs to
     */
    public SymbolicAddressSpace(AddressSpace space, Program prog, Context ctxt) {
        super(space, prog);
        System.loadLibrary("z3");
        exprs = new HashMap<Integer, Expr<BitVecSort>>();
        this.ctxt = ctxt;
    }
    
    
    /**
     * Determine if an offset is symbolic.
     * @param offs - Offset to check.
     * @return true if there is a symbolic expression at offs.
     */
    public boolean isSymbolic(int offs) {
        return exprs.containsKey(offs);
    }
    
    
    /**
     * Create a new expression at an offset of the space.
     * @param offs - Offset into the space of the expression.
     * @param sz - Size of the bit vector
     * @return the expression at the offset
     */
    public Expr<BitVecSort> addExpr(int offs, int sz) {
        if(!exprs.containsKey(offs)) {
            String exprName = String.format("%s_0x%02x", super.getName(), offs);
            exprs.put(offs, ctxt.mkBVConst(exprName, sz));
        }
        return exprs.get(offs);
    }
    
    
    /**
     * Get an expression at an offset of the space.
     * @param offs - Offset into the space of the expression.
     * @return the expression at offs or null.
     */
    public Expr<BitVecSort> getExpr(int offs) {
        return exprs.get(offs);
    }
    
    
    /**
     * Update an expression at an offset
     * @param offs - Offset into the space of the expression.
     * @param expr - Expression to place at the offset.
     * @return true if updated successfully, false if nothing to update.
     */
    public void updateExpr(int offs, Expr<BitVecSort> expr) {
        exprs.put(offs, expr);
    }
    
    
    /**
     * Move an expression from one offset to another.
     * @param offsOld - Offset to move from.
     * @param offsNew - Offset to move to.
     * @param force - If true, any expression at the new offset is clobbered.
     * @return true if an expression was moved.
     */
    public boolean moveExpr(int offsOld, int offsNew, boolean force) {
        if(!exprs.containsKey(offsOld))
            return false;
        if(exprs.containsKey(offsNew) && !force)
            return false;
        exprs.put(offsNew, exprs.get(offsOld));
        exprs.remove(offsOld);
        return true;
    }
    
    
    /**
     * Delete an expression at an offset if there is one.
     * @param offs - Offset to delete from.
     */
    public void deleteExpr(int offs) {
        exprs.remove(offs);
    }
}
