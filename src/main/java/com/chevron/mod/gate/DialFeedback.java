package com.chevron.mod.gate;

import net.minecraft.network.chat.Component;

/**
 * Dial failure feedback codes. Each code has one legacy chat key so existing text stays
 * the same, plus a stable code that is sent to the DHD screen and the dialing computer.
 */
public enum DialFeedback {
    OK("ok", "message.chevron.dial_request_sent"),
    UNKNOWN_SYMBOL("unknown_symbol", "message.chevron.invalid_address"),
    INVALID_ADDRESS("invalid_address", "message.chevron.invalid_address"),
    INVALID_NINE_CHEVRON("invalid_nine_chevron", "message.chevron.invalid_nine_chevron"),
    UNKNOWN_ADDRESS("unknown_address", "message.chevron.no_gate_answers"),
    SAME_WORLD("same_world", "message.chevron.same_world"),
    GATE_BUSY("gate_busy", "message.chevron.gate_busy"),
    DESTINATION_BUSY("destination_busy", "message.chevron.destination_busy"),
    GATE_LOCKED("gate_locked", "message.chevron.gate_locked"),
    NO_GATE_NEARBY("no_gate_nearby", "message.chevron.no_gate_nearby"),
    NO_TARGET_GATE("no_gate_at_address", "message.chevron.no_target_gate"),
    NOT_ENOUGH_POWER("not_enough_power", "message.chevron.not_enough_power"),
    NEEDS_ZPM("needs_zpm", "message.chevron.needs_zpm"),
    IRIS_CLOSED("iris_closed", "message.chevron.iris_closed"),
    WRONG_GALAXY("wrong_galaxy", "feedback.chevron.wrong_galaxy"),
    EIGHT_SAME_GALAXY("eight_same_galaxy", "feedback.chevron.eight_same_galaxy"),
    NINE_CHEVRON_ONLY("nine_chevron_only", "feedback.chevron.nine_chevron_only"),
    GATE_TYPE_MISMATCH("gate_type_mismatch", "feedback.chevron.gate_type_mismatch"),
    ADDRESS_FILTERED("address_filtered", "feedback.chevron.address_filtered"),
    OUT_OF_RANGE("out_of_range", "feedback.chevron.out_of_range"),
    GATE_OBSTRUCTED("gate_obstructed", "feedback.chevron.gate_obstructed"),
    GATE_NOT_OPEN("gate_not_open", "message.chevron.gate_not_open");

    private final String id;
    private final String messageKey;

    DialFeedback(String id, String messageKey) {
        this.id = id;
        this.messageKey = messageKey;
    }

    public String id() {
        return id;
    }

    public String messageKey() {
        return messageKey;
    }

    public Component message(Object... args) {
        return Component.translatable(messageKey, args);
    }

    public static DialFeedback fromId(String id) {
        for (DialFeedback feedback : values()) {
            if (feedback.id.equalsIgnoreCase(id)) {
                return feedback;
            }
        }
        return INVALID_ADDRESS;
    }

    /** Converts a legacy startDial failure key into a feedback code. */
    public static DialFeedback fromLegacyKey(String key) {
        if (key == null) {
            return OK;
        }
        for (DialFeedback feedback : values()) {
            if (feedback.messageKey.equals(key)) {
                return feedback;
            }
        }
        return switch (key) {
            case "message.chevron.gate_busy" -> GATE_BUSY;
            case "message.chevron.destination_busy" -> DESTINATION_BUSY;
            case "message.chevron.same_world" -> SAME_WORLD;
            case "message.chevron.gate_locked" -> GATE_LOCKED;
            case "message.chevron.no_target_gate" -> NO_TARGET_GATE;
            case "message.chevron.invalid_nine_chevron" -> INVALID_NINE_CHEVRON;
            case "message.chevron.needs_zpm" -> NEEDS_ZPM;
            case "message.chevron.invalid_address" -> INVALID_ADDRESS;
            default -> INVALID_ADDRESS;
        };
    }
}
