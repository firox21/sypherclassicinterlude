package handlers.itemhandlers;

import java.util.List;

import org.emrgcore.Config;
import org.emrgcore.gameserver.enums.ItemSkillType;
import org.emrgcore.gameserver.handler.IItemHandler;
import org.emrgcore.gameserver.instancemanager.CastleManorManager;
import org.emrgcore.gameserver.model.SeedTemplate;
import org.emrgcore.gameserver.model.WorldObject;
import org.emrgcore.gameserver.model.actor.Playable;
import org.emrgcore.gameserver.model.actor.Player;
import org.emrgcore.gameserver.model.actor.instance.Chest;
import org.emrgcore.gameserver.model.actor.instance.Monster;
import org.emrgcore.gameserver.model.holders.ItemSkillHolder;
import org.emrgcore.gameserver.model.item.instance.Item;
import org.emrgcore.gameserver.model.siege.Castle;
import org.emrgcore.gameserver.network.SystemMessageId;
import org.emrgcore.gameserver.network.serverpackets.ActionFailed;

public class Seed implements IItemHandler {
	public @Override final boolean useItem(final Playable playable, final Item item, final boolean forceUse) {
		if (!Config.ALLOW_MANOR)
			return false;
		if (!playable.isPlayer()) {
			playable.sendPacket(SystemMessageId.YOUR_PET_CANNOT_CARRY_THIS_ITEM);
			return false;
		}
		final WorldObject tgt = playable.getTarget();
		if (tgt == null || !tgt.isNpc()) {
			playable.sendPacket(SystemMessageId.INVALID_TARGET);
			return false;
		}
		if (!tgt.isMonster() || tgt.asMonster().isRaid() || tgt instanceof Chest) {
			playable.sendPacket(SystemMessageId.THE_TARGET_IS_UNAVAILABLE_FOR_SEEDING);
			return false;
		}
		final Monster target = tgt.asMonster();
		if (target.isDead()) {
			playable.sendPacket(SystemMessageId.INVALID_TARGET);
			return false;
		}
		if (target.isSeeded()) {
			playable.sendPacket(ActionFailed.STATIC_PACKET);
			return false;
		}
		final SeedTemplate seed = CastleManorManager.getInstance().getSeed(item.getId());
		if (seed == null)
			return false;
		final Castle taxCastle = target.getTaxCastle();
		if (taxCastle == null || seed.getCastleId() != taxCastle.getResidenceId()) {
			playable.sendPacket(SystemMessageId.THIS_SEED_MAY_NOT_BE_SOWN_HERE);
			return false;
		}
		final Player player = playable.asPlayer();
		target.setSeeded(seed, player);
		final List<ItemSkillHolder> skills = item.getTemplate().getSkills(ItemSkillType.NORMAL);
		if (skills == null)
			return false;
		skills.forEach(holder -> player.useMagic(holder.getSkill(), item, false, false));
		return true;
	}
}