package emulator;

import ghidra.program.model.address.Address;
import ghidra.program.model.address.AddressFactory;
import ghidra.program.model.address.AddressSpace;
import ghidra.program.model.lang.Register;
import ghidra.program.model.listing.Instruction;
import ghidra.program.model.listing.Listing;
import ghidra.program.model.listing.Program;
import ghidra.program.model.pcode.PcodeOp;
import ghidra.program.model.pcode.Varnode;
import ghidra.util.Msg;
import space.GhimeraAddressSpace;
import space.SymbolicAddressSpace;
import tableconstraint.Constraint;
import tableregister.RegisterTableRow;
import utils.ByteFactory;

import java.util.Collection;

import com.microsoft.z3.*;

import emulator.StepResult.Status;


/**
 * A symbolic executor of Pcode, that solves for constraints
 * defined during emulation.
 */
public class GhimeraSymbolicExecutor extends GhimeraConcreteExecutor {
    @FunctionalInterface
    interface BinaryOperation {
        Expr<BitVecSort> apply(Expr<BitVecSort> x, Expr<BitVecSort> y);
    }
    
    @FunctionalInterface
    interface BoolOperation {
        Expr<BoolSort> apply(Expr<BitVecSort> x, Expr<BitVecSort> y);
    }
    
    
    Context ctxt;
    
    
    public GhimeraSymbolicExecutor(Program prog) {
        // Allow concrete to setup endian and unique map
        super(prog);
        
        // Clear the concrete spaces
        spaces.clear();
        
        // Allocate symbolic spaces for "all" spaces
        ctxt = new Context();
        for(AddressSpace addrSpace : prog.getAddressFactory().getAllAddressSpaces()) {
            SymbolicAddressSpace space = new SymbolicAddressSpace(addrSpace, prog, ctxt);
            spaces.put(space.getSpaceID(), space);
        }
        
        // Attempt to load z3, throwing an exception if not found
        System.loadLibrary("z3");
    }
    
    
    /**
     * Perform symbolic execution of a straight code block to solve for a variable
     * @param start - Address to start from.
     * @param end - Last possible address to stop at.
     * @return the next address, as determined by stepping.
     */
//    @Override
//    public long run(Address start, Address end) {
//        // Localize program information
//        Listing listing = program.getListing();
//        AddressFactory addrFactory = program.getAddressFactory();
//        
//        // Seed the execution loop
//        Instruction curr = listing.getInstructionAt(start);
//        if(curr == null) {
//            Msg.error(this, "No instruction found at " + start.toString());
//            return -1;
//        }
//        long next = 0;
//        
//        // Mark all general-purpose and scratch registers as symbolic
//        // TODO: This is specific to KataVM, so change it
//        SymbolicAddressSpace symRegs = null;
//        for(GhimeraAddressSpace space : spaces.values()) {
//            if(space.isRegisterSpace()) {
//                symRegs = (SymbolicAddressSpace)space;
//                for(int i = 0; i < 8; i++)
//                    symRegs.addExpr(i * 4, 32);
//                break;
//            }
//        }
//        
//        // Perform symbolic execution (no forking, because there are no forks)
//        while(next >= 0 && curr != null && curr.getAddress().compareTo(end) <= 0) {
//            Msg.debug(this, curr.toString());
//            for(PcodeOp pcode : curr.getPcode()) {
//                next = step(pcode);
//                if(next < 0) break;
//                debugPrint();
//            }
//            if(next == 0)
//                curr = curr.getNext();
//            else {
//                Address nextAddr = addrFactory.getAddress(String.format("%x", next));
//                curr = listing.getInstructionAt(nextAddr);
//            }
//        }
//        
//        // Get the register expressions (which may be null)
//        Expr<BitVecSort> r2 = symRegs.getExpr(2 * 4);
//        
//        // Assert a solution
//        Solver solver = ctxt.mkSolver();
//        solver.add(new BoolExpr[] { ctxt.mkBVUGT(r2, ctxt.mkBV(0x6ce7082d, 32))});
//        if(solver.check() == Status.SATISFIABLE)
//            Msg.info(this, "Solution: \n" + solver.getModel());
//        else
//            Msg.info(this, "Unsatisfiable");
//        
//        // Return the last status
//        return next;
//    }
    
    
    /**
     * 
     * @param regs
     * @param start
     * @param target
     * @param maxVisits
     * @param maxDepth
     * @param cnstr
     * @return
     */
    public StepResult.Status run(Collection<RegisterTableRow> regs, Address start, Address target, int maxVisits, int maxDepth, Constraint cnstr) {
        // Localize program information
        Listing listing = program.getListing();
        AddressFactory addrFactory = program.getAddressFactory();
        
        // Find the symbolic address space for registers
        // TODO: This is may be specific to KataVM
        SymbolicAddressSpace symRegs = null;
        for(GhimeraAddressSpace space : spaces.values()) {
            if(space.isRegisterSpace()) {
                symRegs = (SymbolicAddressSpace)space;
                break;
            }
        }
        if(symRegs == null) {
            Msg.error(this, "Failed to find register space");
            return StepResult.Status.ERROR;
        }
        
        // Symbolize and concretize as requested
        for(RegisterTableRow row : regs) {
            Register r = row.getKey();
            if(row.isConcrete()) {
                switch(r.getBitLength()) {
                case 8:
                    symRegs.write(r.getOffset(), row.getByteValue());
                    break;
                case 16:
                    symRegs.write(r.getOffset(), row.getShortValue());
                    break;
                case 32:
                    symRegs.write(r.getOffset(), row.getIntValue());
                    break;
                case 65:
                    symRegs.write(r.getOffset(), row.getLongValue());
                    break;
                default:
                    Msg.warn(this, "Ignoring concrete request for " + r.getName());
                }
            }
            else
                symRegs.addExpr(r.getOffset(), r.getBitLength());
        }
        
        // Seed the execution loop
        Instruction insn = listing.getInstructionAt(start);
        if(insn == null) {
            Msg.error(this, "No instruction found at " + start.toString());
            return StepResult.Status.ERROR;
        }
        StepResult result = new StepResult();
        
        // Work through the instructions
        do {
            // Step through the Pcode of the current instruction
            // This includes intra-instruction jumps, within pcode
            PcodeOp[] pcode = insn.getPcode();
            for(int i = 0; i < pcode.length; i++) {
                Msg.debug(this, insn.getAddressString(false, true) + ": (" + pcode[i].getOpcode() + ") " + pcode[i].toString());
                result = step(pcode[i]);
                
                if(result.status == Status.PCODE_JUMP) {
                    i += result.value - 1;
                }
                
                else if(result.status == Status.ADDRESS_JUMP) {
                    Address nextAddr = addrFactory.getAddress(String.format("%x", result.value));
                    insn = listing.getInstructionAt(nextAddr);
                    break;
                }
            }
            
            // Early break from status
            if(result.status == Status.ERROR || result.status == Status.FINISH)
                break;
            
            // Early break from reaching target
            if(insn.getAddress().compareTo(target) == 0)
                break;
            
            // Get the next instruction by address order
            if(result.status == Status.FALLTHROUGH || result.status == Status.PCODE_JUMP)
                insn = insn.getNext();
            
        } while(insn != null);
        
        // Assert a solution
        Msg.info(this, "Execution complete. Solving...");
        Solver solver = ctxt.mkSolver();
        solver.add(new BoolExpr[] { cnstr.getExpr(ctxt, symRegs) } );
        if(solver.check() == com.microsoft.z3.Status.SATISFIABLE)
            Msg.info(this, "Solution: \n" + solver.getModel());
        else
            Msg.info(this, "Unsatisfiable");
        
        // Return the last status
        return result.status;
    }
    
    
    /**
     * Perform one step of Pcode
     * @param pcode
     * @return the next address to execute as a long.
     *         On 0, the fall through should be used.
     *         On negative, execution should halt.
     */
    @Override
    public StepResult step(PcodeOp pcode) {
        switch(pcode.getOpcode()) {
        case PcodeOp.COPY:
            ghimera_copy(pcode.getOutput(), pcode.getInput(0));
            break;
            
        case PcodeOp.INT_ADD:
            ghimera_intAdd(pcode.getOutput(), pcode.getInput(0), pcode.getInput(1));
            break;
        case PcodeOp.INT_AND:
            ghimera_intAnd(pcode.getOutput(), pcode.getInput(0), pcode.getInput(1));
            break;
        case PcodeOp.INT_LEFT:
            ghimera_intLeft(pcode.getOutput(), pcode.getInput(0), pcode.getInput(1));
            break;
        case PcodeOp.INT_OR:
            ghimera_intOr(pcode.getOutput(), pcode.getInput(0), pcode.getInput(1));
            break;
        case PcodeOp.INT_RIGHT:
            ghimera_intRight(pcode.getOutput(), pcode.getInput(0), pcode.getInput(1));
            break;
        case PcodeOp.INT_SUB:
            ghimera_intSub(pcode.getOutput(), pcode.getInput(0), pcode.getInput(1));
            break;
        case PcodeOp.INT_XOR:
            ghimera_intXor(pcode.getOutput(), pcode.getInput(0), pcode.getInput(1));
            break;
            
        default:
            return super.step(pcode);
        }
        return new StepResult(Status.FALLTHROUGH, 0);
    }
    
    
    /** COPY Implementation (out = in) */
    @Override
    protected void ghimera_copy(Varnode out, Varnode in) {
        SymbolicAddressSpace outSpace = (SymbolicAddressSpace)spaces.get(out.getSpace());
        if(outSpace == null)
            throw new IllegalArgumentException("Attempting to defer to non-tracked space " + out.getSpace());
        SymbolicAddressSpace inSpace = (SymbolicAddressSpace)spaces.get(in.getSpace());
        if(inSpace == null)
            throw new IllegalArgumentException("Attempting to defer to non-tracked space " + in.getSpace());
        boolean inIsSymbolic = inSpace.isSymbolic((int)in.getOffset());

        if(!inIsSymbolic) {
            outSpace.deleteExpr((int)out.getOffset());
            super.ghimera_copy(out, in);
        }
        
        else {
            Expr<BitVecSort> inExpr = inSpace.getExpr((int)in.getOffset());
            outSpace.updateExpr((int)out.getOffset(), inExpr);
        }
    }
    
    
    /** INT_ADD Implementation (out = x + y) */
    @Override
    protected void ghimera_intAdd(Varnode out, Varnode x, Varnode y) {
        if(!performBinOp(ctxt::mkBVAdd, out, x, y)) {
            SymbolicAddressSpace outSpace = (SymbolicAddressSpace)spaces.get(out.getSpace());
            if(outSpace == null)
                throw new IllegalArgumentException("Attempting to write to non-tracked space " + out.getSpace());
            outSpace.deleteExpr((int)out.getOffset());
            super.ghimera_intAdd(out, x, y);
        }
    }
    
    
    /** INT_AND Implementation (out = x & y) */
    @Override
    protected void ghimera_intAnd(Varnode out, Varnode x, Varnode y) {
        if(!performBinOp(ctxt::mkBVAND, out, x, y)) {
            SymbolicAddressSpace outSpace = (SymbolicAddressSpace)spaces.get(out.getSpace());
            if(outSpace == null)
                throw new IllegalArgumentException("Attempting to write to non-tracked space " + out.getSpace());
            outSpace.deleteExpr((int)out.getOffset());
            super.ghimera_intAnd(out, x, y);
        }
    }
    
    
    /** INT_LEFT Implementation (out = x << y) */
    @Override
    protected void ghimera_intLeft(Varnode out, Varnode x, Varnode y) {
        if(!performBinOp(ctxt::mkBVSHL, out, x, y)) {
            SymbolicAddressSpace outSpace = (SymbolicAddressSpace)spaces.get(out.getSpace());
            if(outSpace == null)
                throw new IllegalArgumentException("Attempting to write to non-tracked space " + out.getSpace());
            outSpace.deleteExpr((int)out.getOffset());
            super.ghimera_intLeft(out, x, y);
        }
    }
    
    
    /** INT_OR Implementation (out = x | y) */
    @Override
    protected void ghimera_intOr(Varnode out, Varnode x, Varnode y) {
        if(!performBinOp(ctxt::mkBVOR, out, x, y)) {
            SymbolicAddressSpace outSpace = (SymbolicAddressSpace)spaces.get(out.getSpace());
            if(outSpace == null)
                throw new IllegalArgumentException("Attempting to write to non-tracked space " + out.getSpace());
            outSpace.deleteExpr((int)out.getOffset());
            super.ghimera_intOr(out, x, y);
        }
    }
    
    
    /** INT_RIGHT Implementation (out = x >> y) */
    @Override
    protected void ghimera_intRight(Varnode out, Varnode x, Varnode y) {
        if(!performBinOp(ctxt::mkBVLSHR, out, x, y)) {
            SymbolicAddressSpace outSpace = (SymbolicAddressSpace)spaces.get(out.getSpace());
            if(outSpace == null)
                throw new IllegalArgumentException("Attempting to write to non-tracked space " + out.getSpace());
            outSpace.deleteExpr((int)out.getOffset());
            super.ghimera_intRight(out, x, y);
        }
    }
    
    
    /** INT_SUB Implementation (out = x - y) */
    @Override
    protected void ghimera_intSub(Varnode out, Varnode x, Varnode y) {
        if(!performBinOp(ctxt::mkBVSub, out, x, y)) {
            SymbolicAddressSpace outSpace = (SymbolicAddressSpace)spaces.get(out.getSpace());
            if(outSpace == null)
                throw new IllegalArgumentException("Attempting to write to non-tracked space " + out.getSpace());
            outSpace.deleteExpr((int)out.getOffset());
            super.ghimera_intSub(out, x, y);
        }
    }
    
    
    /** INT_XOR Implementation (out = x ^ y) */
    @Override
    protected void ghimera_intXor(Varnode out, Varnode x, Varnode y) {
        if(!performBinOp(ctxt::mkBVXOR, out, x, y)) {
            SymbolicAddressSpace outSpace = (SymbolicAddressSpace)spaces.get(out.getSpace());
            if(outSpace == null)
                throw new IllegalArgumentException("Attempting to write to non-tracked space " + out.getSpace());
            outSpace.deleteExpr((int)out.getOffset());
            super.ghimera_intXor(out, x, y);
        }
    }
    
    
    /**
     * Perform a binary operation in a symbolic context
     * @param op - Binary operation to perform
     * @param out - Varnode to store the result in
     * @param x - Varnode input 1
     * @param y - Varnode input 2
     * @return true if in symbolic context, false if entirely in concrete context
     */
    private boolean performBinOp(BinaryOperation op, Varnode out, Varnode x, Varnode y) {
        SymbolicAddressSpace outSpace = (SymbolicAddressSpace)spaces.get(out.getSpace());
        if(outSpace == null)
            throw new IllegalArgumentException("Attempting to deref non-tracked space " + out.getSpace());
        SymbolicAddressSpace xSpace = (SymbolicAddressSpace)spaces.get(x.getSpace());
        if(xSpace == null)
            throw new IllegalArgumentException("Attempting to deref non-tracked space " + x.getSpace());
        SymbolicAddressSpace ySpace = (SymbolicAddressSpace)spaces.get(y.getSpace());
        if(ySpace == null)
            throw new IllegalArgumentException("Attempting to deref non-tracked space " + y.getSpace());
        
        boolean xIsSymbolic = xSpace.isSymbolic((int)x.getOffset());
        boolean yIsSymbolic = ySpace.isSymbolic((int)y.getOffset());
        if(!xIsSymbolic && !yIsSymbolic)
            return false;
        
        Expr<BitVecSort> xExpr = xSpace.getExpr((int)x.getOffset());
        if(xExpr == null) {
            switch(x.getSize()) {
            case 1: xExpr = ctxt.mkBV(ByteFactory.toByte(varnodeToBytes(x), endian), 8);
                break;
            case 2: xExpr = ctxt.mkBV(ByteFactory.toShort(varnodeToBytes(x), endian), 16);
                break;
            case 4: xExpr = ctxt.mkBV(ByteFactory.toInt(varnodeToBytes(x), endian), 32);
                break;
            case 8: xExpr = ctxt.mkBV(ByteFactory.toLong(varnodeToBytes(x), endian), 64);
                break;
            default:
                throw new IllegalArgumentException("Unsupported constant size");
            }
        }
        
        Expr<BitVecSort> yExpr = ySpace.getExpr((int)y.getOffset());
        if(yExpr == null) {
            switch(y.getSize()) {
            case 1: yExpr = ctxt.mkBV(ByteFactory.toByte(varnodeToBytes(y), endian), xExpr.getSort().getSize());
                break;
            case 2: yExpr = ctxt.mkBV(ByteFactory.toShort(varnodeToBytes(y), endian), xExpr.getSort().getSize());
                break;
            case 4: yExpr = ctxt.mkBV(ByteFactory.toInt(varnodeToBytes(y), endian), xExpr.getSort().getSize());
                break;
            case 8: yExpr = ctxt.mkBV(ByteFactory.toLong(varnodeToBytes(y), endian), xExpr.getSort().getSize());
                break;
            default:
                throw new IllegalArgumentException("Unsupported constant size");
            }
        }

        Expr<BitVecSort> result = op.apply(xExpr, yExpr);
        outSpace.updateExpr((int)out.getOffset(), result);
        return true;
    }
}
