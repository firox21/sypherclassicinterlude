package handlers.voicedcommandhandlers;

import java.util.function.Consumer;

import org.emrgcore.Config;
import org.emrgcore.gameserver.enums.ChatType;
import org.emrgcore.gameserver.enums.PlayerAction;
import org.emrgcore.gameserver.handler.IVoicedCommandHandler;
import org.emrgcore.gameserver.model.actor.Player;
import org.emrgcore.gameserver.model.events.Containers;
import org.emrgcore.gameserver.model.events.EventType;
import org.emrgcore.gameserver.model.events.impl.creature.player.OnPlayerLogin;
import org.emrgcore.gameserver.model.events.listeners.ConsumerEventListener;
import org.emrgcore.gameserver.model.zone.ZoneId;
import org.emrgcore.gameserver.network.SystemMessageId;
import org.emrgcore.gameserver.network.serverpackets.ActionFailed;
import org.emrgcore.gameserver.network.serverpackets.ConfirmDlg;
import org.emrgcore.gameserver.network.serverpackets.CreatureSay;
import org.emrgcore.gameserver.network.serverpackets.ExShowScreenMessage;

public class OfflinePlay implements IVoicedCommandHandler
{
	private static final String[] VOICED_COMMANDS =
	{
		"offlineplay"
	};
	
	private static final Consumer<OnPlayerLogin> ON_PLAYER_LOGIN = event ->
	{
		if (Config.ENABLE_OFFLINE_PLAY_COMMAND && !Config.OFFLINE_PLAY_LOGIN_MESSAGE.isEmpty())
		{
			event.getPlayer().sendPacket(new CreatureSay(null, ChatType.ANNOUNCEMENT, "OfflinePlay", Config.OFFLINE_PLAY_LOGIN_MESSAGE));
		}
	};
	
	public OfflinePlay()
	{
		Containers.Players().addListener(new ConsumerEventListener(Containers.Players(), EventType.ON_PLAYER_LOGIN, ON_PLAYER_LOGIN, this));
	}
	
	@Override
	public boolean useVoicedCommand(String command, Player player, String target)
	{
		if (command.equals("offlineplay") && Config.ENABLE_OFFLINE_PLAY_COMMAND)
		{
			if (Config.OFFLINE_PLAY_PREMIUM && !player.hasPremiumStatus())
			{
				player.sendPacket(new ExShowScreenMessage("This command is only available to premium players.", 5000));
				player.sendMessage("This command is only available to premium players.");
				player.sendPacket(ActionFailed.STATIC_PACKET);
				return false;
			}
			
			if (!player.isAutoPlaying())
			{
				player.sendPacket(new ExShowScreenMessage("You need to enable auto play before exiting.", 5000));
				player.sendMessage("You need to enable auto play before exiting.");
				player.sendPacket(ActionFailed.STATIC_PACKET);
				return false;
			}
			
			if (player.isInVehicle() || player.isInsideZone(ZoneId.PEACE))
			{
				player.sendPacket(new ExShowScreenMessage("You may not log out from this location.", 5000));
				player.sendPacket(SystemMessageId.YOU_MAY_NOT_LOG_OUT_FROM_THIS_LOCATION);
				player.sendPacket(ActionFailed.STATIC_PACKET);
				return false;
			}
			
			if (player.isRegisteredOnEvent())
			{
				player.sendPacket(new ExShowScreenMessage("Cannot use this command while registered on an event.", 5000));
				player.sendMessage("Cannot use this command while registered on an event.");
				player.sendPacket(ActionFailed.STATIC_PACKET);
				return false;
			}
			
			player.addAction(PlayerAction.OFFLINE_PLAY);
			player.sendPacket(new ConfirmDlg("Do you wish to exit and continue auto play?"));
		}
		
		return true;
	}
	
	@Override
	public String[] getVoicedCommandList()
	{
		return VOICED_COMMANDS;
	}
}