package casinoApp;

/** Deals, plays, and pays out blackjack rounds for one casino account. */
public class BlackjackGame
{
    public enum Result
    {
        PLAYER_BLACKJACK, DEALER_BLACKJACK, BOTH_BLACKJACK,
        PLAYER_BUST, DEALER_BUST, WIN, LOSS, PUSH
    }

    // Leave enough cards for both hands before accepting the next bet.
    private static final int MIN_CARDS_FOR_ROUND = 22;

    private final Deck deck;
    private final CasinoAccount account;
    private final BlackjackHand hand = new BlackjackHand();
    private final BlackjackDealer dealer = new BlackjackDealer();
    private int bet;
    private Result result;

    public BlackjackGame(CasinoAccount account)
    {
        this(account, new Deck());
    }

    BlackjackGame(CasinoAccount account, Deck deck)
    {
        this.account = account;
        this.deck = deck;
    }

    /** The stake and every possible payout must fit the casino's whole-chip balance. */
    public int maximumBet()
    {
        int chips = account.getChips();
        long room = Integer.MAX_VALUE - (long)chips;
        return (int)Math.min(chips, (2 * room + 1) / 3);
    }

    public void startRound(int amount)
    {
        if (isRoundInProgress())
        {
            throw new IllegalStateException("Finish this round before betting again.");
        }
        if (amount <= 0 || amount > maximumBet())
        {
            throw new IllegalArgumentException("Choose a bet from 1 to " + maximumBet() + ".");
        }
        if (deck.remaining() < MIN_CARDS_FOR_ROUND)
        {
            deck.shuffle();
        }
        hand.clear();
        dealer.getHand().clear();
        result = null;
        bet = amount;
        account.setChips(account.getChips() - bet);
        for (int i = 0; i < 2; i++)
        {
            hand.addCard(deck.deal());
            dealer.getHand().addCard(deck.deal());
        }

        if (hand.isBlackjack() && dealer.getHand().isBlackjack())
        {
            settle(Result.BOTH_BLACKJACK);
        }
        else if (hand.isBlackjack())
        {
            settle(Result.PLAYER_BLACKJACK);
        }
        else if (dealer.getHand().isBlackjack())
        {
            settle(Result.DEALER_BLACKJACK);
        }
    }

    public void hit()
    {
        requireOpenRound();
        hand.addCard(deck.deal());
        if (hand.isBust())
        {
            settle(Result.PLAYER_BUST);
        }
        else if (hand.getTotal() == 21)
        {
            stand();
        }
    }

    public void stand()
    {
        requireOpenRound();
        dealer.playTurn(deck);
        int playerTotal = hand.getTotal();
        int dealerTotal = dealer.getHand().getTotal();
        if (dealer.getHand().isBust())
        {
            settle(Result.DEALER_BUST);
        }
        else if (playerTotal > dealerTotal)
        {
            settle(Result.WIN);
        }
        else if (playerTotal < dealerTotal)
        {
            settle(Result.LOSS);
        }
        else
        {
            settle(Result.PUSH);
        }
    }

    private void requireOpenRound()
    {
        if (!isRoundInProgress())
        {
            throw new IllegalStateException("There is no open blackjack bet.");
        }
    }

    private void settle(Result outcome)
    {
        // The stake was deducted at the deal. Credit it once for wins and pushes.
        long payout = 0;
        switch (outcome)
        {
            case PLAYER_BLACKJACK:
                payout = bet + 3L * bet / 2;
                break;
            case WIN:
            case DEALER_BUST:
                payout = 2L * bet;
                break;
            case PUSH:
            case BOTH_BLACKJACK:
                payout = bet;
                break;
            default:
                break;
        }
        account.setChips((int)(account.getChips() + payout));
        bet = 0;
        result = outcome;
    }

    public boolean isRoundInProgress()
    {
        return bet > 0;
    }

    public BlackjackHand getPlayerHand()
    {
        return hand;
    }

    public BlackjackHand getDealerHand()
    {
        return dealer.getHand();
    }

    public Result getResult()
    {
        return result;
    }
}
