package space;

import ghidra.program.model.address.AddressSpace;
import ghidra.program.model.address.GenericAddressSpace;
import ghidra.program.model.lang.Endian;
import ghidra.program.model.listing.Program;
import ghidra.util.Msg;
import utils.ByteFactory;

/**
 * An extension to GenericAddressSpace with allocated memory.
 * The space can be written to or read from.
 */
public class ConcreteAddressSpace extends GenericAddressSpace implements GhimeraAddressSpace {
    // Class members
    private byte[] bytes;
    private Endian endian;
    
    /**
     * Alternate constructor to create a ConcreteAddressSpace
     * @param name - Name of the space.
     * @param size - Number of bits required to represent the largest address in the space.
     * @param type - Type of the space
     * @param unique - Unique id for this space.
     */
    public ConcreteAddressSpace(String name, int size, int type, int unique) {
        super(name, size, 1, type, unique);
        allocateBytes();
        endian = Endian.LITTLE;
    }
    

    /**
     * Copy constructor to create a ConcreteAddressSpace
     * @param space - Space to copy
     * @param prog - Program this space belongs to
     */
    public ConcreteAddressSpace(AddressSpace space, Program prog) {
        this(space.getName(), space.getSize(), space.getType(), space.getUnique());
        endian = prog.getLanguage().isBigEndian() ? Endian.BIG : Endian.LITTLE;
    }
    
    
    /**
     * Allocate new bytes for the space
     */
    public void allocateBytes() {
        bytes = new byte[0x1000];
    }
    
    
    /**
     * Extract bytes from the space, ignoring endian.
     * @param offs - Offset into the space to begin extraction.
     * @param len - Number of bytes to extract.
     * @return the extract bytes, ignoring endian.
     */
    public byte[] extractBytes(int offs, int len) {
        // Sanity check the request
        if(offs + len > bytes.length) {
            throw new IllegalAccessError("Attempting to extract out of bounds for space. ( "
                    + offs + " + " + len + " > " + bytes.length + ")");
        }
        
        // Extract and return
        byte[] data = new byte[len];
        for(int i = 0; i < len; i++)
            data[i] = bytes[offs + i];
        return data;
    }
    
    
    /**
     * Write bytes into the space, ignoring endian.
     * @param offs - Offset to begin writing.
     * @param x - Bytes to write.
     */
    public void writeBytes(int offs, byte[] x) {
        // Sanity check the request
        if(offs + x.length > bytes.length) {
            throw new IllegalAccessError("Attempting to write out of bounds for space. ( "
                    + offs + " + " + x.length + " > " + bytes.length + ")");
        }
        
        // Perform the write
        for(int i = 0; i < x.length; i++)
            bytes[offs + i] = x[i];
    }
    
    
    /**
     * Write a long into the space, respecting endian
     * @param offs - Offset to begin writing.
     * @param x - Bytes to write.
     */
    public void write(int offs, long x) {
        writeBytes(offs, ByteFactory.fromLong(x, endian));
    }
    
    /**
     * Write an int into the space, respecting endian
     * @param offs - Offset to begin writing.
     * @param x - Bytes to write.
     */
    public void write(int offs, int x) {
        writeBytes(offs, ByteFactory.fromInt(x, endian));
    }
    

    /**
     * Write a short into the space, respecting endian
     * @param offs - Offset to begin writing.
     * @param x - Bytes to write.
     */
    public void write(int offs, short x) {
        writeBytes(offs, ByteFactory.fromShort(x, endian));
    }
    
    
    /**
     * Write a byte into the space, respecting endian
     * @param offs - Offset to begin writing.
     * @param x - Bytes to write.
     */
    public void write(int offs, byte x) {
        writeBytes(offs, ByteFactory.fromByte(x, endian));
    }
    
    // TODO: REMOVEME
    public void debugPrint() {
        StringBuilder sb = new StringBuilder(20 + 4);
        for(int i = 0; i < 4; i++)
            sb.append(String.format("%02x%02x%02x%02x ", bytes[i*4+0], bytes[i*4+1], bytes[i*4+2], bytes[i*4+3]));
        sb.append(String.format("%02x%02x%02x%02x", bytes[32],bytes[33],bytes[34],bytes[35]));
        Msg.debug(this, sb.toString());
    }
}
