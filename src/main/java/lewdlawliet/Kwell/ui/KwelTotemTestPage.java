package lewdlawliet.Kwell.ui;

import com.hypixel.hytale.protocol.packets.interface_.CustomPageLifetime;
import com.hypixel.hytale.server.core.entity.entities.player.pages.BasicCustomUIPage;
import com.hypixel.hytale.server.core.ui.builder.UICommandBuilder;
import com.hypixel.hytale.server.core.universe.PlayerRef;

import javax.annotation.Nonnull;

/**
 * Minimal custom UI page used only for testing that the .ui document loads.
 */
public final class KwelTotemTestPage extends BasicCustomUIPage {

    public KwelTotemTestPage(@Nonnull PlayerRef playerRef) {
        super(playerRef, CustomPageLifetime.CanDismiss);
    }

    @Override
    public void build(@Nonnull UICommandBuilder commands) {
        // UI file must exist at: Common/UI/Pages/KwelTotemPage.ui
        commands.append("Pages/KwelTotemPage.ui");
    }
}
