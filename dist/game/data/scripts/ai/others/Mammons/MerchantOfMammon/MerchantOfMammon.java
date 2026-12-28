package ai.others.Mammons.MerchantOfMammon;

import java.util.concurrent.atomic.AtomicReference;

import org.syphercore.gameserver.model.AutoSpawnHandler;
import org.syphercore.gameserver.model.actor.Npc;
import org.syphercore.gameserver.model.actor.Player;

import ai.AbstractNpcAI;

public class MerchantOfMammon extends AbstractNpcAI
{
	private static final int MERCHANT = 31113;
	private static final int SYNC_PERIOD_MS = 60000;
	private static final String SYNC_EVENT = "mammon_sync";
	
	private static final AtomicReference<Npc> _lastSpawn = new AtomicReference<>();
	
	private MerchantOfMammon()
	{
		addFirstTalkId(MERCHANT);
		onEvent(SYNC_EVENT, null, null);
		startQuestTimer(SYNC_EVENT, SYNC_PERIOD_MS, null, null, true);
	}
	
	@Override
	public String onEvent(String event, Npc npc, Player player)
	{
		String htmltext = null;
		switch (event)
		{
			case "31113.html":
			case "31113-01.html":
			case "31113-02.html":
			{
				htmltext = event;
				break;
			}
			case SYNC_EVENT:
			{
				AutoSpawnHandler.syncMammonGiran(MERCHANT, _lastSpawn);
				break;
			}
		}
		return htmltext;
	}
	
	public static void main(String[] args)
	{
		new MerchantOfMammon();
	}
}
