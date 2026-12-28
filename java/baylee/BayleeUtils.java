package baylee;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;

import org.syphercore.Config;
import org.syphercore.gameserver.data.xml.NpcData;
import org.syphercore.gameserver.model.actor.templates.NpcTemplate;

/**
 * @author THEWIZARDLIZ
 **/
public class BayleeUtils {
	public static final List<String> parseTextFileToString(final String path) {
		final File file = new File(Config.DATAPACK_ROOT, path);
		if (file.exists()) {
			try {
				return Files.readAllLines(file.toPath(), StandardCharsets.UTF_8);
			} catch (final Exception e) {
				e.printStackTrace();
			}
		}
		else {
			System.out.println("File not found: " + file.getAbsolutePath());
		}
		return new ArrayList<>();
	}

	public static final File writeToFile(final String path, final boolean log, final String... input) {
		final File file = new File(Config.DATAPACK_ROOT, path);
		try {
			final File parentDir = file.getParentFile();
			if (!parentDir.exists())
				parentDir.mkdirs();
			final BufferedWriter writer = new BufferedWriter(new FileWriter(file));
			for (final String inp : input) {
				writer.write(inp);
			}
			writer.close();
			return file;
		} catch (final Exception e) {
			e.printStackTrace();
		} finally {
			System.out.println("Wrote to file: " + file.getAbsolutePath());
		}
		return null;
	}

	public static final File writeToFile(final String path, final String input) {
		return writeToFile(path, false, input);
	}

	private static final String DEFAULT_NPC_TITLE_COLOR = "9CE8A9FF";
	private static final String AGGRO_NPC_TITLE_COLOR = "5555FFFF";
	private static final String SOCIAL_NPC_TITLE_COLOR = "FF9400FF";
	private static final String RAID_QUEST_NPC_TITLE_COLOR = "3F8BFEFF";

	public static void updateNpcTitleColors(final boolean colorAggro, final boolean colorSocial) {
		final StringBuilder sb = new StringBuilder();
		for (String s : BayleeUtils.parseTextFileToString("data/_temp/npcname.txt")) {
			final String oldNickColor = SystemParserHandler.handleNormalFullLine(s, "nickcolor");
			if (oldNickColor.equals(RAID_QUEST_NPC_TITLE_COLOR)) {
				sb.append(s).append("\n");
				continue;
			}
			final int npcId = Integer.parseInt(SystemParserHandler.handleNormalFullLine(s, "id"));
			final NpcTemplate npc = NpcData.getInstance().getTemplate(npcId);
			if (npc == null || npc.isRaid() || npc.isNpc()) {
				sb.append(s).append("\n");
				continue;
			}
			if (npc.isMonster()) {
				if (colorAggro && npc.isAggressive())
					s = s.replace("nickcolor=" + oldNickColor, "nickcolor=" + AGGRO_NPC_TITLE_COLOR);
				else if (colorSocial && (npc.getClans() != null && !npc.getClans().isEmpty() || npc.getClanHelpRange() > 0))
					s = s.replace("nickcolor=" + oldNickColor, "nickcolor=" + SOCIAL_NPC_TITLE_COLOR);
				else
					s = s.replace("nickcolor=" + oldNickColor, "nickcolor=" + DEFAULT_NPC_TITLE_COLOR);
			}
			sb.append(s).append("\n");
		}
		writeToFile("data/_temp/npcname_out.txt", sb.toString());
	}
}