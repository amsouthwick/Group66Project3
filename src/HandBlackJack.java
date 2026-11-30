package casinoApp;

/** The player's or dealer's blackjack cards and their best total. */
public class BlackjackHand extends Hand
{
    public int getTotal()
    {
        int total = 0;
        int aces = 0;
        for (int i = 0; i < size(); i++)
        {
            Card card = getCard(i);
            total += card.getBlackjackValue();
            if (card.getRank() == 14)
            {
                aces++;
            }
        }
        while (total > 21 && aces > 0)
        {
            total -= 10;
            aces--;
        }
        return total;
    }

    public boolean isBust()
    {
        return getTotal() > 21;
    }

    public boolean isBlackjack()
    {
        return size() == 2 && getTotal() == 21;
    }

    @Override
    public String toString()
    {
        return super.toString() + " (total: " + getTotal() + ")";
    }
}
