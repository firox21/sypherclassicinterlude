package custom.RaidbossInfo;

import java.util.ArrayList;
import java.util.List;

import org.syphercore.gameserver.data.SpawnTable;
import org.syphercore.gameserver.data.xml.NpcData;
import org.syphercore.gameserver.model.Spawn;
import org.syphercore.gameserver.model.actor.Npc;
import org.syphercore.gameserver.model.actor.Player;
import org.syphercore.gameserver.model.actor.templates.NpcTemplate;
import org.syphercore.gameserver.util.Util;

import ai.AbstractNpcAI;

/**
 * Raidboss Info AI.<br>
 * Original Jython script Kerberos.
 */
public class RaidbossInfo extends AbstractNpcAI
{
	// @formatter:off
	private static final int[] NPC =
	{
		31729, 31730, 31731, 31732, 31733, 31734, 31735, 31736, 31737, 31738,
		31739, 31740, 31741, 31742, 31743, 31744, 31745, 31746, 31747, 31748,
		31750, 31751, 31752, 31755, 31756, 31757, 31758,
		31759, 31760, 31761, 31762, 31763, 31764, 31765, 31766, 31767, 31768,
		31769, 31770, 31771, 31772, 31773, 31774, 31775, 31776, 31777, 31778,
		31779, 31780, 31781, 31782, 31783, 31784, 31785, 31786, 31787, 31788,
		31789, 31790, 31791, 31792, 31793, 31794, 31795, 31796, 31797, 31798,
		31799, 31800, 31801, 31802, 31803, 31804, 31805, 31806, 31807, 31808,
		31809, 31810, 31811, 31812, 31813, 31814, 31815, 31816, 31817, 31818,
		31819, 31820, 31821, 31822, 31823, 31824, 31825, 31826, 31827, 31828,
		31829, 31830, 31831, 31832, 31833, 31834, 31835, 31836, 31837, 31838,
		31839, 31840, 31841
	};
	// @formatter:on
	private static final List<Integer> RAIDS = new ArrayList<>();
	
	private RaidbossInfo()
	{
		addStartNpc(NPC);
		addTalkId(NPC);
		
		// Add all Raid Bosses to RAIDS list
		for (NpcTemplate raid : NpcData.getInstance().getAllNpcOfClassType("RaidBoss"))
		{
			RAIDS.add(raid.getId());
		}
	}
	
	@Override
	public String onEvent(String event, Npc npc, Player player)
	{
		String htmltext = event;
		if (Util.isDigit(event))
		{
			htmltext = null;
			final int bossId = Integer.parseInt(event);
			if (RAIDS.contains(bossId))
			{
				int x = 0;
				int y = 0;
				int z = 0;
				final Spawn spawn = SpawnTable.getInstance().getAnySpawn(bossId);
				if (spawn != null)
				{
					x = spawn.getX();
					y = spawn.getY();
					z = spawn.getZ();
				}
				addRadar(player, x, y, z);
			}
		}
		return htmltext;
	}
	
	@Override
	public String onTalk(Npc npc, Player player)
	{
		return "info.htm";
	}
	
	public static void main(String[] args)
	{
		new RaidbossInfo();
	}
}
