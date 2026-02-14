package lewdlawliet.Kwell;

import com.hypixel.hytale.logger.HytaleLogger;
import com.hypixel.hytale.server.core.plugin.JavaPlugin;
import com.hypixel.hytale.server.core.plugin.JavaPluginInit;
import lewdlawliet.Kwell.commands.KwellUiCommand;

import javax.annotation.Nonnull;

/**
 * Kwell plugin entrypoint.
 *
 * NOTE:
 * Your plugin.json uses:
 *   "MainClass": "lewdlawliet.Kwell.KwellPlugin"
 * so don't move/rename this without updating plugin.json.
 */
public class KwellPlugin extends JavaPlugin {

    private static final HytaleLogger LOGGER = HytaleLogger.forEnclosingClass();

    public KwellPlugin(@Nonnull JavaPluginInit init) {
        super(init);
    }

    @Override
    protected void setup() {
        // Minimal, compile-safe startup.
        LOGGER.atInfo().log("Loaded %s v%s", this.getName(), this.getManifest().getVersion());

        // Debug command to open the UI:
        //   /kwelui
        this.getCommandRegistry().registerCommand(new KwellUiCommand());
    }
}
