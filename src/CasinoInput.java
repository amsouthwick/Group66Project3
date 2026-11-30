package casinoApp;

import java.util.List;
import java.util.Scanner;

/**
 * Helper class for CasinoApp
 *
 * @author Will Burnham
 * @version 2026.11.25
 */
class CasinoInput
{
    private final Scanner scanner;
    private final CasinoApp view;
    private boolean quitting;

    CasinoInput(CasinoApp view, Scanner scanner)
    {
        if (view == null || scanner == null)
        {
            throw new IllegalArgumentException("A view and scanner are required.");
        }
        this.view = view;
        this.scanner = scanner;
    }

    boolean isQuitting()
    {
        return quitting;
    }

    /** Null ends the current prompt. The quit flag also ends the casino visit. */
    String readLine()
    {
        if (quitting || !scanner.hasNextLine())
        {
            quitting = true;
            return null;
        }
        String answer = scanner.nextLine().trim();
        if (answer.equalsIgnoreCase("quit") || answer.equalsIgnoreCase("q"))
        {
            quitting = true;
            return null;
        }
        if (answer.equalsIgnoreCase("menu"))
        {
            return null;
        }
        return answer;
    }

    int askNumber(String prompt, int minimum, int maximum, boolean allowAllIn)
    {
        while (true)
        {
            view.showPrompt(prompt);
            String answer = readLine();
            if (answer == null)
            {
                return -1;
            }
            if (allowAllIn && (answer.equalsIgnoreCase("all-in")
                || answer.equalsIgnoreCase("allin")))
            {
                return maximum;
            }
            try
            {
                int number = Integer.parseInt(answer);
                if (number >= minimum && number <= maximum)
                {
                    return number;
                }
            }
            catch (NumberFormatException exception)
            {
                // Text and out-of-range integers share the prompt below.
            }
            view.showError("Enter a whole number from " + minimum + " to " + maximum + ".");
        }
    }

    boolean askYesOrNo(String prompt)
    {
        while (true)
        {
            view.showPrompt(prompt);
            String answer = readLine();
            if (answer == null || answer.equalsIgnoreCase("n") || answer.equalsIgnoreCase("no"))
            {
                return false;
            }
            if (answer.equalsIgnoreCase("y") || answer.equalsIgnoreCase("yes"))
            {
                return true;
            }
            view.showError("Enter y or n.");
        }
    }

    String askName(List<String> taken)
    {
        while (true)
        {
            view.showPrompt("Your name (letters only): ");
            String answer = readLine();
            if (answer == null)
            {
                return null;
            }
            boolean valid = !answer.isEmpty();
            for (int i = 0; i < answer.length(); i++)
            {
                if (!Character.isLetter(answer.charAt(i)))
                {
                    valid = false;
                }
            }
            for (String name : taken)
            {
                if (name.equalsIgnoreCase(answer))
                {
                    valid = false;
                }
            }
            if (valid)
            {
                return answer;
            }
            view.showError("Use letters only and choose a name not already in use.");
        }
    }
}
