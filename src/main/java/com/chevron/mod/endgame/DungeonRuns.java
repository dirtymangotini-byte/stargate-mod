package com.chevron.mod.endgame;

import com.chevron.mod.gate.GateAddresses;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/** Deterministic dungeon run generator. Same address and seed always give the same run. */
public final class DungeonRuns {
    private static final String[] ROOM_NAMES = {
            "Gate Vault", "Collapsed Hall", "Jaffa Barracks", "Flooded Cistern", "Crystal Gallery",
            "Trapped Corridor", "Ancient Archive", "Warden Chamber", "Reactor Pit", "Sealed Treasury"
    };
    private static final String[] LOOT_NAMES = {"naquadah", "trinium", "crystal", "star shard", "ancient tablet"};
    private static final String[] RESULTS = {"Cleared", "Cleared with all loot", "Escaped with the core relic"};

    private DungeonRuns() {
    }

    public record Room(int index, String type, int enemies, String loot) {
    }

    public record Run(String address, long seed, String title, List<Room> rooms, String result) {
        public String toText() {
            StringBuilder builder = new StringBuilder();
            builder.append("Seeded Dungeon Run\n");
            builder.append("Title: ").append(title).append('\n');
            builder.append("Address: ").append(address).append('\n');
            builder.append("Seed: ").append(seed).append('\n');
            for (Room room : rooms) {
                builder.append("Room ").append(room.index()).append(": ").append(room.type())
                        .append(" - enemies ").append(room.enemies()).append(", loot ").append(room.loot()).append('\n');
            }
            builder.append("Result: ").append(result);
            return builder.toString();
        }
    }

    public static String displayAddress(String addressId) {
        String id = addressId == null || addressId.isBlank() ? "abydos" : addressId.toLowerCase();
        GateAddresses.byId(id);
        com.chevron.mod.gate.GateAddress known = GateAddresses.byId(id);
        if (known != null) {
            return id;
        }
        return GateAddresses.isShowWorld(id) ? id : id;
    }

    public static Run generate(String addressId, long seed) {
        String id = addressId == null || addressId.isBlank() ? "abydos" : addressId.trim().toLowerCase();
        long addressHash = id.hashCode() & 0xffffffffL;
        Random random = new Random(seed * 0x9E3779B97F4A7C15L + addressHash);
        int roomCount = 4 + random.nextInt(3);
        List<Room> rooms = new ArrayList<>();
        List<String> pool = new ArrayList<>(List.of(ROOM_NAMES));
        for (int i = 1; i <= roomCount; i++) {
            String type = pool.remove(random.nextInt(pool.size()));
            int enemies = 2 + random.nextInt(4);
            String loot = LOOT_NAMES[random.nextInt(LOOT_NAMES.length)];
            rooms.add(new Room(i, type, enemies, loot));
        }
        String result = RESULTS[random.nextInt(RESULTS.length)];
        String title = "Dungeon Run: " + capitalize(id) + " #" + Long.toUnsignedString(seed);
        return new Run(id, seed, title, List.copyOf(rooms), result);
    }

    public static boolean sameRun(Run a, Run b) {
        return a != null && b != null && a.seed() == b.seed() && a.address().equals(b.address())
                && a.title().equals(b.title()) && a.rooms().equals(b.rooms()) && a.result().equals(b.result());
    }

    private static String capitalize(String id) {
        return id.isEmpty() ? id : Character.toUpperCase(id.charAt(0)) + id.substring(1);
    }
}
