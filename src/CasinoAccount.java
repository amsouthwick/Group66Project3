package casinoApp;
/**
 * Helper class for UI
 *
 * @author Will
 * @version 2026.11.25
 */
public final class CasinoAccount
{
    public static final int STARTING_CHIPS = 1000;

    private final String name;
    private int chips;

    public CasinoAccount(String name, int chips)
    {
        if (name == null || name.trim().isEmpty())
        {
            throw new IllegalArgumentException("A player needs a name.");
        }
        this.name = name.trim();
        setChips(chips);
    }

    public String getName()
    {
        return name;
    }

    public int getChips()
    {
        return chips;
    }

    public void setChips(int amount)
    {
        if (amount < 0)
        {
            throw new IllegalArgumentException("Chips cannot be negative.");
        }
        chips = amount;
    }
}
