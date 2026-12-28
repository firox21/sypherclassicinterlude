package handlers.voicedcommandhandlers;

import org.syphercore.gameserver.handler.IVoicedCommandHandler;
import org.syphercore.gameserver.instancemanager.QuestManager;
import org.syphercore.gameserver.model.actor.Player;
import org.syphercore.gameserver.model.quest.Event;
import org.syphercore.gameserver.model.quest.Quest;

/**
 * Voiced signup / leave for Auto PvP events (TvT, CtF, DM).
 * @author Dorn
 */
public class EventRegistration implements IVoicedCommandHandler
{
	private static final String[] VOICED_COMMANDS =
	{
		"tvtreg",
		"ctfreg",
		"dmreg",
		"leave",
	};
	
	@Override
	public boolean useVoicedCommand(String command, Player player, String params)
	{
		if ((player == null) || (command == null))
		{
			return false;
		}
		
		if ("leave".equalsIgnoreCase(command))
		{
			for (String questName : new String[]
			{
				"TvT",
				"CtF",
				"Deathmatch",
			})
			{
				final Quest quest = QuestManager.getInstance().getQuest(questName);
				if ((quest instanceof Event event) && event.tryLeaveEventRegistration(player))
				{
					return true;
				}
			}
			return false;
		}
		
		final String questName = switch (command)
		{
			case "tvtreg" -> "TvT";
			case "ctfreg" -> "CtF";
			case "dmreg" -> "Deathmatch";
			default -> "";
		};
		
		if (questName.isEmpty())
		{
			return false;
		}
		
		final Quest quest = QuestManager.getInstance().getQuest(questName);
		if (quest instanceof Event)
		{
			return ((Event) quest).eventBypass(player, "Participate");
		}
		return false;
	}
	
	@Override
	public String[] getVoicedCommandList()
	{
		return VOICED_COMMANDS;
	}
}

