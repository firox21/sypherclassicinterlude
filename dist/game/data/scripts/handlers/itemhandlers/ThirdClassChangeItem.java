package handlers.itemhandlers;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;

import org.syphercore.Config;
import org.syphercore.gameserver.data.xml.CategoryData;
import org.syphercore.gameserver.data.xml.ClassListData;
import org.syphercore.gameserver.data.xml.SkillData;
import org.syphercore.gameserver.data.xml.SkillTreeData;
import org.syphercore.gameserver.enums.CategoryType;
import org.syphercore.gameserver.enums.ClassId;
import org.syphercore.gameserver.handler.IItemHandler;
import org.syphercore.gameserver.model.SkillLearn;
import org.syphercore.gameserver.model.actor.Playable;
import org.syphercore.gameserver.model.actor.Player;
import org.syphercore.gameserver.model.item.instance.Item;
import org.syphercore.gameserver.network.serverpackets.PlaySound;

/**
 * PrimeShop paid third class transfer (item 55001). Bypasses retail quest; does not use free ClassMaster.
 * @author Dorn
 */
public class ThirdClassChangeItem implements IItemHandler
{
	public static final int ITEM_ID = 55001;

	private static final int IDENTITY_CRISIS_SKILL_ID = 1570;
	private static final int MIN_LEVEL_FOR_TRANSFER = 75;

	@Override
	public boolean useItem(final Playable playable, final Item item, final boolean forceUse)
	{
		final Player player = playable.asPlayer();
		if ((player == null) || (item == null) || (item.getId() != ITEM_ID))
		{
			return false;
		}

		if (player.getLevel() < MIN_LEVEL_FOR_TRANSFER)
		{
			player.sendMessage("You must be at least level " + MIN_LEVEL_FOR_TRANSFER + " to use this scroll.");
			return false;
		}
		if (player.isTransformed() || player.isSubclassLocked() || player.isAffectedBySkill(IDENTITY_CRISIS_SKILL_ID))
		{
			player.sendMessage("You cannot change class right now.");
			return false;
		}
		if (player.isInCategory(CategoryType.FOURTH_CLASS_GROUP) || player.isInCategory(CategoryType.SIXTH_CLASS_GROUP))
		{
			player.sendMessage("You already have your final class for this path (or higher).");
			return false;
		}
		if (!player.isInCategory(CategoryType.THIRD_CLASS_GROUP))
		{
			player.sendMessage("You must complete your second class transfer before using this item (for example Gladiator or Hawkeye).");
			return false;
		}

		final int targetClassId = resolveFourthProfessionClassId(player);
		if (targetClassId < 0)
		{
			player.sendMessage("No third class is available for your current profession.");
			return false;
		}

		if (!applyFourthProfession(player, targetClassId))
		{
			player.sendMessage("Class transfer failed.");
			return false;
		}

		player.destroyItem("ThirdClassChangeItem", item, 1, player, true);
		player.sendPacket(new PlaySound("ItemSound.quest_fanfare_2"));
		player.sendMessage("You have obtained your third class: " + ClassListData.getInstance().getClass(targetClassId).getClassName() + ".");
		return true;
	}

	private static int resolveFourthProfessionClassId(final Player player)
	{
		final Set<Integer> fourthIds = CategoryData.getInstance().getCategoryByType(CategoryType.FOURTH_CLASS_GROUP);
		if (fourthIds == null)
		{
			return -1;
		}
		final ClassId current = player.getClassId();
		final List<Integer> candidates = new ArrayList<>();
		for (final int id : fourthIds)
		{
			final ClassId cid = ClassId.getClassId(id);
			if ((cid != null) && (cid.getParent() == current))
			{
				candidates.add(id);
			}
		}
		if (candidates.isEmpty())
		{
			return -1;
		}
		Collections.sort(candidates);
		return candidates.get(0);
	}

	private static boolean applyFourthProfession(final Player player, final int classId)
	{
		if (!CategoryData.getInstance().isInCategory(CategoryType.FOURTH_CLASS_GROUP, classId))
		{
			return false;
		}
		final ClassId cid = ClassId.getClassId(classId);
		if ((cid == null) || (cid.getParent() != player.getClassId()))
		{
			return false;
		}

		player.setClassId(classId);
		if (player.isSubClassActive())
		{
			player.getSubClasses().get(player.getClassIndex()).setClassId(player.getActiveClass());
		}
		else
		{
			player.setBaseClass(player.getActiveClass());
		}
		if (player.isInCategory(CategoryType.SIXTH_CLASS_GROUP))
		{
			SkillTreeData.getInstance().cleanSkillUponAwakening(player);
			for (final SkillLearn skill : SkillTreeData.getInstance().getRaceSkillTree(player.getRace()))
			{
				player.addSkill(SkillData.getInstance().getSkill(skill.getSkillId(), skill.getSkillLevel()), true);
			}
		}
		if (Config.AUTO_LEARN_SKILLS)
		{
			player.giveAvailableSkills(Config.AUTO_LEARN_FS_SKILLS, true, Config.AUTO_LEARN_SKILLS_WITHOUT_ITEMS);
		}
		player.store(false);
		player.broadcastUserInfo();
		player.sendSkillList();
		return true;
	}
}
