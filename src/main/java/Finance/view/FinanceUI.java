package Finance.view;

import java.util.Scanner;

import Finance.model.structure.MUArray;
import Finance.util.FinanceConstants;

/**
 * Class that performs ui operations.
 */
public class FinanceUI implements UIConstants, FinanceConstants {

	private final Scanner scanner;
	private volatile boolean isLoading = true;

	public FinanceUI(Scanner scanner) {
		this.scanner = scanner;
	}

	// =============== Display Items/Options ============================

	/**
	 * indicate the performance state.
	 */
	public void showPerformanceBanner() {
		clearScreen();
		System.out.println(PERFORMANCE_BANNER);
		System.out.println("Enter year or ('overall' to show all years)");
	}

	/**
	 * General error message
	 */
	public void displayError(String message) {
		System.out.println(" " + message);
	}

	/**
	 * Use upon program exit.
	 */
	public void showGoodByeMessage() {
		System.out.println(GOOD_BYE_MESSAGE);
	}

	public void showInputStateResultMessage(boolean flag, String successMessage, String failureMessage) {
		String icon = flag ? "✔" : "✘";
		String resultMessage = flag ? successMessage : failureMessage;
		System.out.println("\n" + icon + " " + resultMessage);
	}

	// ========================= UI utils ==================================

	/** Refresh the buffer */
	public void clearScreen() {
		try {
			final String os = System.getProperty("os.name");
			if (os.contains("Windows")) {
				new ProcessBuilder("cmd", "/c", "cls").inheritIO().start().waitFor();
			} else {
				System.out.print(CLEAR_SCREEN);
				System.out.flush();
			}
		} catch (Exception e) {
			for (int i = 0; i < 50; i++) {
				System.out.println();
			}
		}
	}

	// pause loop and wait for use to hit enter
	public void pause() {
		System.out.print("\n[Press Enter to continue]");
		this.scanner.nextLine();
	}

	/**
	 * Use threading to show a loading animation for longer processes.
	 * 
	 * @param message a static message to show
	 * @param frames  MUArray of each animation frame
	 * @param speedms refresh rate in milliseconds
	 * @param task    lambda function to execute longer running process.
	 */
	public void showLoadingAnimation(String message, MUArray<String> frames, int speedms, Runnable task) {
		System.out.println(HIDE_CURSOR);
		isLoading = true;
		Thread thread = new Thread(() -> {
			int numFrames = frames.size();
			int i = 0;
			while (isLoading) {
				System.out.print("\r" + message + frames.get(i % numFrames) + "   ");
				i++;
				try {
					Thread.sleep(speedms);
				} catch (InterruptedException e) {
					break;
				}
				System.out.print("\r");
			}
		});

		thread.start();

		try {
			task.run();
		} finally {
			isLoading = false;
			try {
				thread.join();
			} catch (InterruptedException e) {
				Thread.currentThread().interrupt();
			}
		}
		System.out.println(SHOW_CURSOR);
	}

	/**
	 * Use threading to show a loading animation for longer processes.
	 * Default refresh rate of 250.
	 * 
	 * @param message a static message to show
	 * @param frames  MUArray of each animation frame
	 * @param task    lambda function to execute longer running process.
	 */
	public void showLoadingAnimation(String message, MUArray<String> frames, Runnable task) {
		System.out.println(HIDE_CURSOR);
		isLoading = true;
		Thread thread = new Thread(() -> {
			int numFrames = frames.size();
			int i = 0;
			while (isLoading) {
				System.out.print("\r" + message + frames.get(i % numFrames) + "   ");
				i++;
				try {
					Thread.sleep(250);
				} catch (InterruptedException e) {
					break;
				}
				System.out.print("\r");
			}
		});
		thread.start();
		try {
			task.run();
		} finally {
			isLoading = false;
			try {
				thread.join();
			} catch (InterruptedException e) {
				Thread.currentThread().interrupt();
			}
		}
		System.out.println(SHOW_CURSOR);
	}

	// ========================= Get User Input ==================================

	/**
	 * @return string
	 */
	public String getStringInput() {
		return scanner.nextLine().trim();
	}

	/**
	 * Get the scanner to close it.
	 */
	public Scanner getScanner() {
		return scanner;
	}
}
