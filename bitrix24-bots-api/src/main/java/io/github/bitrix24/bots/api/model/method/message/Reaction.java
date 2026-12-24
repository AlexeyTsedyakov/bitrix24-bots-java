package io.github.bitrix24.bots.api.model.method.message;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonEnumDefaultValue;
import com.fasterxml.jackson.annotation.JsonValue;

import java.util.Locale;

/**
 * Reaction codes supported by {@code imbot.v2.Chat.Message.Reaction.add}
 * and {@code imbot.v2.Chat.Message.Reaction.delete}.
 */
public enum Reaction {

    LIKE("like"),
    DISLIKE("dislike"),
    FACE_WITH_TEARS_OF_JOY("faceWithTearsOfJoy"),
    RED_HEART("redHeart"),
    NEUTRAL_FACE("neutralFace"),
    FIRE("fire"),
    CRY("cry"),
    SLIGHTLY_SMILING_FACE("slightlySmilingFace"),
    WINKING_FACE("winkingFace"),
    LAUGH("laugh"),
    KISS("kiss"),
    WONDER("wonder"),
    SLIGHTLY_FROWNING_FACE("slightlyFrowningFace"),
    LOUDLY_CRYING_FACE("loudlyCryingFace"),
    FACE_WITH_STUCK_OUT_TONGUE("faceWithStuckOutTongue"),
    FACE_WITH_STUCK_OUT_TONGUE_AND_WINKING_EYE("faceWithStuckOutTongueAndWinkingEye"),
    SMILING_FACE_WITH_SUNGLASSES("smilingFaceWithSunglasses"),
    CONFUSED_FACE("confusedFace"),
    FLUSHED_FACE("flushedFace"),
    THINKING_FACE("thinkingFace"),
    ANGRY("angry"),
    SMILING_FACE_WITH_HORNS("smilingFaceWithHorns"),
    FACE_WITH_THERMOMETER("faceWithThermometer"),
    FACEPALM("facepalm"),
    POO("poo"),
    FLEXED_BICEPS("flexedBiceps"),
    CLAPPING_HANDS("clappingHands"),
    RAISED_HAND("raisedHand"),
    SMILING_FACE_WITH_HEART_EYES("smilingFaceWithHeartEyes"),
    SMILING_FACE_WITH_HEARTS("smilingFaceWithHearts"),
    PLEADING_FACE("pleadingFace"),
    RELIEVED_FACE("relievedFace"),
    FOLDED_HANDS("foldedHands"),
    OK_HAND("okHand"),
    SIGN_HORNS("signHorns"),
    LOVE_YOU_GESTURE("loveYouGesture"),
    CLOWN_FACE("clownFace"),
    PARTYING_FACE("partyingFace"),
    QUESTION_MARK("questionMark"),
    EXCLAMATION_MARK("exclamationMark"),
    LIGHT_BULB("lightBulb"),
    BOMB("bomb"),
    SLEEPING_SYMBOL("sleepingSymbol"),
    CROSS_MARK("crossMark"),
    WHITE_HEAVY_CHECK_MARK("whiteHeavyCheckMark"),
    EYES("eyes"),
    HANDSHAKE("handshake"),
    HUNDRED_POINTS("hundredPoints"),

    @JsonEnumDefaultValue
    UNKNOWN("unknown");

    private final String value;

    Reaction(String value) {
        this.value = value;
    }

    @JsonValue
    public String getValue() {
        return value;
    }

    /**
     * Safely parses a reaction code string into a {@link Reaction}.
     *
     * @param value reaction code (e.g. {@code "like"}, {@code "faceWithTearsOfJoy"}) or enum constant name
     * @return matching {@link Reaction}, {@code null} if blank, or {@link #UNKNOWN} if unrecognized
     */
    @JsonCreator
    public static Reaction fromString(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        String normalized = value.trim().toLowerCase(Locale.ROOT);
        for (Reaction reaction : values()) {
            if (reaction.value.toLowerCase(Locale.ROOT).equals(normalized)
                    || reaction.name().toLowerCase(Locale.ROOT).equals(normalized)) {
                return reaction;
            }
        }
        return UNKNOWN;
    }
}
