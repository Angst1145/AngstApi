package angst.angstapi.title.events;

import angst.angstapi.title.TitleSystem;
import net.minecraft.server.network.ServerPlayerEntity;

public class TitleUnequipEvent {
    private final ServerPlayerEntity player;
    private final TitleSystem.Title title;
    private boolean cancelled;

    public TitleUnequipEvent(ServerPlayerEntity player, TitleSystem.Title title) {
        this.player = player;
        this.title = title;
        this.cancelled = false;
    }

    public ServerPlayerEntity getPlayer() {
        return player;
    }

    public TitleSystem.Title getTitle() {
        return title;
    }

    public boolean isCancelled() {
        return cancelled;
    }

    public void setCancelled(boolean cancelled) {
        this.cancelled = cancelled;
    }
}