package org.syphercore.gameserver.model.primeshop;

import org.syphercore.Config;
import org.syphercore.gameserver.enums.CategoryType;
import org.syphercore.gameserver.model.actor.Player;
import org.syphercore.gameserver.model.quest.QuestState;

/**
 * Checks the services of the shop before any coins are taken.<br>
 * The scrolls cannot be traded or sold, so a player who cannot use one would have paid for nothing.<br>
 * The rules follow the item handlers CustomServiceItem, ThirdClassChangeItem and VoteVipItem.
 */
public class PrimeShopService
{
	private static final int THIRD_CLASS_CHANGE = 55001;
	private static final int RECOMMENDATIONS_200 = 55003;
	private static final int CHANGE_CHARACTER_NAME = 55007;
	private static final int SUB_CLASS_QUEST = 55008;
	private static final int NOBLESSE_QUEST = 55009;
	private static final int REMOVE_PK_SCROLL = 55010;
	private static final int SUB_TO_MAIN_CLASS = 55011;
	private static final int VIP_SCROLL_1_DAY = 55013;
	private static final int VIP_SCROLL_3_DAYS = 55014;
	private static final int VIP_SCROLL_1_WEEK = 55015;
	private static final int VIP_SCROLL_1_MONTH = 55016;
	
	private static final int MIN_LEVEL = 75;
	private static final int MAX_RECOMMENDATIONS = 255;
	private static final int BARAKIEL_COND = 4;
	private static final long RENAME_COOLDOWN = 30L * 24 * 60 * 60 * 1000;
	private static final String LAST_RENAME_VAR = "PREMIUM_LAST_CHAR_RENAME";
	
	private PrimeShopService()
	{
	}
	
	/**
	 * @param group the product
	 * @return {@code true} if only the buyer's own state tells whether the product is of any use, so it cannot be a gift
	 */
	public static boolean isPersonal(PrimeShopGroup group)
	{
		for (PrimeShopItem item : group.getItems())
		{
			switch (item.getId())
			{
				case THIRD_CLASS_CHANGE:
				case RECOMMENDATIONS_200:
				case CHANGE_CHARACTER_NAME:
				case SUB_CLASS_QUEST:
				case NOBLESSE_QUEST:
				case REMOVE_PK_SCROLL:
				case SUB_TO_MAIN_CLASS:
				{
					return true;
				}
			}
		}
		return false;
	}
	
	/**
	 * @param player the buyer
	 * @param group the product
	 * @param count how many the player wants
	 * @return why the player has no use for the purchase, or {@code null} if it can go on
	 */
	public static String getRefusal(Player player, PrimeShopGroup group, int count)
	{
		for (PrimeShopItem item : group.getItems())
		{
			final long total = player.getInventory().getInventoryItemCount(item.getId(), -1) + (item.getCount() * count);
			final String refusal = getRefusal(player, item.getId(), total);
			if (refusal != null)
			{
				return refusal;
			}
		}
		return null;
	}
	
	private static String getRefusal(Player player, int itemId, long total)
	{
		switch (itemId)
		{
			case THIRD_CLASS_CHANGE:
			{
				if (player.getLevel() < MIN_LEVEL)
				{
					return "You must be at least level " + MIN_LEVEL + " to use this scroll.";
				}
				if (!player.isInCategory(CategoryType.THIRD_CLASS_GROUP))
				{
					return "Your current class cannot make its third class transfer now.";
				}
				return onlyOne(total);
			}
			case RECOMMENDATIONS_200:
			{
				final int missing = MAX_RECOMMENDATIONS - player.getRecomHave();
				if (missing <= 0)
				{
					return "You already have the maximum of " + MAX_RECOMMENDATIONS + " recommendations.";
				}
				return total > ((missing + 199) / 200) ? "You do not need that many, " + MAX_RECOMMENDATIONS + " recommendations is the maximum." : null;
			}
			case CHANGE_CHARACTER_NAME:
			{
				if ((System.currentTimeMillis() - player.getVariables().getLong(LAST_RENAME_VAR, 0)) < RENAME_COOLDOWN)
				{
					return "You can change your name only once every 30 days.";
				}
				return onlyOne(total);
			}
			case SUB_CLASS_QUEST:
			{
				if (player.getLevel() < MIN_LEVEL)
				{
					return "You must be at least level " + MIN_LEVEL + " to use this item.";
				}
				if (player.isNoble() || (isCompleted(player, "Q00234_FatesWhisper") && isCompleted(player, "Q00235_MimirsElixir")))
				{
					return "You can already add a subclass.";
				}
				return onlyOne(total);
			}
			case NOBLESSE_QUEST:
			{
				if (player.getLevel() < MIN_LEVEL)
				{
					return "You must be at least level " + MIN_LEVEL + " to use this item.";
				}
				final QuestState quest = player.getQuestState("Q00246_PossessorOfAPreciousSoul3");
				if (player.isNoble() || ((quest != null) && (quest.isCompleted() || (quest.getCond() >= BARAKIEL_COND))))
				{
					return "You have already passed this step of the Noblesse quest.";
				}
				return onlyOne(total);
			}
			case REMOVE_PK_SCROLL:
			{
				// A scroll removes at least one.
				return total > player.getPkKills() ? "You do not have enough PK count for that many scrolls." : null;
			}
			case SUB_TO_MAIN_CLASS:
			{
				return player.getSubClasses().isEmpty() ? "You need at least one subclass." : onlyOne(total);
			}
			case VIP_SCROLL_1_DAY:
			case VIP_SCROLL_3_DAYS:
			case VIP_SCROLL_1_WEEK:
			case VIP_SCROLL_1_MONTH:
			{
				return Config.VIP_SYSTEM_ENABLED ? null : "VIP is not available on this server.";
			}
			default:
			{
				return null;
			}
		}
	}
	
	private static String onlyOne(long total)
	{
		return total > 1 ? "You can hold only one of these at a time." : null;
	}
	
	private static boolean isCompleted(Player player, String questName)
	{
		final QuestState quest = player.getQuestState(questName);
		return (quest != null) && quest.isCompleted();
	}
}
