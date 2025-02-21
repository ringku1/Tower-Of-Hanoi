 
final class Board
{

    Board(int i, Hanoi hanoi)
    {
        pegTop = new int[3];
        discs = i;
        main = hanoi;
        peg = new int[i][3];
        for(int j = 0; j < i; j++)
            peg[j][0] = i - j;

        pegTop[0] = i - 1;
        for(int k = 1; k < 3; k++)
            pegTop[k] = -1;

        discWidth = new int[i];
        for(int l = i - 1; l >= 0; l--)
            discWidth[l] = DISC_SIZES[i - 3][0] - DISC_SIZES[i - 3][1] * (i - 1 - l);

        moveCount = 0;
        minMoves = (int)Math.pow(2D, i) - 1;
    }

    void setDisc(int i, int j)
    {
        peg[++pegTop[j]][j] = i;
    }

    int getDisc(int i, int j)
    {
        return peg[i][j];
    }

    int getTopDisc(int i)
    {
        return peg[pegTop[i]--][i];
    }

    int getPegTop(int i)
    {
        return pegTop[i];
    }

    int getMoveCount()
    {
        return moveCount;
    }

    int getMinMoves()
    {
        return minMoves;
    }

    int getDiscWidth(int i)
    {
        return discWidth[i - 1];
    }

    boolean isStartPeg(int i)
    {
        return i >= 0 && pegTop[i] >= 0;
    }

    String getBoardStatus()
    {
        String s = null;
        if(pegTop[2] == discs - 1)
            s = moveCount != minMoves ? main.WIN : main.PERFECT;
        return s;
    }

    boolean moveDisc(int i, int j, int k)
    {
        if(j >= 0 && k >= 0 && j != k && (pegTop[k] < 0 || peg[pegTop[k]][k] > i))
        {
            setDisc(i, k);
            moveCount++;
            return true;
        } else
        {
            setDisc(i, j);
            return false;
        }
    }

    void moveDisc(int i, int j)
    {
        setDisc(getTopDisc(i), j);
        moveCount++;
    }

    static final int PEGS = 3;
    static final int DISC_SIZES[][] = {
        {
            68, 18
        }, {
            76, 16
        }, {
            84, 14
        }, {
            92, 13
        }, {
            100, 12
        }, {
            108, 12
        }, {
            112, 11
        }, {
            116, 10
        }, {
            120, 9
        }, {
            124, 9
        }
    };
    private int peg[][];
    private int pegTop[];
    private int discWidth[];
    private int discs;
    private int moveCount;
    private int minMoves;
    private Hanoi main;

}