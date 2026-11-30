package casinoApp;
import java.util.ArrayList;

//-------------------------------------------------------------------------
/**
*  a class that defines what the players can do
* 
*  @author micha
*  @version Nov 9, 2026
*/
public class Player
{
 // -------------------------------------------------------------------------
 /**
  *  an enum of the two types of players
  * 
  *  @author micha
  *  @version Nov 9, 2026
  */
 public enum PlayerType
 {
     /**
      * the user
      */
     HUMAN,
     /**
      * the other players
      */
     BOT
 }

 // ~ Fields ................................................................
 private final Hand hand;
 private final CasinoAccount account;
 private PlayerType type;
 private boolean fold;

 // ~ Constructors ..........................................................
 // ----------------------------------------------------------
 /**
  * Create a new Player object.
  * 
  * @param name
  * @param type
  */
 public Player(String name, PlayerType type)
 {
     this(new CasinoAccount(name, CasinoAccount.STARTING_CHIPS), type);
 }

 /** Seats the account holder at a poker table with their current balance. */
 Player(CasinoAccount account, PlayerType type)
 {
     this.account = account;
     this.hand = new Hand();
     this.type = type;
     this.fold = false;
 }


 // ~Public Methods ........................................................
// public int currentBet(int bet)
// {
//     // TODO check bets
//     if (bet > chipValue)
//     {
//         
//     }
//
// }


 // ----------------------------------------------------------
 /**
  * returns the name of player
  * 
  * @return name of player
  */
 public String getName()
 {
     return account.getName();
 }


 // ----------------------------------------------------------
 /**
  *returns the chip value the player has
  * @return chipValue
  */
 public int getChips()
 {
     return account.getChips();
 }


 // ----------------------------------------------------------
 /**
  * Place a description of your method here.
  * @return the cards in the player hands
  */
 public String getHand()
 {
     return hand.toString();

 }


 // ----------------------------------------------------------
 /**
  * returns weather the player is the user
  * @return if player is human
  */
 public boolean isHuman()
 {
     return type == PlayerType.HUMAN;
 }


 // ----------------------------------------------------------
 /**
  * lets the player fold
  * @param set 
  */
 public void setFolded(Boolean set)
 {
     this.fold = set;
 }


 // ----------------------------------------------------------
 /**
  * checks if player has folded
  * @return fold
  */
 public boolean isFolded()
 {
     return fold;
 }

 /**
  * Sets the player's chip count after a bet, payout, or reset.
  * @param chips the new chip count, which cannot be negative
  */
 public void setChips(int chips)
 {
     account.setChips(chips);
 }


 /**
  * Adds one of the player's two hole cards.
  * @param card the card to add
  */
 public void addCard(Card card)
 {
     if (card == null)
     {
         throw new IllegalArgumentException("Card cannot be null.");
     }
     if (hand.size() == 2)
     {
         throw new IllegalStateException("The player already has two cards.");
     }
     hand.addCard(card);
 }


 /** Removes the previous hand's cards. */
 public void clearHand()
 {
     hand.clear();
 }


 /**
  * Returns the cards for hand evaluation without changing getHand().
  * @return a copy of the player's cards
  */
 public ArrayList<Card> getCards()
 {
     return hand.getCards();
 }

}

