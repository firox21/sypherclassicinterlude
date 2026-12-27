package handlers.bypasshandlers;

import org.emrgcore.gameserver.handler.IBypassHandler;
import org.emrgcore.gameserver.model.actor.Creature;
import org.emrgcore.gameserver.model.actor.Npc;
import org.emrgcore.gameserver.model.actor.Player;
import org.emrgcore.gameserver.model.skill.CommonSkill;
import org.emrgcore.gameserver.model.skill.SkillCaster;

public class SupportBlessing implements IBypassHandler
{
	private static final String[] COMMANDS =
	{
		"GiveBlessing"
	};
	
	@Override
	public boolean useBypass(String command, Player player, Creature target)
	{
		if (!target.isNpc())
		{
			return false;
		}
		
		final Npc npc = target.asNpc();
		
		// If the player is too high level, display a message and return
		if ((player.getLevel() > 39) || (player.getClassId().level() >= 2))
		{
			npc.showChatWindow(player, "data/html/default/SupportBlessingHighLevel.htm");
			return true;
		}
		npc.setTarget(player);
		SkillCaster.triggerCast(npc, player, CommonSkill.BLESSING_OF_PROTECTION.getSkill());
		return false;
	}
	
	@Override
	public String[] getBypassList()
	{
		return COMMANDS;
	}
}