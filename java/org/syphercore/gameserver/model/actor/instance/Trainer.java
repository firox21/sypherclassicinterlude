package org.syphercore.gameserver.model.actor.instance;

import org.syphercore.gameserver.enums.InstanceType;
import org.syphercore.gameserver.model.actor.templates.NpcTemplate;

public class Trainer extends Folk
{
	/**
	 * Creates a trainer.
	 * @param template the trainer NPC template
	 */
	public Trainer(NpcTemplate template)
	{
		super(template);
		setInstanceType(InstanceType.Trainer);
	}
	
	public String getHtmlPath(int npcId, int value)
	{
		String pom = "";
		if (value == 0)
		{
			pom = Integer.toString(npcId);
		}
		else
		{
			pom = npcId + "-" + value;
		}
		return "data/html/trainer/" + pom + ".htm";
	}
}