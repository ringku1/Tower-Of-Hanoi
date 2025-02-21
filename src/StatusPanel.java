import java.awt.*;

final class StatusPanel extends Panel
{

    StatusPanel(Hanoi hanoi)
    {
        main = hanoi;
        setFont(Hanoi.statusFont);
        tfStatus = new TextField(50);
        tfStatus.setForeground(Color.white);
        tfStatus.setBackground(Color.black);
        tfStatus.setEditable(false);
        tfMoveCount = new TextField(6);
        tfMoveCount.setFont(Hanoi.monoFont);
        tfMoveCount.setForeground(Color.white);
        tfMoveCount.setBackground(Color.black);
        tfMoveCount.setEditable(false);
        add(tfStatus);
        add(tfMoveCount);
        add(new Label(hanoi.MOVES));
        validate();
    }

    void setMoveCount(int i)
    {
        String s = Integer.toString(i);
        switch(s.length())
        {
        case 1: // '\001'
            s = "    " + s;
            break;

        case 2: // '\002'
            s = "   " + s;
            break;

        case 3: // '\003'
            s = "  " + s;
            break;

        case 4: // '\004'
            s = " " + s;
            break;
        }
        tfMoveCount.setText(s);
    }

    void setStatus(String s)
    {
        tfStatus.setText(s);
    }

    private TextField tfStatus;
    private TextField tfMoveCount;
    private Hanoi main;
}