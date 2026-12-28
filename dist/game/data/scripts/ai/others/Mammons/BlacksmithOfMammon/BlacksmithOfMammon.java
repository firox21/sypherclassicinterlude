package ai.others.Mammons.BlacksmithOfMammon;

import java.util.concurrent.atomic.AtomicReference;

import org.syphercore.gameserver.model.AutoSpawnHandler;
import org.syphercore.gameserver.model.actor.Npc;
import org.syphercore.gameserver.model.actor.Player;

import ai.AbstractNpcAI;

public class BlacksmithOfMammon extends AbstractNpcAI
{
	private static final int BLACKSMITH = 31126;
	private static final int SYNC_PERIOD_MS = 60000;
	private static final String SYNC_EVENT = "mammon_sync";
	
	private static final AtomicReference<Npc> _lastSpawn = new AtomicReference<>();
	
	private BlacksmithOfMammon()
	{
		addFirstTalkId(BLACKSMITH);
		onEvent(SYNC_EVENT, null, null);
		startQuestTimer(SYNC_EVENT, SYNC_PERIOD_MS, null, null, true);
	}
	
	@Override
	public String onEvent(String event, Npc npc, Player player)
	{
		String htmltext = null;
		switch (event)
		{
			case "31126.html":
			case "31126-01.html":
			case "31126-02.html":
			case "31126-03.html":
			case "31126-04.html":
			{
				htmltext = event;
				break;
			}
			case SYNC_EVENT:
			{
				AutoSpawnHandler.syncMammonGiran(BLACKSMITH, _lastSpawn);
				break;
			}
		}
		return htmltext;
	}
	
	public static void main(String[] args)
	{
		new BlacksmithOfMammon();
	}
}
