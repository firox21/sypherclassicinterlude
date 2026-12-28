package handlers.actionhandlers;

import org.syphercore.gameserver.ai.CtrlIntention;
import org.syphercore.gameserver.enums.InstanceType;
import org.syphercore.gameserver.handler.IActionHandler;
import org.syphercore.gameserver.model.WorldObject;
import org.syphercore.gameserver.model.actor.Player;

public class ArtefactAction implements IActionHandler
{
	/**
	 * Manage actions when a player click on the Artefact.<br>
	 * <br>
	 * <b><u>Actions</u>:</b><br>
	 * <li>Set the Npc as target of the Player player (if necessary)</li>
	 * <li>Send a Server->Client packet MyTargetSelected to the Player player (display the select window)</li>
	 * <li>Send a Server->Client packet ValidateLocation to correct the Npc position and heading on the client</li><br>
	 * <br>
	 * <b><u>Example of use</u>:</b><br>
	 * <li>Client packet : Action, AttackRequest</li>
	 */
	@Override
	public boolean action(Player player, WorldObject target, boolean interact)
	{
		if (!target.asNpc().canTarget(player))
		{
			return false;
		}
		if (player.getTarget() != target)
		{
			player.setTarget(target);
		}
		// Calculate the distance between the Player and the Npc
		else if (interact && !target.asNpc().canInteract(player))
		{
			// Notify the Player AI with AI_INTENTION_INTERACT
			player.getAI().setIntention(CtrlIntention.AI_INTENTION_INTERACT, target);
		}
		return true;
	}
	
	@Override
	public InstanceType getInstanceType()
	{
		return InstanceType.Artefact;
	}
}