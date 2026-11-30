package casinoApp;
import java.util.ArrayList;
import java.util.List;

/**
 * Stores the information PokerApp needs to display the game.
 * GameHandler fills in a new snapshot each time getSnapshot() is called.
 * This class does not calculate anything or change the game.
 */
public class GameSnapshot
{
    // Player info
    public List<String> playerNames = new ArrayList<String>();
    public List<Integer> chipCounts = new ArrayList<Integer>();
    public List<Integer> roundBets = new ArrayList<Integer>();
    public List<String> visibleHands = new ArrayList<String>();
    public List<String> playerStatuses = new ArrayList<String>();

    // Community info
    public List<Card> communityCards = new ArrayList<Card>();
    public int pot;
    public int currentBet;
    public String roundName = "Ready";
    public boolean handInProgress;

    // Information about the next turn.
    public String currentPlayerName = "";
    public boolean humanTurn;
    public int amountToCall;
    public List<String> legalActions = new ArrayList<String>();

    // Results from completed hands.
    public int wins;
    public int losses;
    public int totalGain;
}

