import java.io.File;
import java.io.FileNotFoundException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Scanner;
import java.util.TreeMap;

/**
 * @author Your Name
 * Date: Dec 2026
 * Reads a text file, then counts how many times each word occurs using a
 * TreeMap and then a HashMap, timing each. For each map it prints the 5 most
 * frequent words that are longer than 6 characters.
 *
 * Usage: java BlahBlah [fileName]   (defaults to sample.txt)
 */
public class BlahBlah {

	private static final int MIN_LENGTH = 7;   // "longer than 6 characters"
	private static final int TOP_COUNT = 5;

	public static void main(String[] args) {
		String fileName = args.length > 0 ? args[0] : "pg1342.txt";
		try {
			// Read the file ONCE into a list so file I/O is not part of the timing.
			List<String> words = readWords(fileName);
			System.out.println("Read " + words.size() + " words from " + fileName);
			System.out.println();

			long treeNs = timedRun(new TreeMap<String, Integer>(), "TreeMap", words);
			long hashNs = timedRun(new HashMap<String, Integer>(), "HashMap", words);

			System.out.println("TreeMap time: " + treeNs / 1000000.0 + " ms");
			System.out.println("HashMap time: " + hashNs / 1000000.0 + " ms");
		} catch (FileNotFoundException e) {
			System.out.println("Can't find file " + fileName);
		} catch (Exception e) {
			System.out.println("Other error: " + e.getMessage());
		}
	}

	/**
	 * Reads every white-space separated word, removes , . ? ! characters,
	 * converts to lower case, and stores the result in a List.
	 */
	private static List<String> readWords(String fileName) throws FileNotFoundException {
		List<String> words = new ArrayList<String>();
		Scanner in = new Scanner(new File(fileName));
		try {
			while (in.hasNext()) {
				String w = in.next().replaceAll("[,.?!]", "").toLowerCase();
				if (!w.isEmpty()) {
					words.add(w);
				}
			}
		} finally {
			in.close();
		}
		return words;
	}

	/**
	 * Starts the timer, counts the words in the given (empty) map, prints the
	 * top 5 long words, stops the timer, and returns the elapsed nanoseconds.
	 */
	private static long timedRun(Map<String, Integer> counts, String label, List<String> words) {
		long start = System.nanoTime();

		for (String w : words) {
			Integer c = counts.get(w);
			counts.put(w, c == null ? 1 : c + 1);
		}
		List<Map.Entry<String, Integer>> top = topLongWords(counts);

		System.out.println("Top " + TOP_COUNT + " words longer than 6 characters (" + label + "):");
		for (Map.Entry<String, Integer> e : top) {
			System.out.println("  " + e.getKey() + ": " + e.getValue());
		}

		long elapsed = System.nanoTime() - start;
		System.out.println();
		return elapsed;
	}

	/**
	 * Finds the TOP_COUNT most frequent words with length >= MIN_LENGTH in one pass,
	 * keeping a small sorted list. Ties are broken alphabetically so TreeMap and
	 * HashMap always give identical output.
	 */
	private static List<Map.Entry<String, Integer>> topLongWords(Map<String, Integer> counts) {
		List<Map.Entry<String, Integer>> top = new ArrayList<Map.Entry<String, Integer>>();
		for (Map.Entry<String, Integer> e : counts.entrySet()) {
			if (e.getKey().length() < MIN_LENGTH) {
				continue;
			}
			// find where e belongs in the (descending) top list
			int pos = top.size();
			while (pos > 0 && isBetter(e, top.get(pos - 1))) {
				pos--;
			}
			if (pos < TOP_COUNT) {
				top.add(pos, e);
				if (top.size() > TOP_COUNT) {
					top.remove(top.size() - 1);
				}
			}
		}
		return top;
	}

	private static boolean isBetter(Map.Entry<String, Integer> a, Map.Entry<String, Integer> b) {
		if (!a.getValue().equals(b.getValue())) {
			return a.getValue() > b.getValue();
		}
		return a.getKey().compareTo(b.getKey()) < 0;
	}
}
