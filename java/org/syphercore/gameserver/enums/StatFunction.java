package org.syphercore.gameserver.enums;

public enum StatFunction
{
	ADD("Add", 30),
	DIV("Div", 20),
	ENCHANT("Enchant", 0),
	ENCHANTHP("EnchantHp", 40),
	MUL("Mul", 20),
	SET("Set", 0),
	SUB("Sub", 30);
	
	private final String _name;
	private final int _order;
	
	StatFunction(String name, int order)
	{
		_name = name;
		_order = order;
	}
	
	public String getName()
	{
		return _name;
	}
	
	public int getOrder()
	{
		return _order;
	}
}
