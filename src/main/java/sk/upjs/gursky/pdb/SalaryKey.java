package sk.upjs.gursky.pdb;

import java.nio.ByteBuffer;

import sk.upjs.gursky.bplustree.BPKey;

public class SalaryKey implements BPKey<SalaryKey> {

    private static final long serialVersionUID = 1L;

    private int key;

    public SalaryKey() {
    }

    public SalaryKey(int key) {
        this.key = key;
    }

    public int getKey() {
        return key;
    }

    @Override
    public void load(ByteBuffer bb) {
        key = bb.getInt();
    }

    @Override
    public void save(ByteBuffer bb) {
        bb.putInt(key);
    }

    @Override
    public int getSize() {
        return 4;
    }

    @Override
    public int compareTo(SalaryKey o) {
        if (this.key < o.key) return -1;
        if (this.key > o.key) return 1;
        return 0;
    }

    @Override
    public String toString() {
        return Integer.toString(key);
    }

    @Override
    public boolean equals(Object obj) {
        if (!(obj instanceof SalaryKey)) return false;
        return this.key == ((SalaryKey) obj).key;
    }

    @Override
    public int hashCode() {
        return Integer.hashCode(key);
    }

}