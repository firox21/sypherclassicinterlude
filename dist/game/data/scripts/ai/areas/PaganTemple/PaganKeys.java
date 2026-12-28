package ai.areas.PaganTemple;

import org.syphercore.Config;
import org.syphercore.gameserver.model.actor.Npc;
import org.syphercore.gameserver.model.actor.Player;

import ai.AbstractNpcAI;

/**
 * Custom script to remove custom key drop from NPC XMLs.<br>
 * Used to access more conveniently Pagan Temple.
 */
public class PaganKeys extends AbstractNpcAI
{
	// Items
	private static final int ANTEROOM_KEY = 8273;
	private static final int CHAPEL_KEY = 8274;
	private static final int KEY_OF_DARKNESS = 8275;
	// NPCs
	private static final int ZOMBIE_WORKER = 22140;
	private static final int TRIOLS_LAYPERSON = 22142;
	private static final int TRIOLS_PRIEST = 22168;
	// Misc
	private static final int ANTEROOM_KEY_CHANCE = 10;
	private static final int CHAPEL_KEY_CHANCE = 10;
	private static final int KEY_OF_DARKNESS_CHANCE = 10;
	
	private PaganKeys()
	{
		addKillId(ZOMBIE_WORKER, TRIOLS_LAYPERSON, TRIOLS_PRIEST);
	}
	
	@Override
	public String onKill(Npc npc, Player killer, boolean isSummon)
	{
		switch (npc.getId())
		{
			case ZOMBIE_WORKER:
			{
				if (getRandom(100) < ANTEROOM_KEY_CHANCE)
				{
					if (Config.AUTO_LOOT)
					{
						giveItems(killer, ANTEROOM_KEY, 1);
					}
					else
					{
						npc.dropItem(killer, ANTEROOM_KEY, 1);
					}
				}
				break;
			}
			case TRIOLS_LAYPERSON:
			{
				if (getRandom(100) < CHAPEL_KEY_CHANCE)
				{
					if (Config.AUTO_LOOT)
					{
						giveItems(killer, CHAPEL_KEY, 1);
					}
					else
					{
						npc.dropItem(killer, CHAPEL_KEY, 1);
					}
				}
				break;
			}
			case TRIOLS_PRIEST:
			{
				if (getRandom(100) < KEY_OF_DARKNESS_CHANCE)
				{
					if (Config.AUTO_LOOT)
					{
						giveItems(killer, KEY_OF_DARKNESS, 1);
					}
					else
					{
						npc.dropItem(killer, KEY_OF_DARKNESS, 1);
					}
				}
				break;
			}
		}
		return super.onKill(npc, killer, isSummon);
	}
	
	public static void main(String[] args)
	{
		new PaganKeys();
	}
}
