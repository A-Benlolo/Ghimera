package emulator;

import java.util.HashMap;

import emulator.StepResult.Status;
import ghidra.program.model.address.Address;
import ghidra.program.model.address.AddressFactory;
import ghidra.program.model.address.AddressSpace;
import ghidra.program.model.lang.Endian;
import ghidra.program.model.listing.Instruction;
import ghidra.program.model.listing.Listing;
import ghidra.program.model.listing.Program;
import ghidra.program.model.pcode.PcodeOp;
import ghidra.program.model.pcode.Varnode;
import ghidra.util.Msg;
import space.ConcreteAddressSpace;
import space.GhimeraAddressSpace;
import utils.ByteFactory;


/**
 * A concrete emulator of Pcode, that tracks the concrete
 * values in memory spaces throughout.
 */
public class GhimeraConcreteExecutor implements GhimeraExecutor {
    
    protected Endian endian;
    protected HashMap<Long, byte[]> uniques;
    protected HashMap<Integer, GhimeraAddressSpace> spaces;
    protected Program program;
    
    
    public GhimeraConcreteExecutor(Program prog) {
        // Initialize a HashMap for unique Varnodes
        uniques = new HashMap<Long, byte[]>();
        
        // Set the endian based on the language of the program
        program = prog;
        endian = prog.getLanguage().isBigEndian() ? Endian.BIG : Endian.LITTLE;
        
        // Allocate buffers for "all" spaces
        spaces = new HashMap<Integer, GhimeraAddressSpace>();
        for(AddressSpace addrSpace : prog.getAddressFactory().getAllAddressSpaces()) {
            ConcreteAddressSpace space = new ConcreteAddressSpace(addrSpace, prog);
            spaces.put(space.getSpaceID(), space);
        }
    }
    
    
    // TODO: REMOVEME
    public void debugPrint() {
        for(GhimeraAddressSpace space : spaces.values()) {
            ConcreteAddressSpace cas = (ConcreteAddressSpace)space;
            if(cas.isRegisterSpace())
                cas.debugPrint();
        }
    }
    
    
    /**
     * TODO: Make an overload for no defined end
     * Perform emulation of from a start to an end.
     * @param start - Address to start from.
     * @param end - Target address for emulation
     * @return the next instruction, as determined by stepping.
     */
    public Status run(Address start, Address end) {
        // Localize program information
        Listing listing = program.getListing();
        AddressFactory addrFactory = program.getAddressFactory();
        
        // Seed the emulation loop
        Instruction insn = listing.getInstructionAt(start);
        if(insn == null) {
            Msg.error(this, "No instruction found at " + start.toString());
            return null;
        }
        StepResult result = new StepResult();
        
        // Work through the instructions
        do {
            // Step through the Pcode of the current instruction
            // This includes intra-instruction jumps, within pcode
            PcodeOp[] pcode = insn.getPcode();
            for(int i = 0; i < pcode.length; i++) {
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
            if(insn.getAddress().compareTo(end) == 0)
                break;
            
            // Get the next instruction by address order
            if(result.status == Status.FALLTHROUGH || result.status == Status.PCODE_JUMP)
                insn = insn.getNext();
            
        } while(insn != null);
        
        // Return the last instruction
        return result.status;
    }
    
    
    /**
     * Perform one step of Pcode
     * @param pcode
     * @return the next address to execute as a long.
     *         On 0, the fall through should be used.
     *         On negative, execution should halt.
     */
    public StepResult step(PcodeOp pcode) {
        Msg.debug(this, String.format("(%d) %s", pcode.getOpcode(), pcode.toString()));
        switch(pcode.getOpcode()) {
        case PcodeOp.BOOL_AND:
            ghimera_boolAnd(pcode.getOutput(), pcode.getInput(0), pcode.getInput(1));
            break;
        case PcodeOp.BOOL_NEGATE:
            ghimera_boolNegate(pcode.getOutput(), pcode.getInput(0));
            break;
            
        case PcodeOp.BRANCH:
            return ghimera_branch(pcode.getInput(0));
        case PcodeOp.BRANCHIND:
            return ghimera_branchid(pcode.getInput(0));
        case PcodeOp.CBRANCH:
            return ghimera_cbranch(pcode.getInput(0), pcode.getInput(1));
            
        case PcodeOp.CALLOTHER:
            break;
            
        case PcodeOp.COPY:
            ghimera_copy(pcode.getOutput(), pcode.getInput(0));
            break;
        
        case PcodeOp.INT_ADD:
            ghimera_intAdd(pcode.getOutput(), pcode.getInput(0), pcode.getInput(1));
            break;
        case PcodeOp.INT_AND:
            ghimera_intAnd(pcode.getOutput(), pcode.getInput(0), pcode.getInput(1));
            break;
        case PcodeOp.INT_EQUAL:
            ghimera_intEqual(pcode.getOutput(), pcode.getInput(0), pcode.getInput(1));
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
            
        case PcodeOp.RETURN:
            return new StepResult();
            
        default:
            Msg.error(this, String.format("Unsupported opcode: %d", pcode.getOpcode()));
            return new StepResult();
        }
        
        return new StepResult(Status.FALLTHROUGH, 0);
    }
    
    
    /**
     * Convert a Varnode to a byte array, dependent on its type.
     * @param node - Varnode to convert.
     * @return the bytes of node.
     */
    public byte[] varnodeToBytes(Varnode node) {
        if(node.isRegister()) {
            GhimeraAddressSpace space = spaces.get(node.getSpace());
            if(space == null)
                throw new IllegalArgumentException("Attempting to read from non-tracked space " + node.getSpace());
            return space.extractBytes((int)node.getOffset(), node.getSize());
        }
        
        else if(node.isConstant()) {
            switch(node.getSize()) {
            case 1:
                return ByteFactory.fromByte((byte)node.getOffset(), endian);
            case 2:
                return ByteFactory.fromShort((short)node.getOffset(), endian);
            case 4:
                return ByteFactory.fromInt((int)node.getOffset(), endian);
            case 8:
                return ByteFactory.fromLong(node.getOffset(), endian);
            default:
                throw new IllegalArgumentException("Unsupported constant size");
            }
        }
        
        else if(node.isUnique()) {
            if(uniques.containsKey(node.getOffset()))
                return uniques.get(node.getOffset());
            throw new IllegalArgumentException("Attempted to read undefined unique");
        }
        
        // TODO: Handle isAddress (is in memory space)
        
        else
            throw new IllegalArgumentException("Attempted to read from non-register, non-unique, space");
    }
    
    
    /**
     * Write bytes to a Varnode, dependent on its type
     * @param node - Varnode to write to.
     * @param b - Bytes to write.
     */
    public void bytesToVarnode(Varnode node, byte[] b) {
        // Register out
        if(node.isRegister()) {
            GhimeraAddressSpace space = spaces.get(node.getSpace());
            if(space == null) 
                throw new IllegalArgumentException("Attempting to write to non-tracked space " + node.getSpace());
            space.writeBytes((int)node.getOffset(), b);
        }
        
        // Unique out
        else if(node.isUnique())
            uniques.put(node.getOffset(), b);
        
        // TODO: Handle isAddress (is in memory space)
        
        // Unsupported out
        else
            throw new IllegalArgumentException("Attempted to write to non-register, non-unique, space");
    }
    
    
    /** BOOL_AND Implementation (out = x & y) */
    protected void ghimera_boolAnd(Varnode out, Varnode x, Varnode y) {
        ghimera_intAnd(out, x, y);
    }
    
    
    /** BOOL_NEGATE Implementation (out = !x) **/
    protected void ghimera_boolNegate(Varnode out, Varnode x) {
        if(varnodeToBytes(x)[0] == 0)
            bytesToVarnode(out, new byte[] {1});
        else
            bytesToVarnode(out, new byte[] {0});
    }
    
    
    /** BRANCH Implementation */
    protected StepResult ghimera_branch(Varnode dst) {
        switch(dst.getSize()) {
        case 1:
            return new StepResult(Status.PCODE_JUMP, ByteFactory.toByte(varnodeToBytes(dst), endian));
        case 2:
            return new StepResult(Status.PCODE_JUMP, ByteFactory.toShort(varnodeToBytes(dst), endian));
        case 4:
            return new StepResult(Status.PCODE_JUMP, ByteFactory.toInt(varnodeToBytes(dst), endian));
        case 8:
            return new StepResult(Status.PCODE_JUMP, ByteFactory.toLong(varnodeToBytes(dst), endian));
        }
        throw new IllegalArgumentException("Unsupported BRANCH destination size");
    }
    
    
    /** BRANCHIND Implementation */
    protected StepResult ghimera_branchid(Varnode dst) {
        switch(dst.getSize()) {
        case 1:
            return new StepResult(Status.ADDRESS_JUMP, ByteFactory.toByte(varnodeToBytes(dst), endian));
        case 2:
            return new StepResult(Status.ADDRESS_JUMP, ByteFactory.toShort(varnodeToBytes(dst), endian));
        case 4:
            return new StepResult(Status.ADDRESS_JUMP, ByteFactory.toInt(varnodeToBytes(dst), endian));
        case 8:
            return new StepResult(Status.ADDRESS_JUMP, ByteFactory.toLong(varnodeToBytes(dst), endian));
        }
        throw new IllegalArgumentException("Unsupported BRANCHID destination size");
    }
    
    
    /** CRBANCH Implementation */
    protected StepResult ghimera_cbranch(Varnode dst, Varnode cond) {
        byte[] flag = varnodeToBytes(cond);
        
        Msg.debug(this, "Flag is " + flag[0]);
        
        if(flag[0] == 0)
            return new StepResult(Status.FALLTHROUGH, 0);
        
        switch(dst.getSize()) {
        case 1:
            return new StepResult(Status.PCODE_JUMP, ByteFactory.toByte(varnodeToBytes(dst), endian));
        case 2:
            return new StepResult(Status.PCODE_JUMP, ByteFactory.toShort(varnodeToBytes(dst), endian));
        case 4:
            return new StepResult(Status.PCODE_JUMP, ByteFactory.toInt(varnodeToBytes(dst), endian));
        case 8:
            return new StepResult(Status.PCODE_JUMP, ByteFactory.toLong(varnodeToBytes(dst), endian));
        }
        throw new IllegalArgumentException("Unsupported CBRANCH destination size");
    }
    
    
    /** COPY Implementation (out = in) */
    protected void ghimera_copy(Varnode out, Varnode in) {
        bytesToVarnode(out, varnodeToBytes(in));
    }
    
    
    /** INT_ADD Implementation (out = x + y) */
    protected void ghimera_intAdd(Varnode out, Varnode x, Varnode y) {
        byte[] sum = ByteFactory.add(varnodeToBytes(x), varnodeToBytes(y), endian);
        bytesToVarnode(out, sum);
    }
    
    
    /** INT_AND Implementation (out = x & y) */
    protected void ghimera_intAnd(Varnode out, Varnode x, Varnode y) {
        byte[] and = ByteFactory.and(varnodeToBytes(x), varnodeToBytes(y), endian);
        bytesToVarnode(out, and);
    }
    
    
    /** INT_EQUAL Implementation (out = x == y */
    protected void ghimera_intEqual(Varnode out, Varnode x, Varnode y) {
        if(ByteFactory.equal(varnodeToBytes(x), varnodeToBytes(y)))
            bytesToVarnode(out, new byte[] {1});
        else
            bytesToVarnode(out, new byte[] {0});
    }
    
    
    /** INT_LEFT Implementation (out = in << x */
    protected void ghimera_intLeft(Varnode out, Varnode in, Varnode x) {
        byte[] shl = ByteFactory.shl(varnodeToBytes(in), x.getSize(), endian);
        bytesToVarnode(out, shl);
    }
    
    
    /** INT_OR Implementation (out = x | y) */
    protected void ghimera_intOr(Varnode out, Varnode x, Varnode y) {
        byte[] or = ByteFactory.or(varnodeToBytes(x), varnodeToBytes(y), endian);
        bytesToVarnode(out, or);
    }
    
    
    /** INT_RIGHT Implementation (out = in >> x) */
    protected void ghimera_intRight(Varnode out, Varnode in, Varnode x) {
        byte[] shr = ByteFactory.shr(varnodeToBytes(in), x.getSize(), endian);
        bytesToVarnode(out, shr);
    }
    
    
    /** INT_SUB Implementation (out = x - y) */
    protected void ghimera_intSub(Varnode out, Varnode x, Varnode y) {
        byte[] diff = ByteFactory.subtract(varnodeToBytes(x), varnodeToBytes(y), endian);
        bytesToVarnode(out, diff);
    }
    
    
    /** INT_XOR Implementation (out = x ^ y) */
    protected void ghimera_intXor(Varnode out, Varnode x, Varnode y) {
        byte[] xor = ByteFactory.xor(varnodeToBytes(x), varnodeToBytes(y), endian);
        bytesToVarnode(out, xor);
    }
}
