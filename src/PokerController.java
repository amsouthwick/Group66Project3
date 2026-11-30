package casinoApp;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Scanner;

/**
 * Runs the console game, reads input, and connects GameHandler to the casino view.
 * Checks input formatting; the model still enforces all game rules.
 */
public class PokerController
{
    private GameHandler handler;
    private final CasinoApp view;
    private final CasinoInput input;
    private boolean quitRequested;

    /**
     * Creates a controller that will ask for names and player count at startup
     * @param view the console view
     */
    public PokerController(CasinoApp view)
    {
        this(view, new Scanner(System.in));
    }

    /**
     * Allows a supplied input source, which is useful for testing
     * @param view the console view
     * @param scanner the input source (the controller does not close it)
     */
    public PokerController(CasinoApp view, Scanner scanner)
    {
        this(new CasinoInput(view, scanner), view);
    }

    PokerController(CasinoInput input, CasinoApp view)
    {
        this.view = view;
        this.input = input;
    }

    /**
     * Creates a controller for a game that has already been set up
     * @param handler the game model
     * @param view the console view
     */
    public PokerController(GameHandler handler, CasinoApp view)
    {
        this(handler, view, new Scanner(System.in));
    }

    /**
     * Creates a controller with an existing model and supplied input source
     * @param handler the game model
     * @param view the console view
     * @param scanner the input source
     */
    public PokerController(GameHandler handler, CasinoApp view, Scanner scanner)
    {
        this(view, scanner);
        if (handler == null)
        {
            throw new IllegalArgumentException("GameHandler cannot be null.");
        }
        this.handler = handler;
    }

    public void startGameLoop()
    {
        startGameLoop(null);
    }

    /** Plays poker using the balance brought from the casino lobby. */
    void startGameLoop(CasinoAccount account)
    {
        view.showWelcome();
        if (handler == null)
        {
            setUpGame(account);
        }
        if (quitRequested)
        {
            return;
        }

        while (!quitRequested)
        {
            if (!handler.canContinue())
            {
                view.showMessage("This session cannot continue: you need chips"
                    + " and at least one opponent with chips.");
                if (account != null
                    || !input.askYesOrNo("Start a fresh session with restored chips? (y/n): "))
                {
                    break;
                }
                handler.resetSession();
                view.showMessage("Chips and session results have been reset.");
                view.render(handler.getSnapshot());
            }

            playHand();
            if (quitRequested)
            {
                break;
            }
            if (handler.canContinue() && !promptToContinue())
            {
                break;
            }
        }

        view.showSessionSummary(handler.getSnapshot());
    }

    private void setUpGame(CasinoAccount account)
    {
        int count = promptForPlayerCount();
        if (quitRequested)
        {
            return;
        }
        List<String> computers = new ArrayList<String>();
        for (char letter = 'A'; computers.size() < count - 1; letter++)
        {
            String name = "Computer" + letter;
            if (account == null || !name.equalsIgnoreCase(account.getName()))
            {
                computers.add(name);
            }
        }
        String humanName;
        if (account == null)
        {
            humanName = promptForName(computers);
            if (quitRequested)
            {
                return;
            }
        }
        else
        {
            humanName = account.getName();
        }
        List<String> names = new ArrayList<String>();
        names.add(humanName);
        names.addAll(computers);
        int buyIn = CasinoAccount.STARTING_CHIPS;
        if (account != null)
        {
            // Even if one player wins the entire table, the payout must fit an int.
            int roomPerOpponent = (Integer.MAX_VALUE - account.getChips()) / computers.size();
            buyIn = Math.min(buyIn, roomPerOpponent);
            if (buyIn == 0)
            {
                view.showMessage("This table cannot seat every opponent within the whole-chip limit.");
                quitRequested = true;
                return;
            }
        }
        handler = new GameHandler(names, buyIn, account);
        view.showMessage(humanName + " takes a seat with "
            + handler.getPlayers().get(0).getChips() + " chips.");
    }

    public void playHand()
    {
        if (handler == null)
        {
            throw new IllegalStateException("Set up the game before dealing.");
        }
        if (quitRequested)
        {
            return;
        }
        handler.dealHand();
        view.showMessage("Starting a new hand.");
        view.render(handler.getSnapshot());

        while (handler.isHandInProgress())
        {
            playBettingRound();
            GameSnapshot snapshot = handler.getSnapshot();
            int boardSize = snapshot.communityCards.size();
            if (handler.getPlayersStillInHand().size() == 1 || boardSize == 5)
            {
                List<Player> winners = handler.showdown();
                List<String> names = new ArrayList<String>();
                for (Player winner : winners)
                {
                    names.add(winner.getName());
                }
                view.render(handler.getSnapshot());
                view.showWinners(names, snapshot.pot);
            }
            else
            {
                if (boardSize == 0)
                {
                    handler.dealFlop();
                }
                else if (boardSize == 3)
                {
                    handler.dealTurn();
                }
                else if (boardSize == 4)
                {
                    handler.dealRiver();
                }
                view.render(handler.getSnapshot());
            }
        }
    }

    private void playBettingRound()
    {
        while (!handler.isBettingRoundOver())
        {
            Player player = handler.getCurrentPlayer();
            if (player.isHuman())
            {
                takeHumanTurn(player);
            }
            else
            {
                int previousChips = player.getChips();
                String action = handler.takeComputerTurn(player);
                view.showAction(player.getName(), action,
                    previousChips - player.getChips());
            }
            if (!quitRequested)
            {
                view.render(handler.getSnapshot());
            }
        }
    }

    private void takeHumanTurn(Player player)
    {
        String action = promptForAction(player);
        int amount = 0;
        if ("all-in".equals(action))
        {
            // Translate the shortcut into an action already allowed by the model.
            List<String> legal = handler.getLegalActionsFor(player);
            if (legal.contains("bet"))
            {
                action = "bet";
                amount = player.getChips();
            }
            else if (legal.contains("raise"))
            {
                action = "raise";
                amount = player.getChips();
            }
            else
            {
                action = "call";
            }
        }
        else if ("bet".equals(action) || "raise".equals(action))
        {
            amount = promptForAmount(player);
        }
        if (quitRequested)
        {
            // Resolve the hand normally so committed chips stay in the pot.
            action = "fold";
            amount = 0;
        }
        try
        {
            int committed = handler.applyAction(player, action, amount);
            view.showAction(player.getName(), action, committed);
        }
        catch (IllegalArgumentException exception)
        {
            // The same player stays at the front of the queue to try again.
            view.showError(exception.getMessage());
        }
    }

    /**
     * Asks until the human selects an available action or quits
     * @param player the current player
     * @return an action name
     */
    public String promptForAction(Player player)
    {
        List<String> legal = handler.getLegalActionsFor(player);
        while (!quitRequested)
        {
            view.showPrompt("Choose " + legal + " (or all-in): ");
            String answer = readResponse();
            if (answer == null)
            {
                return null;
            }
            answer = answer.toLowerCase(Locale.ROOT);
            if (legal.contains(answer))
            {
                return answer;
            }
            if ((answer.equals("all-in") || answer.equals("allin"))
                && (legal.contains("bet") || legal.contains("raise")
                    || legal.contains("call")))
            {
                return "all-in";
            }
            view.showError("Choose one of the available actions.");
        }
        return null;
    }
  
    public int promptForAmount(Player player)
    {
        int minimum = handler.getAmountToCall(player) + 1;
        int maximum = player.getChips();
        if (minimum > maximum)
        {
            throw new IllegalStateException("This player cannot bet or raise.");
        }
        int amount = input.askNumber("New chips to add (" + minimum + " to " + maximum
            + ", or all-in; this is not your total bet): ", minimum, maximum, true);
        quitRequested = amount < 0;
        return amount;
    }

    public int promptForPlayerCount()
    {
        int count = input.askNumber("Total players, including you (2 to 8): ", 2, 8, false);
        quitRequested = count < 0;
        return count;
    }

    /**
     * Asks for a nonblank name containing only letters and not already in use
     * @param taken names already used at the table
     * @return the name, or null if the user quits
     */
    public String promptForName(List<String> taken)
    {
        String name = input.askName(taken);
        quitRequested = name == null;
        return name;
    }

    public boolean promptToContinue()
    {
        return input.askYesOrNo("Play another hand? (y/n): ");
    }

    private String readResponse()
    {
        String answer = input.readLine();
        quitRequested = answer == null;
        return answer;
    }
}
