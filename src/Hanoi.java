
import java.applet.Applet;
import java.awt.*;
import java.io.PrintStream;

public class Hanoi extends Applet
    implements Runnable
{

    public String getAppletInfo()
    {
        return "Tower of Hanoi";
    }

    public String[][] getParameterInfo()
    {
        return parameterInfo;
    }

    public void init()
    {
        String s = getParameter("bgColor");
        try
        {
            BG_COLOR = s != null ? new Color(Integer.parseInt(s, 16)) : DF_BG_COLOR;
        }
        catch(NumberFormatException _ex)
        {
            BG_COLOR = DF_BG_COLOR;
            System.out.println("ERROR: Invalid bgColor parameter.");
        }
        String s1 = getParameter("boardBgColor");
        try
        {
            BOARD_BG_COLOR = s1 != null ? new Color(Integer.parseInt(s1, 16)) : BG_COLOR;
        }
        catch(NumberFormatException _ex)
        {
            BOARD_BG_COLOR = BG_COLOR;
            System.out.println("ERROR: Invalid boardBgColor parameter.");
        }
        TITLE = getParameter("title");
        if(TITLE == null)
            TITLE = new String("Tower of Hanoi");
        DISCS = getParameter("discs");
        if(DISCS == null)
            DISCS = new String("DISCS");
        PLUS = getParameter("plus");
        if(PLUS == null)
            PLUS = new String("+");
        MINUS = getParameter("minus");
        if(MINUS == null)
            MINUS = new String("-");
        RESTART = getParameter("restart");
        if(RESTART == null)
            RESTART = new String("RESTART");
        SOLUTION = getParameter("solution");
        if(SOLUTION == null)
            SOLUTION = new String("SOLUTION");
        SPEED = getParameter("speed");
        if(SPEED == null)
            SPEED = new String("SPEED");
        TIMER = getParameter("timer");
        if(TIMER == null)
            TIMER = new String("TIMER");
        MOVES = getParameter("moves");
        if(MOVES == null)
            MOVES = new String("MOVES");
        INSTRUCT = getParameter("instruct");
        if(INSTRUCT == null)
            INSTRUCT = new String("Move all discs to the rightmost peg.");
        SOLVING = getParameter("solving");
        if(SOLVING == null)
            SOLVING = new String("Solving ...");
        FINISHED = getParameter("finished");
        if(FINISHED == null)
            FINISHED = new String("Finished !");
        MINIMUM = getParameter("minimum");
        if(MINIMUM == null)
            MINIMUM = new String("The minimum number of moves required is");
        WIN = getParameter("win");
        if(WIN == null)
            WIN = new String("Done !  Now try for the minimum number of moves.");
        PERFECT = getParameter("perfect");
        if(PERFECT == null)
            PERFECT = new String("Congratulations !");
        MediaTracker mediatracker = new MediaTracker(this);
        java.net.URL url = getCodeBase();
        boardImage = getImage(url, boardImageFile);
        mediatracker.addImage(boardImage, 0);
        try
        {
            mediatracker.waitForID(0);
        }
        catch(InterruptedException _ex) { }
        setBackground(BG_COLOR);
        Panel panel = new Panel();
        panel.setLayout(new BorderLayout(0, 0));
        bc = new BoardCanvas(this);
        bc.resize(450, 250);
        titlePanel = new Panel();
        titlePanel.setLayout(new GridLayout(1, 1));
        titlePanel.setBackground(Color.lightGray);
        titlePanel.setFont(titleFont);
        titlePanel.add(titleLabel = new Label("   " + TITLE, 0));
        titleLabel.setForeground(Color.black);
        cpBack = new Panel();
        cpBack.setLayout(new FlowLayout(1, 10, 5));
        cpBack.setBackground(Color.lightGray);
        cp = new ControlPanel(this);
        cpBack.add(cp);
        sp = new StatusPanel(this);
        sp.setBackground(Color.lightGray);
        Panel panel1 = new Panel();
        panel1.setLayout(new FlowLayout(1, 10, 10));
        panel.add("Center", bc);
        panel.add("North", titlePanel);
        panel.add("East", cpBack);
        panel.add("South", sp);
        panel1.add(panel);
        add(panel1);
        validate();
        newGame();
    }

    void newGame()
    {
        int i = cp.getDiscs();
        System.gc();
        gameOver = false;
        bd = new Board(i, this);
        bc.drawBoard(bd, boardImage, 0, 0, 0);
        sp.setMoveCount(0);
        if(cp.isTimerOn())
            timer = new Timer(cp);
        else
            cp.setTimer(" ");
        if(solveThread == null)
            sp.setStatus(INSTRUCT);
        bc.requestFocus();
    }

    void restartGame()
    {
        stop();
        cp.setAutoSolveEnable(true);
        newGame();
    }

    public void stop()
    {
        if(solveThread != null)
        {
            solveThread.stop();
            solveThread = null;
        }
        if(timer != null)
        {
            timer.stop();
            timer = null;
        }
    }

    public void startSolveThread()
    {
        stop();
        solveThread = new Thread(this);
        solveThread.start();
    }

    public void run()
    {
        newGame();
        sp.setStatus(SOLVING);
        solve(cp.getDiscs(), 0, 1, 2);
        sp.setStatus(FINISHED);
        gameOver = true;
        solveThread = null;
        cp.setAutoSolveEnable(true);
    }

    void solve(int i, int j, int k, int l)
    {
        if(i == 0)
            return;
        solve(i - 1, j, l, k);
        bd.moveDisc(j, l);
        sp.setMoveCount(bd.getMoveCount());
        bc.drawBoard(bd, boardImage, 0, 0, 0);
        try
        {
            Thread.sleep(cp.getDelay());
        }
        catch(InterruptedException _ex) { }
        solve(i - 1, k, j, l);
    }

    void dragDisc(int i, int j)
    {
        if(!gameOver && sourceDisc != 0)
            bc.drawBoard(bd, boardImage, sourceDisc, i, j);
    }

    void selectDisc(int i, int j)
    {
        if(!gameOver && solveThread == null)
        {
            if(timer != null && !timer.isAlive())
                timer.start();
            sourcePeg = pixelToPeg(i, j);
            if(bd.isStartPeg(sourcePeg))
            {
                sourceDisc = bd.getTopDisc(sourcePeg);
                bc.drawBoard(bd, boardImage, sourceDisc, i, j);
            }
        }
    }

    void dropDisc(int i, int j)
    {
        if(!gameOver && sourceDisc != 0)
        {
            targetPeg = pixelToPeg(i, j);
            if(bd.moveDisc(sourceDisc, sourcePeg, targetPeg))
            {
                gameStatus = bd.getBoardStatus();
                sp.setMoveCount(bd.getMoveCount());
                if(gameStatus == null)
                {
                    sp.setStatus(MINIMUM + " " + bd.getMinMoves() + ".");
                } else
                {
                    gameOver = true;
                    stop();
                    sp.setStatus(gameStatus);
                }
            }
            bc.drawBoard(bd, boardImage, 0, 0, 0);
            sourceDisc = 0;
        }
    }

    int pixelToPeg(int i, int j)
    {
        byte byte0 = -1;
        if(j > 40 && j < 225)
            if(i > 50 && i < 100)
                byte0 = 0;
            else
            if(i > 200 && i < 250)
                byte0 = 1;
            else
            if(i > 350 && i < 400)
                byte0 = 2;
        return byte0;
    }

    public Hanoi()
    {
        boardImageFile = "board.gif";
    }

    String parameterInfo[][] = {
        {
            "bgColor", "integer", "Applet background color (24-bit RGB hex int)"
        }, {
            "boardBgColor", "integer", "Board background color (24-bit RGB hex int)"
        }, {
            "title", "string", "Applet title text"
        }, {
            "discs", "string", "Discs label text"
        }, {
            "plus", "string", "Discs Plus button text"
        }, {
            "minus", "string", "Discs Minus button text"
        }, {
            "restart", "string", "Restart button text"
        }, {
            "solution", "string", "Solution button text"
        }, {
            "speed", "string", "Speed label text"
        }, {
            "timer", "string", "Timer label text"
        }, {
            "moves", "string", "Moves label text"
        }, {
            "instruct", "string", "Instructions status text"
        }, {
            "solving", "string", "Solve in progress status text"
        }, {
            "finished", "string", "Solve finished status text"
        }, {
            "minimum", "string", "Minimum moves status text"
        }, {
            "win", "string", "Puzzle solved status text"
        }, {
            "perfect", "string", "Minimum moves solution status text"
        }
    };
    static final Color DF_BG_COLOR;
    static final String DF_TITLE = "Tower of Hanoi";
    static final String DF_DISCS = "DISCS";
    static final String DF_PLUS = "+";
    static final String DF_MINUS = "-";
    static final String DF_RESTART = "RESTART";
    static final String DF_SOLUTION = "SOLUTION";
    static final String DF_SPEED = "SPEED";
    static final String DF_TIMER = "TIMER";
    static final String DF_MOVES = "MOVES";
    static final String DF_INSTRUCT = "Move all discs to the rightmost peg.";
    static final String DF_SOLVING = "Solving ...";
    static final String DF_FINISHED = "Finished !";
    static final String DF_MINIMUM = "The minimum number of moves required is";
    static final String DF_WIN = "Done !  Now try for the minimum number of moves.";
    static final String DF_PERFECT = "Congratulations !";
    static final Font titleFont = new Font("Helvetica", 1, 12);
    static final Font textFont = new Font("Helvetica", 0, 11);
    static final Font monoFont = new Font("Courier", 1, 12);
    static final Font statusFont = new Font("Dialog", 0, 12);
    static final int CANVAS_WIDTH = 450;
    static final int CANVAS_HEIGHT = 250;
    static final int TABLE_TOP = 225;
    static final int PEG1 = 0;
    static final int PEG2 = 1;
    static final int PEG3 = 2;
    static final int MIN_DISCS = 3;
    static final int MAX_DISCS = 12;
    protected Color BG_COLOR;
    protected Color BOARD_BG_COLOR;
    protected String TITLE;
    protected String DISCS;
    protected String PLUS;
    protected String MINUS;
    protected String RESTART;
    protected String SOLUTION;
    protected String SPEED;
    protected String TIMER;
    protected String MOVES;
    protected String INSTRUCT;
    protected String SOLVING;
    protected String FINISHED;
    protected String MINIMUM;
    protected String WIN;
    protected String PERFECT;
    private boolean gameOver;
    private int sourceDisc;
    private int sourcePeg;
    private int targetPeg;
    private String gameStatus;
    private Panel cpBack;
    private Panel titlePanel;
    private Label titleLabel;
    private Board bd;
    private BoardCanvas bc;
    private StatusPanel sp;
    private ControlPanel cp;
    private Image boardImage;
    private String boardImageFile;
    private Thread solveThread;
    private Thread timer;

    static
    {
        DF_BG_COLOR = Color.white;
    }
}