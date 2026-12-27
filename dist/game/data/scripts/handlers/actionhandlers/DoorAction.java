package handlers.actionhandlers;

import org.emrgcore.gameserver.ai.CtrlIntention;
import org.emrgcore.gameserver.data.xml.ClanHallData;
import org.emrgcore.gameserver.enums.InstanceType;
import org.emrgcore.gameserver.handler.IActionHandler;
import org.emrgcore.gameserver.model.WorldObject;
import org.emrgcore.gameserver.model.actor.Npc;
import org.emrgcore.gameserver.model.actor.Player;
import org.emrgcore.gameserver.model.actor.instance.Door;
import org.emrgcore.gameserver.model.clan.Clan;
import org.emrgcore.gameserver.model.holders.DoorRequestHolder;
import org.emrgcore.gameserver.model.residences.ClanHall;
import org.emrgcore.gameserver.network.serverpackets.ConfirmDlg;

public class DoorAction implements IActionHandler
{
	@Override
	public boolean action(Player player, WorldObject target, boolean interact)
	{
		// Check if the Player already target the Npc
		if (player.getTarget() != target)
		{
			player.setTarget(target);
		}
		else if (interact)
		{
			final Door door = target.asDoor();
			final ClanHall clanHall = ClanHallData.getInstance().getClanHallByDoorId(door.getId());
			// MyTargetSelected my = new MyTargetSelected(getObjectId(), player.getLevel());
			// player.sendPacket(my);
			final Clan clan = player.getClan();
			if (target.isAutoAttackable(player))
			{
				if (Math.abs(player.getZ() - target.getZ()) < 400)
				{
					player.getAI().setIntention(CtrlIntention.AI_INTENTION_ATTACK, target);
				}
			}
			else if ((clan != null) && (clanHall != null) && (player.getClanId() == clanHall.getOwnerId()))
			{
				if (!door.isInsideRadius2D(player, Npc.INTERACTION_DISTANCE))
				{
					player.getAI().setIntention(CtrlIntention.AI_INTENTION_INTERACT, target);
				}
				else
				{
					player.addScript(new DoorRequestHolder(door));
					if (!door.isOpen())
					{
						player.sendPacket(new ConfirmDlg(1140));
					}
					else
					{
						player.sendPacket(new ConfirmDlg(1141));
					}
				}
			}
			else if ((clan != null) && (target.asDoor().getFort() != null) && (clan == target.asDoor().getFort().getOwnerClan()) && target.asDoor().isOpenableBySkill() && !target.asDoor().getFort().getSiege().isInProgress())
			{
				if (!target.asCreature().isInsideRadius2D(player, Npc.INTERACTION_DISTANCE))
				{
					player.getAI().setIntention(CtrlIntention.AI_INTENTION_INTERACT, target);
				}
				else
				{
					player.addScript(new DoorRequestHolder(target.asDoor()));
					if (!target.asDoor().isOpen())
					{
						player.sendPacket(new ConfirmDlg(1140));
					}
					else
					{
						player.sendPacket(new ConfirmDlg(1141));
					}
				}
			}
		}
		return true;
	}
	
	@Override
	public InstanceType getInstanceType()
	{
		return InstanceType.Door;
	}
}
