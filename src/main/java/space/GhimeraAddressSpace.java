package space;

import ghidra.program.model.address.AddressSpace;

public interface GhimeraAddressSpace extends AddressSpace {
    /**
     * Allocate new bytes for the space
     */
    public void allocateBytes();
    
    
    /**
     * Extract bytes from the space, ignoring endian.
     * @param offs - Offset into the space to begin extraction.
     * @param len - Number of bytes to extract.
     * @return the extract bytes, ignoring endian.
     */
    public byte[] extractBytes(int offs, int len);
    
    
    /**
     * Write bytes into the space, ignoring endian.
     * @param offs - Offset to begin writing.
     * @param x - Bytes to write.
     */
    public void writeBytes(int offs, byte[] x);
    
    
    /**
     * Write a long into the space, respecting endian
     * @param offs - Offset to begin writing.
     * @param x - Bytes to write.
     */
    public void write(int offs, long x);
    
    /**
     * Write an int into the space, respecting endian
     * @param offs - Offset to begin writing.
     * @param x - Bytes to write.
     */
    public void write(int offs, int x);
    

    /**
     * Write a short into the space, respecting endian
     * @param offs - Offset to begin writing.
     * @param x - Bytes to write.
     */
    public void write(int offs, short x);
    
    
    /**
     * Write a byte into the space, respecting endian
     * @param offs - Offset to begin writing.
     * @param x - Bytes to write.
     */
    public void write(int offs, byte x);
}
