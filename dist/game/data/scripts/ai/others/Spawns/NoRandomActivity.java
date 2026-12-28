package ai.others.Spawns;

import org.syphercore.gameserver.model.Spawn;
import org.syphercore.gameserver.model.StatSet;
import org.syphercore.gameserver.model.actor.Npc;
import org.syphercore.gameserver.model.spawns.SpawnGroup;
import org.syphercore.gameserver.model.spawns.SpawnTemplate;

import ai.AbstractNpcAI;

public class NoRandomActivity extends AbstractNpcAI
{
	private NoRandomActivity()
	{
	}
	
	@Override
	public void onSpawnNpc(SpawnTemplate template, SpawnGroup group, Npc npc)
	{
		final StatSet parameters = template.getParameters();
		if (parameters == null)
		{
			return;
		}
		
		npc.setRandomAnimation(!parameters.getBoolean("disableRandomAnimation", false));
		final boolean randomWalk = !parameters.getBoolean("disableRandomWalk", false);
		npc.setRandomWalking(randomWalk);
		
		final Spawn spawn = npc.getSpawn();
		if (spawn == null)
		{
			return;
		}
		
		spawn.setRandomWalking(randomWalk);
	}
	
	public static void main(String[] args)
	{
		new NoRandomActivity();
	}
}
