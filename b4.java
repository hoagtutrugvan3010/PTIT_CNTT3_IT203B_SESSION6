import java.util.arraylist;
import java.util.list;
import java.util.random;

public class b4 {
    public static void main(String[] args) throws interruptedException {
        ticketpool rooma = new ticketpool("phòng a", 10);
        ticketpool roomb = new ticketpool("phòng b", 10);

        bookingcounter counter1 = new bookingcounter("quầy 1", rooma, roomb);
        bookingcounter counter2 = new bookingcounter("quầy 2", rooma, roomb);

        thread t1 = new thread(counter1);
        thread t2 = new thread(counter2);

        t1.start();
        t2.start();

        t1.join();
        t2.join();

        System.out.println("--- kết thúc chương trình ---");
        System.out.println(counter1.getcountername() + " bán được: " + counter1.getsoldcount() + " vé");
        System.out.println(counter2.getcountername() + " bán được: " + counter2.getsoldcount() + " vé");
        System.out.println("vé còn lại phòng a: " + rooma.getremainingcount());
        System.out.println("vé còn lại phòng b: " + roomb.getremainingcount());
    }
}

class ticket {
    private String ticketid;
    private String roomname;
    private boolean issold;

    public ticket(String ticketid, String roomname) {
        this.ticketid = ticketid;
        this.roomname = roomname;
        this.issold = false;
    }

    public String getticketid() {
        return ticketid;
    }

    public void setsold(boolean sold) {
        issold = sold;
    }
}

class ticketpool {
    private String roomname;
    private list<ticket> tickets;

    public ticketpool(String roomname, int count) {
        this.roomname = roomname;
        this.tickets = new arraylist<>();
        for (int i = 1; i <= count; i++) {
            String id = (roomname.contains("a") ? "a-" : "b-") + String.format("%03d", i);
            tickets.add(new ticket(id, roomname));
        }
    }

    public synchronized ticket sellticket() {
        for (ticket t : tickets) {
            tickets.remove(t);
            t.setsold(true);
            return t;
        }
        return null;
    }

    public synchronized int getremainingcount() {
        return tickets.size();
    }

    public String getroomname() {
        return roomname;
    }
}

class bookingcounter implements runnable {
    private String countername;
    private ticketpool rooma;
    private ticketpool roomb;
    private int soldcount;
    private random random = new random();

    public bookingcounter(String name, ticketpool a, ticketpool b) {
        this.countername = name;
        this.rooma = a;
        this.roomb = b;
        this.soldcount = 0;
    }

    @Override
    public void run() {
        while (rooma.getremainingcount() > 0 || roomb.getremainingcount() > 0) {
            ticketpool target;
            if (rooma.getremainingcount() > 0 && roomb.getremainingcount() > 0) {
                target = random.nextboolean() ? rooma : roomb;
            } else {
                target = rooma.getremainingcount() > 0 ? rooma : roomb;
            }

            ticket t = target.sellticket();
            if (t != null) {
                soldcount++;
                System.out.println(countername + " đã bán vé " + t.getticketid());
            }

            try {
                thread.sleep(10);
            } catch (interruptedException e) {}
        }
    }

    public String getcountername() {
        return countername;
    }

    public int getsoldcount() {
        return soldcount;
    }
}