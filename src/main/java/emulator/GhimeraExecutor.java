package emulator;


import emulator.StepResult.Status;
import ghidra.program.model.address.Address;
import ghidra.program.model.pcode.PcodeOp;
import ghidra.program.model.pcode.Varnode;


public interface GhimeraExecutor {
    /**
     * Perform emulation of from a start to an end.
     * @param start - Address to start from.
     * @param end - Target address for emulation
     * @return the next instruction, as determined by stepping.
     */
    public Status run(Address start, Address end);
    
    
    /**
     * Perform one step of pcode
     * @param pcode - Pcode to execute for the step.
     * @return the result of the step.
     */
    public StepResult step(PcodeOp pcode);
    
    
    /**
     * Convert a Varnode to a byte array, dependent on its type.
     * @param node - Varnode to convert.
     * @return the bytes of node.
     */
    public byte[] varnodeToBytes(Varnode node);
    
    
    /**
     * Write bytes to a Varnode, dependent on its type
     * @param node - Varnode to write to.
     * @param b - Bytes to write.
     */
    public void bytesToVarnode(Varnode node, byte[] b);
}
