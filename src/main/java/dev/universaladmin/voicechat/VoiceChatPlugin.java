package dev.universaladmin.voicechat;

import de.maxhenkel.voicechat.api.BukkitVoicechatService;
import dev.universaladmin.core.UniversalAdmin;
import dev.universaladmin.core.UniversalAdminProvider;
import dev.universaladmin.localization.MessageBundles;
import java.util.Optional;
import org.bukkit.plugin.java.JavaPlugin;

/**
 * UniversalAdmin Voice Chat: connects Simple Voice Chat to UniversalAdmin -
 * voice and full mutes silence the microphone, vanished staff stay silent,
 * the profile shows the voice status and staff get their own voice group
 * (ADR 0022). Needs UniversalAdmin 1.5 or newer (API 1.4: mute kinds and the
 * {@link dev.universaladmin.voice.VoiceChat} service).
 */
public final class VoiceChatPlugin extends JavaPlugin {

    private static final String REQUIRED_API = "1.4";
    /** Simple Voice Chat calls its plugins one tick after it is enabled itself - with some room for others. */
    private static final long INITIALIZED_AFTER_TICKS = 100;

    @Override
    public void onEnable() {
        Optional<UniversalAdmin> universalAdmin = UniversalAdminProvider.find();
        if (universalAdmin.isEmpty()) {
            getLogger().severe("UniversalAdmin is not running - UniversalAdminVoiceChat needs it and disables itself.");
            getServer().getPluginManager().disablePlugin(this);
            return;
        }
        if (!ApiVersion.atLeast(REQUIRED_API)) {
            getLogger().severe("UniversalAdminVoiceChat needs UniversalAdmin 1.5 or newer - please update it (/admin update), "
                    + "then restart the server.");
            getServer().getPluginManager().disablePlugin(this);
            return;
        }
        BukkitVoicechatService voicechat = getServer().getServicesManager().load(BukkitVoicechatService.class);
        if (voicechat == null) {
            getLogger().severe("Simple Voice Chat is not running - UniversalAdminVoiceChat needs it and disables itself. "
                    + "Look for an error of the plugin 'voicechat' further up.");
            getServer().getPluginManager().disablePlugin(this);
            return;
        }
        MessageBundles.register(this, universalAdmin.get().messages(), "en_US", "de_DE");
        // Simple Voice Chat keeps a registered plugin for good - the bridge
        // stays inert whenever the module is not enabled.
        VoiceChatBridge bridge = new VoiceChatBridge();
        voicechat.registerPlugin(bridge);
        universalAdmin.get().extensions().register(this, new VoiceChatModule(universalAdmin.get(), bridge));
        getServer().getScheduler().runTaskLater(this, () -> {
            if (!bridge.initialized()) {
                getLogger().warning("Simple Voice Chat did not take this extension in - mutes and vanish do not reach the voice "
                        + "chat. It only looks for extensions while the server starts: please restart the server.");
            }
        }, INITIALIZED_AFTER_TICKS);

        // UniversalAdmin 1.6+ checks this extension's own releases too; older ones lack the method.
        try {
            universalAdmin.get().extensions().updatesFrom(this, "universaladmin-mc/universaladmin-voicechat", "universaladmin-voicechat-");
        } catch (NoSuchMethodError olderUniversalAdmin) {
            // Updates come by hand, as before.
        }
    }
}
