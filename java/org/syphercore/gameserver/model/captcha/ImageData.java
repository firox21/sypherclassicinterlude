package org.syphercore.gameserver.model.captcha;

import java.awt.image.BufferedImage;

public class ImageData
{
	public ImageData()
	{
	}
	
	public BufferedImage image;
	public String captchaText = "";
	public int captchaID = 0;
}
