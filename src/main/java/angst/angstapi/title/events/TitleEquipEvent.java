package angst.angstapi.title.events;

import angst.angstapi.title.TitleSystem;
import net.minecraft.server.network.ServerPlayerEntity;

public class TitleEquipEvent {
    private final ServerPlayerEntity player;
    private final TitleSystem.Title oldTitle;
    private final TitleSystem.Title newTitle;
    private boolean cancelled;

    public TitleEquipEvent(ServerPlayerEntity player, TitleSystem.Title oldTitle, TitleSystem.Title newTitle) {
        this.player = player;
        this.oldTitle = oldTitle;
        this.newTitle = newTitle;
        this.cancelled = false;
    }

    public ServerPlayerEntity getPlayer() {
        return player;
    }

    public TitleSystem.Title getOldTitle() {
        return oldTitle;
    }

    public TitleSystem.Title getNewTitle() {
        return newTitle;
    }

    public boolean isCancelled() {
        return cancelled;
    }

    public void setCancelled(boolean cancelled) {
        this.cancelled = cancelled;
    }
}