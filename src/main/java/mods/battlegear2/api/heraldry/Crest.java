/*
 * Decompiled with CFR 0.152.
 */
package mods.battlegear2.api.heraldry;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.FilterInputStream;
import java.io.FilterOutputStream;
import java.io.IOException;

public class Crest {
    public static int dataSize = 13;
    private short imageIndex;
    private int[] crestColours;
    private byte size;
    private byte x;
    private byte y;
    private byte[] byteArray;

    public Crest(int[] crestColours, int imageIndex, byte size, byte x, byte y) {
        this.crestColours = crestColours;
        this.imageIndex = (short)imageIndex;
        this.size = size;
        this.x = x;
        this.y = y;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public Crest(byte[] crestData) {
        FilterInputStream input = null;
        try {
            input = new DataInputStream(new ByteArrayInputStream(crestData));
            this.crestColours = new int[]{((DataInputStream)input).readInt(), ((DataInputStream)input).readInt()};
            this.imageIndex = ((DataInputStream)input).readShort();
            this.size = ((DataInputStream)input).readByte();
            this.x = ((DataInputStream)input).readByte();
            this.y = ((DataInputStream)input).readByte();
        }
        catch (Exception e) {
            e.printStackTrace();
        }
        finally {
            try {
                if (input != null) {
                    input.close();
                }
            }
            catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public byte[] getByteArray() {
        if (this.byteArray != null) {
            return this.byteArray;
        }
        FilterOutputStream output = null;
        try {
            ByteArrayOutputStream bos = new ByteArrayOutputStream();
            output = new DataOutputStream(bos);
            ((DataOutputStream)output).writeInt(this.crestColours[0]);
            ((DataOutputStream)output).writeInt(this.crestColours[1]);
            ((DataOutputStream)output).writeShort(this.imageIndex);
            ((DataOutputStream)output).writeInt(this.size);
            ((DataOutputStream)output).writeByte(this.x);
            ((DataOutputStream)output).writeByte(this.y);
            byte[] byArray = this.byteArray = bos.toByteArray();
            return byArray;
        }
        catch (Exception e) {
            e.printStackTrace();
        }
        finally {
            try {
                if (output != null) {
                    output.close();
                }
            }
            catch (IOException e) {
                e.printStackTrace();
            }
        }
        return null;
    }
}

