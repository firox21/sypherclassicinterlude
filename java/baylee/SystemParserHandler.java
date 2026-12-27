package baylee;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ThreadLocalRandom;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * @author THEWIZARDLIZ
 */
public class SystemParserHandler {
	private static final Pattern BRACKET_PATTERN = Pattern.compile("\\[(.*?)\\]");
	private static final Pattern CURLY_PATTERN = Pattern.compile("\\{(.*?)\\}");

	private static final String NAME_BEGIN_PREFIX = "name_begin";
	private static final char TAB = '\t';

	private static final int PATTERN_CACHE_SIZE = 32;
	private static final Map<String, Pattern> PATTERN_CACHE = new ConcurrentHashMap<>(PATTERN_CACHE_SIZE);

	public static final String handleBracket(final String data, final String lookfor) {
		if (data == null || lookfor == null)
			return "";
		final Pattern pattern = getCachedPattern("^" + Pattern.quote(lookfor) + "=\\[(.*?)\\]$");
		final Matcher matcher = pattern.matcher(data);
		return matcher.find() ? matcher.group(1) : "";
	}

	public static final String handleNormalFullLineR(final String data, final String regex) {
		if (data == null || regex == null)
			return "";
		final Pattern pattern = getCachedPattern(regex);
		final Matcher matcher = pattern.matcher(data);
		return matcher.find() ? matcher.group(1) : "";
	}

	public static final String handleBracket(final String data) {
		if (data == null)
			return "";
		final Matcher matcher = BRACKET_PATTERN.matcher(data);
		return matcher.find() ? matcher.group(1) : "";
	}

	public static List<String> handleCurlyGroups(final String data) {
		if (data == null)
			return new ArrayList<>(0);
		final List<String> result = new ArrayList<>();
		final Matcher matcher = CURLY_PATTERN.matcher(data);
		while (matcher.find()) {
			result.add(matcher.group(1));
		}
		return result;
	}

	public static final String handleCurly(final String data, final String lookfor) {
		if (data == null || lookfor == null)
			return "";
		final Pattern pattern = getCachedPattern("^" + Pattern.quote(lookfor) + "=\\{(.*?)\\}$");
		final Matcher matcher = pattern.matcher(data);
		return matcher.find() ? matcher.group(1) : "";
	}

	public static final String handleCurly(final String data) {
		if (data == null)
			return "";
		final Matcher matcher = CURLY_PATTERN.matcher(data);
		return matcher.find() ? matcher.group(1) : "";
	}

	public static final String handleCurly(final String data, final String lookfor, final String defaultValue) {
		if (data == null || lookfor == null)
			return defaultValue;
		final Pattern pattern = getCachedPattern("^" + Pattern.quote(lookfor) + "=\\{(.*?)\\}$");
		final Matcher matcher = pattern.matcher(data);
		return matcher.find() ? matcher.group(1) : defaultValue;
	}

	public static final String handleNormal(final String data, final String lookfor) {
		if (data == null || lookfor == null)
			return "";
		final Pattern pattern = getCachedPattern("^" + Pattern.quote(lookfor) + "=(.*)");
		final Matcher matcher = pattern.matcher(data);
		return matcher.find() ? matcher.group(1) : "";
	}

	public static final String handleNormalFullLine(final String data, final String lookfor) {
		if (data == null || lookfor == null)
			return "";
		final Pattern pattern = getCachedPattern(Pattern.quote(lookfor) + "=(.*?)\\t");
		final Matcher matcher = pattern.matcher(data);
		return matcher.find() ? matcher.group(1) : "";
	}

	public static final String handleBracketFullLine(final String data, final String lookfor) {
		if (data == null || lookfor == null)
			return "";
		final Pattern pattern = getCachedPattern(Pattern.quote(lookfor) + "=\\[(.*?)\\]\\t");
		final Matcher matcher = pattern.matcher(data);
		return matcher.find() ? matcher.group(1) : "";
	}

	public static final String handleCurlyFullLine(final String data, final String lookfor) {
		if (data == null || lookfor == null)
			return "";
		final Pattern pattern = getCachedPattern(Pattern.quote(lookfor) + "=\\{(.*?)\\}\\t");
		final Matcher matcher = pattern.matcher(data);
		return matcher.find() ? matcher.group(1) : "";
	}

	private static Pattern getCachedPattern(final String regex) {
		return PATTERN_CACHE.computeIfAbsent(regex, Pattern::compile);
	}

	public static final String getRandomString() {
		final int leftLimit = 95;  // Start range
		final int rightLimit = 122; // 'z'
		final int targetLength = 7;
		final ThreadLocalRandom random = ThreadLocalRandom.current();
		final StringBuilder sb = new StringBuilder(targetLength);
		random.ints(leftLimit, rightLimit + 1).filter(i -> (i <= 57 || i >= 65) && (i <= 90 || i >= 97)).limit(targetLength).forEach(i -> sb.appendCodePoint(i));
		return sb.toString();
	}

	public static void fillL2g(final String path, final Map<Integer, String> map) {
		if (path == null || map == null)
			return;
		final Path filePath = Path.of(path);
		if (!Files.exists(filePath)) {
			return;
		}
		int index = 0;
		try(final BufferedReader reader = Files.newBufferedReader(filePath, StandardCharsets.UTF_8)) {
			String line;
			while ((line = reader.readLine()) != null) {
				if (line.isEmpty())
					continue;
				if (line.startsWith(NAME_BEGIN_PREFIX)) {
					final String name = extractNameFromLine(line);
					if (name != null && !name.isEmpty()) {
						map.put(index, name);
						index++;
					}
				}
			}
		} catch (final IOException e) {
			e.printStackTrace();
		}
	}

	private static final String extractNameFromLine(final String line) {
		int start = 0;
		int tabIndex;
		while ((tabIndex = line.indexOf(TAB, start)) != -1) {
			final String segment = line.substring(start, tabIndex);
			if (segment.startsWith("name="))
				return segment.substring(5);
			start = tabIndex + 1;
		}
		if (start < line.length()) {
			final String segment = line.substring(start);
			if (segment.startsWith("name="))
				return segment.substring(5);
		}
		return null;
	}
}