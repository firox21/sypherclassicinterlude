package org.syphercore.gameserver.model.actor.instance;

import org.syphercore.gameserver.enums.InstanceType;
import org.syphercore.gameserver.model.actor.Player;
import org.syphercore.gameserver.model.actor.templates.NpcTemplate;
import org.syphercore.gameserver.model.sevensigns.SevenSigns;
import org.syphercore.gameserver.network.serverpackets.ActionFailed;
import org.syphercore.gameserver.network.serverpackets.NpcHtmlMessage;

public class DawnPriest extends SignsPriest
{
	/**
	 * Creates a dawn priest.
	 * @param template the dawn priest NPC template
	 */
	public DawnPriest(NpcTemplate template)
	{
		super(template);
		setInstanceType(InstanceType.DawnPriest);
	}
	
	@Override
	public void onBypassFeedback(Player player, String command)
	{
		if (command.startsWith("Chat"))
		{
			showChatWindow(player);
		}
		else
		{
			super.onBypassFeedback(player, command);
		}
	}
	
	@Override
	public void showChatWindow(Player player)
	{
		player.sendPacket(ActionFailed.STATIC_PACKET);
		
		String filename = SevenSigns.SEVEN_SIGNS_HTML_PATH;
		final int sealGnosisOwner = SevenSigns.getInstance().getSealOwner(SevenSigns.SEAL_GNOSIS);
		final int playerCabal = SevenSigns.getInstance().getPlayerCabal(player.getObjectId());
		final boolean isSealValidationPeriod = SevenSigns.getInstance().isSealValidationPeriod();
		final boolean isCompResultsPeriod = SevenSigns.getInstance().isCompResultsPeriod();
		final int recruitPeriod = SevenSigns.getInstance().getCurrentPeriod();
		final int compWinner = SevenSigns.getInstance().getCabalHighestScore();
		
		switch (playerCabal)
		{
			case SevenSigns.CABAL_DAWN:
			{
				if (isCompResultsPeriod)
				{
					filename += "dawn_priest_5.htm";
				}
				else if (recruitPeriod == 0)
				{
					filename += "dawn_priest_6.htm";
				}
				else if (isSealValidationPeriod)
				{
					if (compWinner == SevenSigns.CABAL_DAWN)
					{
						if (compWinner != sealGnosisOwner)
						{
							filename += "dawn_priest_2c.htm";
						}
						else
						{
							filename += "dawn_priest_2a.htm";
						}
					}
					else if (compWinner == SevenSigns.CABAL_NULL)
					{
						filename += "dawn_priest_2d.htm";
					}
					else
					{
						filename += "dawn_priest_2b.htm";
					}
				}
				else
				{
					filename += "dawn_priest_1b.htm";
				}
				break;
			}
			case SevenSigns.CABAL_DUSK:
			{
				if (isSealValidationPeriod)
				{
					filename += "dawn_priest_3a.htm";
				}
				else
				{
					filename += "dawn_priest_3b.htm";
				}
				break;
			}
			default:
			{
				if (isCompResultsPeriod)
				{
					filename += "dawn_priest_5.htm";
				}
				else if (recruitPeriod == 0)
				{
					filename += "dawn_priest_6.htm";
				}
				else if (isSealValidationPeriod)
				{
					if (compWinner == SevenSigns.CABAL_DAWN)
					{
						filename += "dawn_priest_4.htm";
					}
					else if (compWinner == SevenSigns.CABAL_NULL)
					{
						filename += "dawn_priest_2d.htm";
					}
					else
					{
						filename += "dawn_priest_2b.htm";
					}
				}
				else
				{
					filename += "dawn_priest_1a.htm";
				}
				break;
			}
		}
		
		final NpcHtmlMessage html = new NpcHtmlMessage(getObjectId());
		html.setFile(player, filename);
		html.replace("%objectId%", String.valueOf(getObjectId()));
		player.sendPacket(html);
	}
}