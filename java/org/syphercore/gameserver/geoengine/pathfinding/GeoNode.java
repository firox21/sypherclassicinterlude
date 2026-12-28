package org.syphercore.gameserver.geoengine.pathfinding;

public class GeoNode
{
	private GeoLocation _location;
	private GeoNode _parent;
	private GeoNode _next = null;
	private boolean _isInUse = true;
	private float _cost = -1000;
	
	// A* specific costs.
	private double _gCost = -1; // Actual cost from start.
	private double _hCost = 0; // Heuristic cost to target.
	private double _fCost = 0; // Total cost (G + H).
	
	public GeoNode(GeoLocation location)
	{
		_location = location;
	}
	
	public void setParent(GeoNode parent)
	{
		_parent = parent;
	}
	
	public GeoNode getParent()
	{
		return _parent;
	}
	
	public GeoLocation getLocation()
	{
		return _location;
	}
	
	public void setLoc(GeoLocation location)
	{
		_location = location;
	}
	
	public boolean isInUse()
	{
		return _isInUse;
	}
	
	public void setInUse()
	{
		_isInUse = true;
	}
	
	public GeoNode getNext()
	{
		return _next;
	}
	
	public void setNext(GeoNode next)
	{
		_next = next;
	}
	
	public float getCost()
	{
		return _cost;
	}
	
	public void setCost(double cost)
	{
		_cost = (float) cost;
	}
	
	/*
	 * Gets the G cost (actual cost from start to this node).
	 * @return the G cost
	 */
	public double getGCost()
	{
		return _gCost;
	}
	
	/**
	 * Sets the G cost (actual cost from start to this node).
	 * @param gCost the G cost to set
	 */
	public void setGCost(double gCost)
	{
		_gCost = gCost;
	}
	
	/**
	 * Gets the H cost (heuristic cost from this node to target).
	 * @return the H cost
	 */
	public double getHCost()
	{
		return _hCost;
	}
	
	/**
	 * Sets the H cost (heuristic cost from this node to target).
	 * @param hCost the H cost to set
	 */
	public void setHCost(double hCost)
	{
		_hCost = hCost;
	}
	
	/**
	 * Gets the F cost (total cost = G cost + H cost).
	 * @return the F cost
	 */
	public double getFCost()
	{
		return _fCost;
	}
	
	/**
	 * Calculates and updates the F cost based on current G and H costs.
	 */
	public void calculateFCost()
	{
		_fCost = _gCost + _hCost;
	}
	
	/**
	 * Resets all A* costs to initial values.
	 */
	public void resetCosts()
	{
		_gCost = -1;
		_hCost = 0;
		_fCost = 0;
	}
	
	public void free()
	{
		setParent(null);
		_cost = -1000;
		_isInUse = false;
		_next = null;
		// Reset A* costs when freeing the node.
		resetCosts();
	}
	
	@Override
	public int hashCode()
	{
		return (31 * 1) + ((_location == null) ? 0 : _location.hashCode());
	}
	
	@Override
	public boolean equals(Object obj)
	{
		if (this == obj)
		{
			return true;
		}
		if (obj == null)
		{
			return false;
		}
		if (!(obj instanceof GeoNode))
		{
			return false;
		}
		final GeoNode other = (GeoNode) obj;
		if (_location == null)
		{
			if (other._location != null)
			{
				return false;
			}
		}
		else if (!_location.equals(other._location))
		{
			return false;
		}
		return true;
	}
}