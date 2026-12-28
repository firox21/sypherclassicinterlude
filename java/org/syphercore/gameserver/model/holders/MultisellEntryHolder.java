package org.syphercore.gameserver.model.holders;

import java.util.Collections;
import java.util.List;

import org.syphercore.gameserver.data.xml.ItemData;
import org.syphercore.gameserver.model.item.ItemTemplate;

public class MultisellEntryHolder
{
	private final boolean _stackable;
	private final List<ItemChanceHolder> _ingredients;
	private final List<ItemChanceHolder> _products;
	
	public MultisellEntryHolder(List<ItemChanceHolder> ingredients, List<ItemChanceHolder> products)
	{
		_ingredients = Collections.unmodifiableList(ingredients);
		_products = Collections.unmodifiableList(products);
		
		for (ItemChanceHolder product : products)
		{
			final ItemTemplate item = ItemData.getInstance().getTemplate(product.getId());
			if ((item == null) || !item.isStackable())
			{
				_stackable = false;
				return;
			}
		}
		_stackable = true;
	}
	
	public List<ItemChanceHolder> getIngredients()
	{
		return _ingredients;
	}
	
	public List<ItemChanceHolder> getProducts()
	{
		return _products;
	}
	
	public boolean isStackable()
	{
		return _stackable;
	}
}