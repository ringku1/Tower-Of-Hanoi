
import java.awt.*;

final class ControlPanel extends Panel
{

    ControlPanel(Hanoi hanoi)
    {
        discs = 3;
        delay = 200;
        main = hanoi;
        setLayout(new GridLayout(8, 1, 0, 3));
        setFont(Hanoi.textFont);
        discsPanel = new Panel();
        discsPanel.setLayout(new BorderLayout(2, 0));
        tfDiscs = new TextField(3);
        tfDiscs.setFont(Hanoi.monoFont);
        tfDiscs.setForeground(Color.black);
        tfDiscs.setBackground(Color.lightGray);
        tfDiscs.setEditable(false);
        setDiscs(discs);
        discsPanel.add("West", bDiscsMinus = new Button(hanoi.MINUS));
        bDiscsMinus.setFont(Hanoi.monoFont);
        discsPanel.add("Center", tfDiscs);
        discsPanel.add("East", bDiscsPlus = new Button(hanoi.PLUS));
        bDiscsPlus.setFont(Hanoi.monoFont);
        discsPanel.validate();
        sbSpeed = new Scrollbar(0, 1000 - delay, 0, 0, 991);
        sbSpeed.setBackground(Color.lightGray);
        sbSpeed.setPageIncrement(100);
        sbSpeed.setLineIncrement(10);
        bSolve = new Button(hanoi.SOLUTION);
        cbTimer = new Checkbox("   " + hanoi.TIMER);
        cbTimer.setBackground(Color.lightGray);
        tfTimer = new TextField(10);
        tfTimer.setFont(Hanoi.monoFont);
        tfTimer.setForeground(Color.white);
        tfTimer.setBackground(Color.black);
        tfTimer.setEditable(false);
        add(new Label(hanoi.DISCS, 1));
        add(discsPanel);
        add(bRestart = new Button(hanoi.RESTART));
        add(bSolve = new Button(hanoi.SOLUTION));
        add(new Label(hanoi.SPEED, 1));
        add(sbSpeed);
        add(cbTimer);
        add(tfTimer);
        validate();
        setPlusMinusEnable();
        cbTimer.setState(true);
    }

    void setTimerEnable(boolean flag)
    {
        cbTimer.enable(flag);
    }

    void setAutoSolveEnable(boolean flag)
    {
        bSolve.enable(flag);
    }

    void setPlusMinusEnable()
    {
        bDiscsPlus.enable(discs < 12);
        bDiscsMinus.enable(discs > 3);
    }

    void setDiscs(int i)
    {
        String s = Integer.toString(i);
        if(s.length() == 1)
            s = "  " + s;
        else
        if(s.length() == 2)
            s = " " + s;
        tfDiscs.setText(s);
    }

    void setTimer(String s)
    {
        tfTimer.setText(s);
    }

    int getDiscs()
    {
        return discs;
    }

    int getDelay()
    {
        return delay;
    }

    boolean isTimerOn()
    {
        return cbTimer.getState();
    }

    public boolean action(Event event, Object obj)
    {
        if(main.SOLUTION.equals(obj))
        {
            setAutoSolveEnable(false);
            main.startSolveThread();
        } else
        {
            if(main.PLUS.equals(obj))
                setDiscs(++discs);
            else
            if(main.MINUS.equals(obj))
                setDiscs(--discs);
            setPlusMinusEnable();
            main.restartGame();
        }
        return true;
    }

    public boolean handleEvent(Event event)
    {
        if(event.target instanceof Scrollbar)
        {
            delay = 1000 - sbSpeed.getValue();
            return true;
        } else
        {
            return super.handleEvent(event);
        }
    }

    static final int MAX_DELAY = 1000;
    private Panel discsPanel;
    private Button bDiscsMinus;
    private Button bDiscsPlus;
    private Button bRestart;
    private Button bSolve;
    private Checkbox cbTimer;
    private TextField tfDiscs;
    private TextField tfTimer;
    private Scrollbar sbSpeed;
    private Hanoi main;
    private int discs;
    private int delay;
}