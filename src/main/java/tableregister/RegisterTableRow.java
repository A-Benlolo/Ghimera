package tableregister;

import ghidra.program.model.lang.Register;

public class RegisterTableRow {
    private Register key;
    private boolean isConcrete;
    private String value;

    public RegisterTableRow(Register key) {
        this.key = key;
        this.isConcrete = false;
        this.value = "";
    }

    public Register getKey() {
        return key;
    }

    public boolean isConcrete() {
        return isConcrete;
    }

    public void setConcrete(boolean isConcrete) {
        this.isConcrete = isConcrete;
    }

    public String getValue() {
        return value;
    }

    public void setValue(String value) {
        this.value = value;
    }
    
    public byte getByteValue() {
        String v = value.toLowerCase();
        if(v.startsWith("0x"))
            return Byte.parseByte(v.substring(2), 16);
        else if(v.startsWith("0b"))
            return Byte.parseByte(v.substring(2), 2);
        else
            return Byte.parseByte(v);
    }
    
    public short getShortValue() {
        String v = value.toLowerCase();
        if(v.startsWith("0x"))
            return Short.parseShort(v.substring(2), 16);
        else if(v.startsWith("0b"))
            return Short.parseShort(v.substring(2), 2);
        else
            return Short.parseShort(v);
    }
    
    public int getIntValue() {
        String v = value.toLowerCase();
        if(v.startsWith("0x"))
            return Integer.parseUnsignedInt(v.substring(2), 16);
        else if(v.startsWith("0b"))
            return Integer.parseUnsignedInt(v.substring(2), 2);
        else
            return Integer.parseUnsignedInt(v);
    }
    
    public long getLongValue() {
        String v = value.toLowerCase();
        if(v.startsWith("0x"))
            return Long.parseUnsignedLong(v.substring(2), 16);
        else if(v.startsWith("0b"))
            return Long.parseUnsignedLong(v.substring(2), 2);
        else
            return Long.parseUnsignedLong(v);
    }
}
