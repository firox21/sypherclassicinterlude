package org.syphercore.gameserver.model.actor.instance;

import org.syphercore.gameserver.enums.InstanceType;
import org.syphercore.gameserver.model.actor.templates.NpcTemplate;

public class Adventurer extends Folk
{
	public Adventurer(NpcTemplate template)
	{
		super(template);
		setInstanceType(InstanceType.Adventurer);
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
		return "data/html/adventurer_guildsman/" + pom + ".htm";
	}
}