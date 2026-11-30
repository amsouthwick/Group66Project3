package casinoApp;

/** The house draws to 17 and stands on soft 17. */
public class BlackjackDealer
{
    private final BlackjackHand hand = new BlackjackHand();

    public BlackjackHand getHand()
    {
        return hand;
    }

    public void playTurn(Deck deck)
    {
        while (hand.getTotal() < 17)
        {
            hand.addCard(deck.deal());
        }
    }
}
