package net.ppekkungz.crafops_fix.client.figura;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** arguments ล่าสุดของแต่ละ ping ผูกกับ avatar ตัวเดียว ถ้าเปลี่ยน avatar ของเดิมถูกทิ้ง */
public final class PingMemory {
    private final Map<Integer, byte[]> pings = new LinkedHashMap<>();
    private Object avatar;

    public void remember(Object owner, int id, byte[] data) {
        if (owner != avatar) {
            pings.clear();
            avatar = owner;
        }
        pings.put(id, data.clone());
    }

    /** เรียกเมื่อ avatar ถูกถอด คืน true ถ้าเป็นตัวที่จำอยู่ */
    public boolean forget(Object owner) {
        if (owner != avatar || avatar == null) return false;
        clear();
        return true;
    }

    public void clear() {
        pings.clear();
        avatar = null;
    }

    public boolean isEmpty() {
        return pings.isEmpty();
    }

    public List<Integer> ids() {
        return new ArrayList<>(pings.keySet());
    }

    public byte[] data(int id) {
        return pings.get(id);
    }
}
