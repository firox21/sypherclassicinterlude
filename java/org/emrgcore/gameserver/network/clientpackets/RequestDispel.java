package org.emrgcore.gameserver.network.clientpackets;

import org.emrgcore.Config;
import org.emrgcore.gameserver.data.xml.SkillData;
import org.emrgcore.gameserver.enums.SkillFinishType;
import org.emrgcore.gameserver.model.actor.Player;
import org.emrgcore.gameserver.model.actor.Summon;
import org.emrgcore.gameserver.model.skill.AbnormalType;
import org.emrgcore.gameserver.model.skill.Skill;

public class RequestDispel extends ClientPacket {
	private int _objectId;
	private int _skillId;
	private int _skillLevel;
	private int _skillSubLevel;

	protected @Override void readImpl() {
		_objectId = readInt();
		_skillId = readInt();
		_skillLevel = readShort();
		_skillSubLevel = readShort();
	}

	protected @Override void runImpl() {
		if (_skillId <= 0 || _skillLevel <= 0)
			return;
		final Player player = getPlayer();
		if (player == null)
			return;
		final Skill skill = SkillData.getInstance().getSkill(_skillId, _skillLevel, _skillSubLevel);
		if (skill == null || !skill.canBeDispelled() || skill.isDebuff() || skill.getAbnormalType() == AbnormalType.TRANSFORM)
			return;
		if (skill.isDance() && !Config.DANCE_CANCEL_BUFF)
			return;
		if (player.getObjectId() == _objectId) {
			player.stopSkillEffects(SkillFinishType.REMOVED, _skillId);
			return;
		}
		final Summon pet = player.getPet();
		if (pet != null && pet.getObjectId() == _objectId) {
			pet.stopSkillEffects(SkillFinishType.REMOVED, _skillId);
		}
		final Summon servitor = player.getServitor(_objectId);
		if (servitor != null)
			servitor.stopSkillEffects(SkillFinishType.REMOVED, _skillId);
	}
}