package lewdlawliet.Kwell.ui;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.hypixel.hytale.component.Ref;
import com.hypixel.hytale.component.Store;
import com.hypixel.hytale.logger.HytaleLogger;
import com.hypixel.hytale.protocol.packets.interface_.CustomPageLifetime;
import com.hypixel.hytale.protocol.packets.interface_.CustomUIEventBindingType;
import com.hypixel.hytale.server.core.Message;
import com.hypixel.hytale.server.core.entity.entities.Player;
import com.hypixel.hytale.server.core.entity.entities.player.pages.CustomUIPage;
import com.hypixel.hytale.server.core.ui.builder.EventData;
import com.hypixel.hytale.server.core.ui.builder.UICommandBuilder;
import com.hypixel.hytale.server.core.ui.builder.UIEventBuilder;
import com.hypixel.hytale.server.core.universe.PlayerRef;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;

import javax.annotation.Nonnull;

public final class KwelTotemPage extends CustomUIPage {

    private static final HytaleLogger LOGGER = HytaleLogger.forEnclosingClass();

    // Your UI element id
    private static final String SELECTOR_ESSENCE_GRID = "#EssenceGrid";

    public KwelTotemPage(@Nonnull PlayerRef playerRef) {
        super(playerRef, CustomPageLifetime.CanDismiss);
    }

    @Override
    public void build(
        @Nonnull Ref<EntityStore> ref,
        @Nonnull UICommandBuilder commands,
        @Nonnull UIEventBuilder events,
        @Nonnull Store<EntityStore> store
    ) {
        LOGGER.atInfo().log("KwelTotemPage.build() begin");

        commands.append("Pages/KwelTotemPage.ui");
        LOGGER.atInfo().log("KwelTotemPage.build() appended Pages/KwelTotemPage.ui");

        // IMPORTANT:
        // - Validating crashes for ItemGrid in your build
        // - Clicking enum doesn't exist in your build
        // So we only bind SlotClicking (confirmed to exist).
        events.addEventBinding(
            CustomUIEventBindingType.SlotClicking,
            SELECTOR_ESSENCE_GRID,
            new EventData().append("KwellEvent", "EssenceGrid_SlotClicking"),
            false
        );

        LOGGER.atInfo().log("KwelTotemPage.build() bound SlotClicking to %s", SELECTOR_ESSENCE_GRID);
        LOGGER.atInfo().log("KwelTotemPage.build() end");
    }

    @Override
    public void handleDataEvent(@Nonnull Ref<EntityStore> ref, @Nonnull Store<EntityStore> store, String rawData) {
        Player player = null;
        try {
            player = store.getComponent(ref, Player.getComponentType());
        } catch (Throwable ignored) {}

        LOGGER.atInfo().log("KwelTotemPage.handleDataEvent raw=%s", rawData);

        if (player != null) {
            safePlayerMsg(player, "KwellUI event raw: " + rawData);
        }

        // Parse out KwellEvent for readability
        try {
            JsonElement parsed = JsonParser.parseString(rawData);
            if (parsed.isJsonObject()) {
                JsonObject obj = parsed.getAsJsonObject();
                String kwellEvent = getAsString(obj, "KwellEvent");
                if (kwellEvent != null) {
                    LOGGER.atInfo().log("KwelTotemPage event=%s", kwellEvent);
                    if (player != null) safePlayerMsg(player, "KwellUI event: " + kwellEvent);
                }
            }
        } catch (Throwable t) {
            LOGGER.atInfo().log("KwelTotemPage: failed to parse rawData JSON: %s", t.toString());
            try { t.printStackTrace(); } catch (Throwable ignored) {}
            if (player != null) safePlayerMsg(player, "KwellUI parse error: " + t);
        }
    }

    private static String getAsString(JsonObject obj, String key) {
        if (!obj.has(key)) return null;
        JsonElement e = obj.get(key);
        if (e == null || e.isJsonNull()) return null;
        if (!e.isJsonPrimitive()) return null;
        try {
            return e.getAsString();
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static void safePlayerMsg(Player player, String msg) {
        try {
            player.sendMessage(Message.raw(msg));
        } catch (Throwable ignored) {
        }
    }
}
