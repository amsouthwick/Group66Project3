package casinoApp;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Scanner;

/**
 * Runs the blackjack game and the poker game
 *
 * @author Will Burnham
 * @version 2026.11.25
 */
public class CasinoApp
{
    /**
     * Starts the console application
     * @param args command-line arguments (unused)
     */
    public static void main(String[] args)
    {
        new CasinoApp().run(new Scanner(System.in));
    }

    /** Runs one casino visit. The caller owns the scanner. */
    public void run(Scanner scanner)
    {
        CasinoInput input = new CasinoInput(this, scanner);
        CasinoAccount player = null;
        showMessage("Welcome to Casino Practice!");
        while (!input.isQuitting())
        {
            showMessage("\n=== Casino menu ===");
            if (player != null)
            {
                showMessage(player.getName() + " | Chips: " + player.getChips());
            }
            showMessage("1. Texas Hold'em Poker");
            showMessage("2. Blackjack");
            showMessage("3. Cash out and quit");
            showPrompt("Choose a game: ");
            String choice = input.readLine();
            if (choice == null)
            {
                continue;
            }
            choice = choice.toLowerCase(Locale.ROOT);
            if (choice.equals("3"))
            {
                break;
            }
            boolean poker = choice.equals("1") || choice.equals("poker");
            boolean blackjack = choice.equals("2") || choice.equals("blackjack");
            if (!poker && !blackjack)
            {
                showError("Choose 1 for poker, 2 for blackjack, or 3 to quit.");
                continue;
            }
            if (player == null)
            {
                String name = input.askName(Collections.<String>emptyList());
                if (name == null)
                {
                    continue;
                }
                player = new CasinoAccount(name, CasinoAccount.STARTING_CHIPS);
                showMessage("Welcome, " + name + ". You have " + player.getChips()
                    + " chips to use at either table.");
            }
            if (poker)
            {
                new PokerController(input, this).startGameLoop(player);
            }
            else
            {
                new BlackjackController(this, input).play(player);
            }
            if (player.getChips() == 0)
            {
                showMessage("You are out of chips.");
                break;
            }
        }
        if (player != null)
        {
            showMessage(player.getName() + " cashed out with " + player.getChips() + " chips.");
        }
        showMessage("Goodbye!");
    }

    public void showBlackjackHands(BlackjackGame game, boolean revealDealer)
    {
        if (revealDealer)
        {
            showMessage("Dealer: " + game.getDealerHand());
        }
        else
        {
            showMessage("Dealer shows: " + game.getDealerHand().getCard(0));
        }
        showMessage("Your hand: " + game.getPlayerHand());
    }

    public void showBlackjackResult(BlackjackGame.Result result)
    {
        switch (result)
        {
            case PLAYER_BLACKJACK:
                showMessage("Blackjack! You win 3:2.");
                break;
            case DEALER_BLACKJACK:
                showMessage("Dealer has blackjack. You lose.");
                break;
            case BOTH_BLACKJACK:
                showMessage("Both have blackjack. Push! Your bet is returned.");
                break;
            case PLAYER_BUST:
                showMessage("You bust! You lose.");
                break;
            case DEALER_BUST:
                showMessage("Dealer busts! You win!");
                break;
            case WIN:
                showMessage("You win!");
                break;
            case LOSS:
                showMessage("Dealer wins. You lose.");
                break;
            case PUSH:
                showMessage("Push! Your bet is returned.");
                break;
        }
    }

    public void showWelcome()
    {
        System.out.println("Welcome to Casino Practice - Texas Hold'em!");
        System.out.println("Computers evaluate their cards and may bet, raise, or bluff.");
        System.out.println("There are no blinds or antes.");
        System.out.println("Any positive opening bet or increase is allowed.");
        System.out.println("Type menu to leave or quit to cash out. Leaving during your turn folds your hand.");
    }

    public void render(GameSnapshot snapshot)
    {
        System.out.println();
        System.out.println("=== " + snapshot.roundName + " ===");
        System.out.println("Board: " + snapshot.communityCards);
        System.out.println("Pot: " + snapshot.pot
            + " | Current bet: " + snapshot.currentBet);
        for (int i = 0; i < snapshot.playerNames.size(); i++)
        {
            System.out.println(snapshot.playerNames.get(i) + ": "
                + snapshot.chipCounts.get(i) + " chips | Round bet: "
                + snapshot.roundBets.get(i) + " | "
                + snapshot.playerStatuses.get(i) + " | Cards: "
                + snapshot.visibleHands.get(i));
        }
        if (!snapshot.currentPlayerName.isEmpty())
        {
            System.out.println("Next turn: " + snapshot.currentPlayerName);
        }
        if (snapshot.humanTurn)
        {
            System.out.println("Amount to match: " + snapshot.amountToCall);
            System.out.println("Available actions: " + snapshot.legalActions);
        }
    }

    public void showPrompt(String prompt)
    {
        System.out.print(prompt);
        System.out.flush();
    }

    /**
     * Prints an informational message
     * @param message text to display
     */
    public void showMessage(String message)
    {
        System.out.println(message);
    }

    /**
     * Prints an input error from the controller or model
     * @param message explanation of the problem
     */
    public void showError(String message)
    {
        System.out.println("Please try again: " + message);
    }

    /**
     * Describes a completed move
     * @param name the player's name
     * @param action the action taken
     * @param committed new chips added to the pot
     */
    public void showAction(String name, String action, int committed)
    {
        if (action.equals("check"))
        {
            showMessage(name + " checked.");
        }
        else if (action.equals("fold"))
        {
            showMessage(name + " folded.");
        }
        else
        {
            showMessage(name + " chose " + action + " and added "
                + committed + " chips to the pot.");
        }
    }

    /**
     * Displays the winners already chosen by the model
     * @param names winner names, including winners of separate side pots
     * @param previousPot pot size before the hand was paid out
     */
    public void showWinners(List<String> names, int previousPot)
    {
        if (previousPot == 0)
        {
            showMessage("Hand winner(s): " + names + ". No chips were wagered.");
        }
        else
        {
            showMessage("Hand winner(s): " + names);
            showMessage("Pot settled: " + previousPot + " chips.");
        }
    }

    /**
     * Displays results for completed hands in the current session
     * @param snapshot a snapshot containing the session results
     */
    public void showSessionSummary(GameSnapshot snapshot)
    {
        System.out.println();
        System.out.println("=== Session results ===");
        System.out.println("Wins: " + snapshot.wins);
        System.out.println("Losses: " + snapshot.losses);
        System.out.println("Net chip gain/loss: " + snapshot.totalGain);
    }
}


