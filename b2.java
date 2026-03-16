import java.util.*;
import java.util.concurrent.*;

public class b5 {
    public static void main(String[] args) {
        ticketpool rooma = new ticketpool("phòng a", 5);
        ticketpool roomb = new ticketpool("phòng b", 5);
        ticketpool roomc = new ticketpool("phòng c", 5);
        List<ticketpool> pools = Arrays.asList(rooma, roomb, roomc);

        timeoutmanager manager = new timeoutmanager(pools);
        thread managerthread = new thread(manager);
        managerthread.setdaemon(true);
        managerthread.start();

        thread quay1 = new thread(new bookingcounter("quầy 1", rooma, true));
        thread quay2 = new thread(new bookingcounter("quầy 2", rooma, false));
        thread quay3 = new thread(new bookingcounter("quầy 3", rooma, false));

        quay1.start();
        quay2.start();
        quay3.start();
    }
}

class ticket {
    String id;
    boolean isheld = false;
    boolean issold = false;
    long expirytime = 0;
    boolean isvip = false;

    public ticket(String id) { this.id = id; }
}

class ticketpool {
    private String name;
    private List<ticket> tickets = new arraylist<>();

    public ticketpool(String name, int size) {
        this.name = name;
        for (int i = 1; i <= size; i++) {
            tickets.add(new ticket(name + "-" + String.format("%03d", i)));
        }
    }

    public synchronized ticket holdticket(String countername, boolean vip) {
        for (ticket t : tickets) {
            if (!t.isheld && !t.issold) {
                t.isheld = true;
                t.isvip = vip;
                t.expirytime = System.currenttimemillis() + 5000;
                System.out.println(countername + ": đã giữ vé " + t.id + (vip ? " (vip)" : "") + ". vui lòng thanh toán trong 5s");
                return t;
            }
        }
        return null;
    }

    public synchronized void sellheldticket(String countername, ticket t) {
        if (t != null && t.isheld && !t.issold) {
            t.issold = true;
            t.isheld = false;
            System.out.println(countername + ": thanh toán thành công vé " + t.id);
        }
    }

    public synchronized void releaseexpiredtickets() {
        long now = System.currenttimemillis();
        for (ticket t : tickets) {
            if (t.isheld && !t.issold && now > t.expirytime) {
                t.isheld = false;
                t.isvip = false;
                System.out.println("timeoutmanager: vé " + t.id + " hết hạn giữ, đã trả lại kho");
                notifyall();
            }
        }
    }

    public String getname() { return name; }
}

class bookingcounter implements runnable {
    private String name;
    private ticketpool pool;
    private boolean isvip;

    public bookingcounter(String name, ticketpool pool, boolean isvip) {
        this.name = name;
        this.pool = pool;
        this.isvip = isvip;
    }

    @Override
    public void run() {
        try {
            if (name.equals("quầy 2")) thread.sleep(1000);
            if (name.equals("quầy 3")) thread.sleep(10000);

            ticket t = null;
            synchronized (pool) {
                t = pool.holdticket(name, isvip);
                while (t == null) {
                    System.out.println(name + ": vé đang được giữ hoặc hết vé, chờ...");
                    pool.wait(6000);
                    t = pool.holdticket(name, isvip);
                    if (t != null) break;
                }
            }

            if (t != null) {
                if (name.equals("quầy 2")) {
                    thread.sleep(7000);
                } else {
                    thread.sleep(2000);
                    pool.sellheldticket(name, t);
                }
            }
        } catch (interruptedException e) {}
    }
}

class timeoutmanager implements runnable {
    private List<ticketpool> pools;

    public timeoutmanager(List<ticketpool> pools) {
        this.pools = pools;
    }

    @Override
    public void run() {
        while (true) {
            try {
                for (ticketpool p : pools) {
                    p.releaseexpiredtickets();
                }
                thread.sleep(1000);
            } catch (interruptedException e) {}
        }
    }
}