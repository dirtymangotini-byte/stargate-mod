package com.chevron.mod.client;

/** Client copy of gene, therapy and address-hunt progress, shown in the Field Manual. */
public final class EndgameClient {
    private static boolean rolled;
    private static boolean carrier;
    private static int therapyTicks;
    private static int fragments;
    private static boolean hiddenKnown;

    private EndgameClient() {
    }

    public static void apply(boolean rolled, boolean carrier, int therapyTicks, int fragments, boolean hiddenKnown) {
        EndgameClient.rolled = rolled;
        EndgameClient.carrier = carrier;
        EndgameClient.therapyTicks = Math.max(0, therapyTicks);
        EndgameClient.fragments = fragments & 0b111;
        EndgameClient.hiddenKnown = hiddenKnown;
    }

    public static boolean carrier() {
        return carrier;
    }

    public static int therapyTicks() {
        return therapyTicks;
    }

    public static int fragments() {
        return Integer.bitCount(fragments);
    }

    public static boolean hiddenKnown() {
        return hiddenKnown;
    }

    public static String geneLine() {
        if (carrier) {
            return "Ancient gene: Carrier";
        }
        if (therapyTicks > 0) {
            return "Ancient gene: Not a carrier (therapy " + com.chevron.mod.endgame.GeneTrait.seconds(therapyTicks) + ")";
        }
        return rolled ? "Ancient gene: Not a carrier" : "Ancient gene: Not rolled yet";
    }

    public static String huntLine() {
        if (hiddenKnown) {
            return "Address hunt: " + 3 + "/3 fragments - hidden address learned";
        }
        return "Address hunt: " + fragments() + "/3 fragments";
    }
}
