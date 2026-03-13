package base.client.cmd;

import base.client.cmd.impl.BindCommand;
import base.client.cmd.impl.CheckCommand;
import base.client.cmd.impl.ConfigCommand;
import base.client.cmd.impl.FriendCommand;
import base.client.cmd.impl.GpsCommand;
import base.client.cmd.impl.HideCommand;
import base.client.cmd.impl.MacroCommand;
import base.client.cmd.impl.PingCommand;
import base.client.cmd.impl.ReInitCommand;
import base.client.cmd.impl.ReloadCommand;
import base.client.cmd.impl.RenameCommand;
import base.client.cmd.impl.SayCommand;
import base.client.cmd.impl.SetCommand;
import base.client.cmd.impl.ToggleCommand;
import base.client.cmd.impl.UnHideCommand;
import base.client.event.EventManager;
import java.util.ArrayList;
import java.util.List;

public class CommandManager {
    private final ArrayList<Command> commands = new ArrayList<>();

    public CommandManager() {
        this.commands.add(new BindCommand());
        this.commands.add(new ConfigCommand());
        this.commands.add(new FriendCommand());
        this.commands.add(new HideCommand());
        this.commands.add(new UnHideCommand());
        this.commands.add(new SetCommand());
        this.commands.add(new ToggleCommand());
        this.commands.add(new MacroCommand());
        this.commands.add(new ReloadCommand());
        this.commands.add(new GpsCommand());
        this.commands.add(new CheckCommand());
        this.commands.add(new ReInitCommand());
        this.commands.add(new RenameCommand());
        this.commands.add(new SayCommand());
        this.commands.add(new PingCommand());
        EventManager.register(new CommandHandler(this));
    }

    public List<Command> getCommands() {
        return this.commands;
    }

    public boolean execute(String args) {
        String noPrefix = args.substring(1);
        String[] split = noPrefix.split(" ");
        if (split.length > 0) {
            for (Command command : this.commands) {
                CommandAbstract abstractCommand = (CommandAbstract)command;
                String[] commandAliases = abstractCommand.getAliases();

                for (String alias : commandAliases) {
                    if (split[0].equalsIgnoreCase(alias)) {
                        abstractCommand.execute(split);
                        return true;
                    }
                }
            }
        }

        return false;
    }
}
