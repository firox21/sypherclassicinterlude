package ai.others;

import org.syphercore.gameserver.model.actor.Npc;

import ai.AbstractNpcAI;

/**
 * See Through Silent Move AI.
 */
public class SeeThroughSilentMove extends AbstractNpcAI
{
	//@formatter:off
	private static final int[] MONSTERS =
	{
		20142, 18002, 29011
	};
	//@formatter:on
	
	private SeeThroughSilentMove()
	{
		addSpawnId(MONSTERS);
	}
	
	@Override
	public String onSpawn(Npc npc)
	{
		if (npc.isAttackable())
		{
			npc.asAttackable().setSeeThroughSilentMove(true);
		}
		return super.onSpawn(npc);
	}
	
	public static void main(String[] args)
	{
		new SeeThroughSilentMove();
	}
}
