
final class Timer extends Thread
{

    Timer(ControlPanel controlpanel)
    {
        cp = controlpanel;
        controlpanel.setTimer(setTime(0L));
    }

    public void run()
    {
        startTime = System.currentTimeMillis();
        do
        {
            try
            {
                Thread.sleep(1000L);
            }
            catch(InterruptedException _ex) { }
            cp.setTimer(setTime(System.currentTimeMillis() - startTime));
        } while(true);
    }

    String setTime(long l)
    {
        hours = (int)(l / 0x36ee80L);
        rem = l - (long)(hours * 0x36ee80);
        min = (int)(rem / 60000L);
        rem = rem - (long)(min * 60000);
        sec = (int)(rem / 1000L);
        sMin = Integer.toString(min);
        if(sMin.length() == 1)
            sMin = "0" + sMin;
        sSec = Integer.toString(sec);
        if(sSec.length() == 1)
            sSec = "0" + sSec;
        sTime = "  " + Integer.toString(hours) + ":" + sMin + ":" + sSec;
        return sTime;
    }

    static final int ONE_SECOND = 1000;
    private long startTime;
    private long rem;
    private int hours;
    private int min;
    private int sec;
    private String sMin;
    private String sSec;
    private String sTime;
    private ControlPanel cp;
}