package casinoApp;

import java.util.ArrayList;
import java.util.Collections;

/** A shuffled 52-card deck. Both tables deal from their own queue. */
public class Deck
{
    private LinkedQueue<Card> cards;

    public Deck()
    {
        shuffle();
    }

    /** Returns a new, ordered pack, also used for poker's simulated deals. */
    public static ArrayList<Card> standardCards()
    {
        ArrayList<Card> pack = new ArrayList<Card>(52);
        for (Card.Suit suit : Card.Suit.values())
        {
            for (int rank = 2; rank <= 14; rank++)
            {
                pack.add(new Card(suit, rank));
            }
        }
        return pack;
    }

    /** Restores all 52 cards and shuffles before the next hand. */
    public final void shuffle()
    {
        ArrayList<Card> pack = standardCards();
        Collections.shuffle(pack);
        cards = new LinkedQueue<Card>();
        for (Card card : pack)
        {
            cards.enqueue(card);
        }
    }

    public Card deal()
    {
        return cards.dequeue();
    }

    public int remaining()
    {
        return cards.size();
    }
}
