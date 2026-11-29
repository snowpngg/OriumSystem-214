package dev.orium.npc;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/** Estado de um NPC. Lido também pela thread do voice chat (mapa concorrente). */
public final class NpcData {

    private volatile String name;
    private final Map<NpcFlag, Boolean> flags = new ConcurrentHashMap<>();

    public NpcData(String name) { this.name = name; }

    public String name() { return name; }
    public void setName(String name) { this.name = name; }

    public boolean get(NpcFlag f) {
        Boolean b = flags.get(f);
        return b != null ? b : f.def();
    }

    public void set(NpcFlag f, boolean v) { flags.put(f, v); }
    public Map<NpcFlag, Boolean> raw() { return flags; }

    public boolean frozen() { return get(NpcFlag.FROZEN); }
    public boolean pvp() { return get(NpcFlag.PVP); }
    public boolean voice() { return get(NpcFlag.VOICE); }
}
