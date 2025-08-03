package utils;


import java.nio.ByteBuffer;
import java.nio.ByteOrder;

import ghidra.program.model.lang.Endian;


public class ByteFactory {
    public static byte[] fromByte(byte x, Endian e) {
        byte[] b = new byte[] {x};
        return b;
    }
    
    
    public static byte[] fromShort(short x, Endian e) {
        byte[] b = new byte[2];    
        short mask;
        
        switch(e) {
        case Endian.LITTLE:
            mask = 0xFF;
            for(int i = 0; i < b.length; i++) {
                b[i] = (byte)((x & mask) >> (8 * i));
                mask <<= 8;
            }
            break;
        case Endian.BIG:
            mask = (short)0xFF00;
            for(int i = 0; i < b.length; i++) {
                b[i] = (byte)((x & mask) >> (8 * (b.length - i - 1)));
                mask >>= 8;
            }
            break;
        }
        
        return b;
    }
    
    
    public static byte[] fromInt(int x, Endian e) {
        byte[] b = new byte[4];    
        int mask;
        
        switch(e) {
        case Endian.LITTLE:
            mask = 0xFF;
            for(int i = 0; i < b.length; i++) {
                b[i] = (byte)((x & mask) >> (8 * i));
                mask <<= 8;
            }
            break;
        case Endian.BIG:
            mask = 0xFF000000;
            for(int i = 0; i < b.length; i++) {
                b[i] = (byte)((x & mask) >> (8 * (b.length - i - 1)));
                mask >>= 8;
            }
            break;
        }
        
        return b;
    }
    
    
    public static byte[] fromLong(long x, Endian e) {
        byte[] b = new byte[8];    
        long mask;
        
        switch(e) {
        case Endian.LITTLE:
            mask = 0xFF;
            for(int i = 0; i < b.length; i++) {
                b[i] = (byte)((x & mask) >> (8 * i));
                mask <<= 8;
            }
            break;
        case Endian.BIG:
            mask = 0xFF00000000000000l;
            for(int i = 0; i < b.length; i++) {
                b[i] = (byte)((x & mask) >> (8 * (b.length - i - 1)));
                mask >>= 8;
            }
            break;
        }
        
        return b;
    }
    
    
    public static long toLong(byte[] b, Endian e) {
        ByteBuffer buf = ByteBuffer.wrap(b);
        switch(e) {
        case Endian.LITTLE:
            buf.order(ByteOrder.LITTLE_ENDIAN);
            break;
        case Endian.BIG:
            buf.order(ByteOrder.BIG_ENDIAN);
            break;
        }
        return buf.getLong();
    }
    
    
    public static int toInt(byte[] b, Endian e) {
        ByteBuffer buf = ByteBuffer.wrap(b);
        switch(e) {
        case Endian.LITTLE:
            buf.order(ByteOrder.LITTLE_ENDIAN);
            break;
        case Endian.BIG:
            buf.order(ByteOrder.BIG_ENDIAN);
            break;
        }
        return buf.getInt();
    }
    
    
    public static short toShort(byte[] b, Endian e) {
        ByteBuffer buf = ByteBuffer.wrap(b);
        switch(e) {
        case Endian.LITTLE:
            buf.order(ByteOrder.LITTLE_ENDIAN);
            break;
        case Endian.BIG:
            buf.order(ByteOrder.BIG_ENDIAN);
            break;
        }
        return buf.getShort();
    }
    
    
    public static byte toByte(byte[] b, Endian e) {
        if(b.length == 0)
            return 0;
        return b[0];
    }
    
    
    public static byte[] subtract(byte[] x, byte[] y, Endian e) {
        switch(e) {
        case Endian.LITTLE: return subtractLE(x, y);
        case Endian.BIG: return subtractBE(x, y);
        }
        return new byte[0];
    }
    
    
    public static boolean equal(byte[] x, byte[] y) {
        if(x.length != y.length)
            return false;
        for(int i = 0; i < x.length; i++)
            if(x[i] != y[i])
                return false;
        return true;
    }
    
    
    public static byte[] add(byte[] x, byte[] y, Endian e) {
        switch(e) {
        case Endian.LITTLE: return addLE(x, y);
        case Endian.BIG: return addBE(x, y);
        }
        return new byte[0];
    }
    
    
    public static byte[] and(byte[] x, byte[] y, Endian e) {
        switch(e) {
        case Endian.LITTLE: return andLE(x, y);
        case Endian.BIG: return andBE(x, y);
        }
        return new byte[0];
    }
    
    
    public static byte[] or(byte[] x, byte[] y, Endian e) {
        switch(e) {
        case Endian.LITTLE: return orLE(x, y);
        case Endian.BIG: return orBE(x, y);
        }
        return new byte[0];
    }
    
    
    public static byte[] xor(byte[] x, byte[] y, Endian e) {
        switch(e) {
        case Endian.LITTLE: return xorLE(x, y);
        case Endian.BIG: return xorBE(x, y);
        }
        return new byte[0];
    }
    
    
    public static byte[] shl(byte[] b, int n, Endian e) {
        switch(e) {
        case Endian.LITTLE: return shlLE(b, n);
        case Endian.BIG: return shlBE(b, n);
        }
        return new byte[0];
    }
    
    
    public static byte[] shr(byte[] b, int n, Endian e) {
        switch(e) {
        case Endian.LITTLE: return shrLE(b, n);
        case Endian.BIG: return shrBE(b, n);
        }
        return new byte[0];
    }
    
    
    private static byte[] subtractLE(byte[] x, byte[] y) {
        int maxLength = Math.max(x.length, y.length);
        byte[] result = new byte[maxLength];
        int carry = 0;
        
        for (int i = 0; i < maxLength; i++) {
            int xByte = i < x.length ? Byte.toUnsignedInt(x[i]) : 0;
            int yByte = i < y.length ? Byte.toUnsignedInt(y[i]) : 0;
            
            int diff = xByte - yByte - carry;
            if (diff < 0) {
                diff += 0xFF;
                carry = 1;
            } else {
                carry = 0;
            }
            
            result[i] = (byte) diff;
        }
        
        return result;
    }
    
    
    private static byte[] subtractBE(byte[] x, byte[] y) {
        int maxLength = Math.max(x.length, y.length);
        byte[] result = new byte[maxLength];
        int carry = 0;
        
        for (int i = 0; i < maxLength; i++) {
            int xByte = i < x.length ? Byte.toUnsignedInt(x[x.length - 1 - i]) : 0;
            int yByte = i < y.length ? Byte.toUnsignedInt(y[y.length - 1 - i]) : 0;
            
            int diff = xByte - yByte - carry;
            if (diff < 0) {
                diff += 0xFF;
                carry = 1;
            } else {
                carry = 0;
            }
            
            result[maxLength - 1 - i] = (byte) diff;
        }
        
        return result;
    }
    
    
    private static byte[] addLE(byte[] x, byte[] y) {
        int maxLength = Math.max(x.length, y.length);
        byte[] result = new byte[maxLength];
        int carry = 0;
        
        for (int i = 0; i < maxLength; i++) {
            int xByte = i < x.length ? Byte.toUnsignedInt(x[i]) : 0;
            int yByte = i < y.length ? Byte.toUnsignedInt(y[i]) : 0;
            
            int sum = xByte + yByte + carry;
            if (sum >= 0x100) {
                sum -= 0x100;
                carry = 1;
            } else {
                carry = 0;
            }
            
            result[i] = (byte) sum;
        }
        
        return result;
    }
    
    
    private static byte[] addBE(byte[] x, byte[] y) {
        int maxLength = Math.max(x.length, y.length);
        byte[] result = new byte[maxLength];
        int carry = 0;
        
        for (int i = 0; i < maxLength; i++) {
            int xByte = i < x.length ? Byte.toUnsignedInt(x[x.length - 1 - i]) : 0;
            int yByte = i < y.length ? Byte.toUnsignedInt(y[y.length - 1 - i]) : 0;
            
            int sum = xByte + yByte + carry;
            if (sum >= 0x100) {
                sum -= 0x100;
                carry = 1;
            } else {
                carry = 0;
            }
            
            result[maxLength - 1 - i] = (byte) sum;
        }
        
        return result;
    }


    private static byte[] andLE(byte[] x, byte[] y) {
        int maxLength = Math.max(x.length, y.length);
        byte[] result = new byte[maxLength];
        
        for (int i = 0; i < maxLength; i++) {
            byte xByte = i < x.length ? x[i] : 0;
            byte yByte = i < y.length ? y[i] : 0;
            result[i] = (byte)(xByte & yByte);
        }
        
        return result;
    }
    
    
    private static byte[] andBE(byte[] x, byte[] y) {
        int maxLength = Math.max(x.length, y.length);
        byte[] result = new byte[maxLength];
        
        for (int i = 0; i < maxLength; i++) {
            int xByte = i < x.length ? x[x.length - 1 - i] : 0;
            int yByte = i < y.length ? y[y.length - 1 - i] : 0;
            result[maxLength - 1 - i] = (byte)(xByte & yByte);
        }
        
        return result;
    }
    
    
    private static byte[] orLE(byte[] x, byte[] y) {
        int maxLength = Math.max(x.length, y.length);
        byte[] result = new byte[maxLength];
        
        for (int i = 0; i < maxLength; i++) {
            byte xByte = i < x.length ? x[i] : 0;
            byte yByte = i < y.length ? y[i] : 0;
            result[i] = (byte)(xByte | yByte);
        }
        
        return result;
    }
    
    
    private static byte[] orBE(byte[] x, byte[] y) {
        int maxLength = Math.max(x.length, y.length);
        byte[] result = new byte[maxLength];
        
        for (int i = 0; i < maxLength; i++) {
            int xByte = i < x.length ? x[x.length - 1 - i] : 0;
            int yByte = i < y.length ? y[y.length - 1 - i] : 0;
            result[maxLength - 1 - i] = (byte)(xByte | yByte);
        }
        
        return result;
    }
    
    
    private static byte[] xorLE(byte[] x, byte[] y) {
        int maxLength = Math.max(x.length, y.length);
        byte[] result = new byte[maxLength];
        
        for (int i = 0; i < maxLength; i++) {
            byte xByte = i < x.length ? x[i] : 0;
            byte yByte = i < y.length ? y[i] : 0;
            result[i] = (byte)(xByte ^ yByte);
        }
        
        return result;
    }
    
    
    private static byte[] xorBE(byte[] x, byte[] y) {
        int maxLength = Math.max(x.length, y.length);
        byte[] result = new byte[maxLength];
        
        for (int i = 0; i < maxLength; i++) {
            int xByte = i < x.length ? x[x.length - 1 - i] : 0;
            int yByte = i < y.length ? y[y.length - 1 - i] : 0;
            result[maxLength - 1 - i] = (byte)(xByte ^ yByte);
        }
        
        return result;
    }


    private static byte[] shlLE(byte[] b, int n) {
        int byteShift = n / 8;
        int bitShift = n % 8;
        byte[] result = new byte[b.length - byteShift];

        for (int i = 0; i < result.length; i++) {
            int shiftedByte = Byte.toUnsignedInt(b[b.length - 1 - i - byteShift]) << bitShift;
            result[result.length - 1 - i] = (byte) (shiftedByte & 0xFF);

            if (bitShift > 0 && i + 1 < result.length) {
                shiftedByte = Byte.toUnsignedInt(b[b.length - 2 - i - byteShift]) << bitShift;
                result[result.length - 1 - i] |= (byte) (shiftedByte >>> 8);
            }
        }

        return result;
    }
    
    
    private static byte[] shlBE(byte[] b, int n) {
        int byteShift = n / 8;
        int bitShift = n % 8;
        byte[] result = new byte[b.length - byteShift];

        for (int i = 0; i < result.length; i++) {
            int shiftedByte = Byte.toUnsignedInt(b[i + byteShift]) << bitShift;
            result[i] = (byte) (shiftedByte & 0xFF);

            if (bitShift > 0 && i + 1 < result.length) {
                shiftedByte = Byte.toUnsignedInt(b[i + byteShift + 1]) << bitShift;
                result[i] |= (byte) (shiftedByte >>> 8);
            }
        }

        return result;
    }
    
    
    private static byte[] shrLE(byte[] b, int n) {
        int byteShift = n / 8;
        int bitShift = n % 8;
        byte[] result = new byte[b.length - byteShift];

        for (int i = 0; i < result.length; i++) {
            int shiftedByte = Byte.toUnsignedInt(b[b.length - 1 - i - byteShift]) >>> bitShift;
            result[result.length - 1 - i] = (byte) (shiftedByte & 0xFF);

            if (bitShift > 0 && i + 1 < result.length) {
                shiftedByte = Byte.toUnsignedInt(b[b.length - 2 - i - byteShift]) >>> bitShift;
                result[result.length - 1 - i] |= (byte) (shiftedByte << (8 - bitShift));
            }
        }

        return result;
    }
    
    
    private static byte[] shrBE(byte[] b, int n) {
        int byteShift = n / 8;
        int bitShift = n % 8;
        byte[] result = new byte[b.length - byteShift];

        for (int i = 0; i < result.length; i++) {
            int shiftedByte = Byte.toUnsignedInt(b[i + byteShift]) >>> bitShift;
            result[i] = (byte) (shiftedByte & 0xFF);

            if (bitShift > 0 && i + 1 < result.length) {
                shiftedByte = Byte.toUnsignedInt(b[i + byteShift + 1]) >>> bitShift;
                result[i] |= (byte) (shiftedByte << (8 - bitShift));
            }
        }

        return result;
    }
    
}
