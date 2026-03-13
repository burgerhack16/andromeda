package base.client.cmd;

import base.client.event.EventTarget;
import base.client.event.events.impl.game.EventMessage;

public class CommandHandler {
    public CommandManager commandManager;

    public CommandHandler(CommandManager commandManager) {
        this.commandManager = commandManager;
    }

    @EventTarget
    public void onMessage(EventMessage event) {
        String msg = event.getMessage();
        if (msg.startsWith(".")) {
            event.setCancelled(this.commandManager.execute(msg));
        }
    }
}
