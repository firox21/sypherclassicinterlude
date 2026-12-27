package org.emrgcore.gameserver.model.actor.status;

import org.emrgcore.gameserver.ai.CtrlEvent;
import org.emrgcore.gameserver.model.actor.Creature;
import org.emrgcore.gameserver.model.actor.instance.Pet;
import org.emrgcore.gameserver.network.SystemMessageId;
import org.emrgcore.gameserver.network.serverpackets.SystemMessage;

public class PetStatus extends SummonStatus
{
	private int _currentFed = 0; // Current Fed of the Pet
	
	public PetStatus(Pet activeChar)
	{
		super(activeChar);
	}
	
	@Override
	public void reduceHp(double value, Creature attacker)
	{
		reduceHp(value, attacker, true, false, false);
	}
	
	@Override
	public void reduceHp(double value, Creature attacker, boolean awake, boolean isDOT, boolean isHpConsumption)
	{
		final Pet pet = getActiveChar();
		if (pet.isDead())
		{
			return;
		}
		
		super.reduceHp(value, attacker, awake, isDOT, isHpConsumption);
		
		if (attacker != null)
		{
			if (!isDOT && (pet.getOwner() != null))
			{
				final SystemMessage sm = new SystemMessage(SystemMessageId.YOUR_PET_RECEIVED_S2_DAMAGE_BY_C1);
				sm.addString(attacker.getName());
				sm.addInt((int) value);
				pet.sendPacket(sm);
			}
			pet.getAI().notifyEvent(CtrlEvent.EVT_ATTACKED, attacker);
		}
	}
	
	public int getCurrentFed()
	{
		return _currentFed;
	}
	
	public void setCurrentFed(int value)
	{
		_currentFed = value;
	}
	
	@Override
	public Pet getActiveChar()
	{
		return super.getActiveChar().asPet();
	}
}
