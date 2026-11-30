package casinoApp;
/**
 * Blackjack betting to the game
 *
 * @author Glenn
 * @version 2026.10.12
 */

/** Connects blackjack's betting and hit/stand prompts to the game. */
class BlackjackController
{
    private final CasinoApp view;
    private final CasinoInput input;

    BlackjackController(CasinoApp view, CasinoInput input)
    {
        this.view = view;
        this.input = input;
    }

    void play(CasinoAccount player)
    {
        BlackjackGame game = new BlackjackGame(player);
        view.showMessage("Welcome to Blackjack, " + player.getName() + "!");
        view.showMessage("Dealer stands on 17. Blackjack pays 3:2 in whole chips,"
            + " rounding down on odd bets.");
        view.showMessage("Type menu to leave or quit to cash out."
            + " Leaving after the deal stands on your current hand.");

        while (player.getChips() > 0)
        {
            int maximum = game.maximumBet();
            if (maximum == 0)
            {
                view.showMessage("Your chip balance is at the table limit.");
                return;
            }
            view.showMessage("Chips: " + player.getChips());
            int amount = input.askNumber("Place your bet (1 to " + maximum + "): ",
                1, maximum, false);
            if (amount < 0)
            {
                return;
            }
            game.startRound(amount);
            boolean leaving = false;
            while (game.isRoundInProgress())
            {
                view.showBlackjackHands(game, false);
                view.showPrompt("Hit or stand? (h/s): ");
                String answer = input.readLine();
                if (answer == null)
                {
                    leaving = true;
                    game.stand();
                }
                else if (answer.equalsIgnoreCase("h") || answer.equalsIgnoreCase("hit"))
                {
                    game.hit();
                }
                else if (answer.equalsIgnoreCase("s") || answer.equalsIgnoreCase("stand"))
                {
                    game.stand();
                }
                else
                {
                    view.showError("Enter hit or stand.");
                }
            }
            view.showBlackjackHands(game, true);
            view.showBlackjackResult(game.getResult());
            view.showMessage("Chips: " + player.getChips());
            if (leaving || player.getChips() == 0
                || !input.askYesOrNo("Play another blackjack round? (y/n): "))
            {
                return;
            }
        }
    }
}
