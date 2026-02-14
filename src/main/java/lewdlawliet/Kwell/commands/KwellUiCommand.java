package lewdlawliet.Kwell.commands;

import com.hypixel.hytale.component.Ref;
import com.hypixel.hytale.component.Store;
import com.hypixel.hytale.logger.HytaleLogger;
import com.hypixel.hytale.protocol.packets.interface_.Page;
import com.hypixel.hytale.server.core.Message;
import com.hypixel.hytale.server.core.command.system.AbstractCommand;
import com.hypixel.hytale.server.core.command.system.CommandContext;
import com.hypixel.hytale.server.core.entity.entities.Player;
import com.hypixel.hytale.server.core.entity.entities.player.pages.PageManager;
import com.hypixel.hytale.server.core.universe.PlayerRef;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;
import lewdlawliet.Kwell.ui.KwelTotemPage;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import java.lang.reflect.Method;
import java.util.concurrent.CompletableFuture;

public final class KwellUiCommand extends AbstractCommand {

    private static final HytaleLogger LOGGER = HytaleLogger.forEnclosingClass();

    public KwellUiCommand() {
        super("kwelui", "Open Kwell UI + Inventory (debug)");
    }

    @Override
    protected boolean canGeneratePermission() {
        return false;
    }

    @Override
    @Nullable
    protected CompletableFuture<Void> execute(@Nonnull CommandContext context) {
        try {
            if (!(context.sender() instanceof Player player)) {
                context.sender().sendMessage(Message.raw("Must be player."));
                return CompletableFuture.completedFuture(null);
            }

            debug(player, "kwelui: command executing...");

            PageManager pageManager = player.getPageManager();

            // Deprecated in your build, but still usable.
            PlayerRef playerRef = player.getPlayerRef();

            Ref<EntityStore> ref = player.getReference();
            EntityStore entityStore = player.getWorld().getEntityStore();

            debug(player, "kwelui: got PageManager=%s, PlayerRef=%s, ref=%s, entityStore=%s",
                safeClass(pageManager), safeClass(playerRef), safeClass(ref), safeClass(entityStore)
            );

            Store<EntityStore> store = toStoreWithDiagnostics(player, entityStore);
            if (store == null) {
                debug(player, "kwelui: FAIL - could not convert EntityStore -> Store<EntityStore>.");
                return CompletableFuture.completedFuture(null);
            }

            // Step 1: force inventory page open
            try {
                debug(player, "kwelui: calling pageManager.setPage(Page.Inventory)...");
                pageManager.setPage(ref, store, Page.Inventory, true);
                debug(player, "kwelui: setPage(Page.Inventory) OK");
            } catch (Throwable t) {
                logException("kwelui: setPage(Page.Inventory) threw", t);
                debug(player, "kwelui: setPage(Page.Inventory) ERROR: %s", t.toString());
            }

            // Step 2: open custom UI overlay
            try {
                debug(player, "kwelui: calling pageManager.openCustomPage(KwelTotemPage)...");
                pageManager.openCustomPage(ref, store, new KwelTotemPage(playerRef));
                debug(player, "kwelui: openCustomPage OK");
            } catch (Throwable t) {
                logException("kwelui: openCustomPage threw", t);
                debug(player, "kwelui: openCustomPage ERROR: %s", t.toString());
            }

            debug(player, "kwelui: done.");
            return CompletableFuture.completedFuture(null);

        } catch (Throwable t) {
            logException("kwelui: command execute crashed", t);
            context.sender().sendMessage(Message.raw("kwelui: crashed: " + t));
            return CompletableFuture.completedFuture(null);
        }
    }

    @SuppressWarnings("unchecked")
    private static Store<EntityStore> toStoreWithDiagnostics(Player player, EntityStore entityStore) {
        String[] candidates = new String[] { "getStore", "store", "asStore", "getBackingStore" };

        for (String name : candidates) {
            try {
                Object out = invokeNoArgs(entityStore, name);
                if (out == null) {
                    debug(player, "kwelui: EntityStore.%s() -> null", name);
                    continue;
                }
                debug(player, "kwelui: EntityStore.%s() -> %s", name, safeClass(out));

                if (out instanceof Store<?> s) {
                    return (Store<EntityStore>) s;
                } else {
                    debug(player, "kwelui: EntityStore.%s() returned non-Store type.", name);
                }
            } catch (Throwable t) {
                debug(player, "kwelui: EntityStore.%s() threw: %s", name, t.toString());
            }
        }

        // Extra: list methods containing "store"
        try {
            StringBuilder sb = new StringBuilder("kwelui: EntityStore methods containing 'store' (0-args): ");
            for (Method m : entityStore.getClass().getMethods()) {
                String mn = m.getName();
                if (mn.toLowerCase().contains("store") && m.getParameterCount() == 0) {
                    sb.append(mn).append("(), ");
                }
            }
            debug(player, sb.toString());
        } catch (Throwable ignored) {
        }

        return null;
    }

    private static Object invokeNoArgs(Object target, String methodName) throws Exception {
        Method m = target.getClass().getMethod(methodName);
        m.setAccessible(true);
        return m.invoke(target);
    }

    private static void debug(Player player, String fmt, Object... args) {
        String msg = (args == null || args.length == 0) ? fmt : String.format(fmt, args);
        LOGGER.atInfo().log("%s", msg);
        try {
            player.sendMessage(Message.raw(msg));
        } catch (Throwable ignored) {
        }
    }

    private static void logException(String msg, Throwable t) {
        // Your build’s HytaleLogger doesn’t have atError/atWarn, so we log via atInfo.
        // Still useful because stack traces appear in server console.
        LOGGER.atInfo().log("%s: %s", msg, t.toString());
        try {
            t.printStackTrace();
        } catch (Throwable ignored) {
        }
    }

    private static String safeClass(Object o) {
        return (o == null) ? "null" : o.getClass().getName();
    }
}
