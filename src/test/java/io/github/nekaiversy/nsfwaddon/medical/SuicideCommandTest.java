package io.github.nekaiversy.nsfwaddon.medical;

import com.google.gson.JsonParser;
import io.github.nekaiversy.nsfwaddon.network.HeadBleedPayload;
import io.github.nekaiversy.nsfwaddon.network.SuicidePayload;
import io.github.nekaiversy.nsfwaddon.server.ServerSuicideSystem;
import io.github.safedecimal.decayingaftermath.client.ThoughtTyper;
import io.github.safedecimal.decayingaftermath.medical.*;
import io.netty.buffer.Unpooled;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.UUID;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.RegistryFriendlyByteBuf;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class SuicideCommandTest {
    @Test
    void selfDestructSoundsAreValidOggVorbisAndRegisteredInSoundsJson() throws Exception {
        var soundsJson = JsonParser.parseString(new String(
                getClass().getClassLoader().getResourceAsStream("assets/nsfwaddon/sounds.json").readAllBytes(),
                StandardCharsets.UTF_8)).getAsJsonObject();
        for (String name : new String[]{"selfdestruct1", "selfdestruct2", "headgib"}) {
            assertTrue(soundsJson.has(name), name);
            byte[] ogg = getClass().getClassLoader()
                    .getResourceAsStream("assets/nsfwaddon/sounds/" + name + ".ogg").readAllBytes();
            assertTrue(ogg.length > 10000);
            assertEquals("OggS", new String(ogg, 0, 4, StandardCharsets.US_ASCII));
        }
        assertEquals(83, ServerSuicideSystem.COUNTDOWN_TICKS);
    }

    @Test
    void suicideCommandHasNoAdminRequirementAndPayloadRoundTrips() throws Exception {
        String commands = Files.readString(Path.of("src/main/java/io/github/nekaiversy/nsfwaddon/server/AddonCommands.java"));
        int idx = commands.indexOf("Commands.literal(\"suicide\")");
        assertTrue(idx > 0);
        String snippet = commands.substring(idx, Math.min(commands.length(), idx + 120));
        assertFalse(snippet.contains(".requires("), "/suicide must be available without admin permission");

        var buf = new RegistryFriendlyByteBuf(Unpooled.buffer(), RegistryAccess.EMPTY);
        try {
            SuicidePayload.CODEC.encode(buf, new SuicidePayload(SuicidePayload.START, true, 3));
            SuicidePayload decoded = SuicidePayload.CODEC.decode(buf);
            assertEquals(SuicidePayload.START, decoded.stage());
            assertTrue(decoded.depressed());
            assertEquals(3, decoded.variant());
            assertEquals(buf.writerIndex(), buf.readerIndex());

            buf.clear();
            var bleed = new HeadBleedPayload(12, new UUID(1, 2), 10.5, 65.6, -4.2, 400);
            HeadBleedPayload.CODEC.encode(buf, bleed);
            assertEquals(bleed, HeadBleedPayload.CODEC.decode(buf));
            assertEquals(buf.writerIndex(), buf.readerIndex());
        } finally {
            buf.release();
        }
    }

    @Test
    void serverExplosionNeverBreaksBlocksAndRagdollSeversHead() throws Exception {
        String server = Files.readString(Path.of("src/main/java/io/github/nekaiversy/nsfwaddon/server/ServerSuicideSystem.java"));
        assertTrue(server.contains("Level.ExplosionInteraction.NONE"));
        assertTrue(server.contains("shouldBlockExplode"));
        assertTrue(server.contains("body.hideInPose(BodyPart.HEAD)"));
        assertTrue(server.contains("\"headgib\""));

        BodyModel body = new BodyModel();
        body.hideInPose(BodyPart.HEAD);
        assertEquals(LimbState.ABSENT, body.posePart(BodyPart.HEAD));
        assertEquals(LimbState.HEALTHY, body.posePart(BodyPart.LEFT_ARM));
        assertFalse(body.snapshot().part(BodyPart.HEAD).amputated());
        body.reset();
        assertEquals(LimbState.HEALTHY, body.posePart(BodyPart.HEAD));
    }

    @Test
    void panicAndDepressedSuicideLinesAreVariedAndSpanCountdown() throws Exception {
        for (String lang : new String[]{"ru_ru", "en_us"}) {
            var json = JsonParser.parseString(new String(
                    getClass().getClassLoader().getResourceAsStream("assets/nsfwaddon/lang/" + lang + ".json").readAllBytes(),
                    StandardCharsets.UTF_8)).getAsJsonObject();
            for (String moodKind : new String[]{"normal", "depressed"}) {
                for (int i = 0; i < ServerSuicideSystem.SPEECH_VARIANTS; i++) {
                    String key = "nsfwaddon.thought.suicide." + moodKind + "." + i;
                    assertTrue(json.has(key), lang + " missing " + key);
                    String line = json.get(key).getAsString();
                    ThoughtTyper.reset();
                    ThoughtTyper.enqueue(line);
                    for (int t = 0; t < ServerSuicideSystem.COUNTDOWN_TICKS - 5; t++) {
                        ThoughtTyper.tick();
                    }
                    assertTrue(ThoughtTyper.visible().length() < line.length(),
                            lang + " " + key + " should still be speaking through the countdown: " + ThoughtTyper.visible());
                    assertTrue(ThoughtTyper.visible().length() > line.length() / 2,
                            lang + " " + key + " too long or short");
                    ThoughtTyper.reset();
                }
            }
        }
    }

    @Test
    void detonationCannotLockTheInteractiveAfterlifeBehindAFullTrack() throws Exception {
        String suicideClient = Files.readString(Path.of("src/main/java/io/github/nekaiversy/nsfwaddon/client/SuicideClient.java"));
        assertTrue(suicideClient.contains("650_000_000L"));
        assertTrue(suicideClient.contains("blackoutUntil = System.nanoTime() + BLACKOUT_NANOS"));
        assertTrue(suicideClient.contains("System.nanoTime() < blackoutUntil"));
        assertFalse(suicideClient.contains("death_music"));
        assertTrue(suicideClient.contains("0xFF000000"));
    }
}
